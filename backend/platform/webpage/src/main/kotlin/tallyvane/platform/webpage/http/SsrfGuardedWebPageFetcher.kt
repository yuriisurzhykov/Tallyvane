package tallyvane.platform.webpage.http

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.ConnectionPool
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import tallyvane.platform.kernel.Clock
import tallyvane.platform.webpage.WebPageAddress
import tallyvane.platform.webpage.WebPageFetcher
import tallyvane.platform.webpage.WebPageFetchingOutcome
import tallyvane.platform.webpage.guard.AddressPolicy
import tallyvane.platform.webpage.html.VisibleTextExtraction
import java.io.IOException
import java.net.Proxy
import java.net.URI
import java.util.concurrent.TimeUnit
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant

/**
 * Reads the visible text of a web page without letting a link reach a private network (server-side request forgery).
 *
 * Every hop is checked. A literal address is checked before the request; a name is checked when the client
 * resolves it; a redirect is a new hop and is checked the same way as the first address. Redirects are followed
 * here, not by the client, so no hop skips the check. The whole read is bounded by one time limit, and a problem
 * is always an outcome, never an exception.
 */
internal class SsrfGuardedWebPageFetcher(
    policy: AddressPolicy,
    extraction: VisibleTextExtraction,
    lookup: HostAddressLookup,
    client: OkHttpClient,
    private val clock: Clock,
) : WebPageFetcher {
    private val guard = HostAddressGuard(policy, lookup)
    private val bodies = PageBodyReader(extraction)

    // Only the name-to-address step, the proxy and the redirect handling are replaced. The TLS and hostname
    // checks of the client stay as they are, so a certificate must still match the name the person typed.
    private val guardedClient: OkHttpClient =
        client
            .newBuilder()
            .proxy(Proxy.NO_PROXY)
            .dns(guard)
            // The last check, on the address actually dialled; it does not rely on the URL's spelling.
            .socketFactory(AddressCheckedSocketFactory(policy))
            // A pooled connection skips the socket check, so the pool must hold only connections this fetcher's
            // policy admitted. The client's shared default pool could hold connections admitted by another policy.
            .connectionPool(ConnectionPool())
            .followRedirects(false)
            .followSslRedirects(false)
            .build()

    override suspend fun fetch(address: WebPageAddress): WebPageFetchingOutcome =
        withContext(Dispatchers.IO) { hop(address, redirectsFollowed = 0, deadline = clock.now() + TOTAL_TIME) }

    private fun hop(address: WebPageAddress, redirectsFollowed: Int, deadline: Instant): WebPageFetchingOutcome {
        val remaining = deadline - clock.now()
        return when {
            guard.refusesLiteral(address.uri.host) -> WebPageFetchingOutcome.Forbidden()
            remaining <= Duration.ZERO -> WebPageFetchingOutcome.Unreachable()
            else ->
                when (val step = exchange(address, remaining)) {
                    is Step.Finished -> step.outcome
                    is Step.Redirect ->
                        if (redirectsFollowed == MAX_REDIRECTS) {
                            WebPageFetchingOutcome.Unreachable()
                        } else {
                            hop(step.target, redirectsFollowed + 1, deadline)
                        }
                }
        }
    }

    private fun exchange(address: WebPageAddress, remaining: Duration): Step {
        val request = requestFor(address) ?: return Step.Finished(WebPageFetchingOutcome.Unreachable())
        return try {
            clientWithin(remaining).newCall(request).execute().use { stepOf(it, address) }
        } catch (failure: IOException) {
            Step.Finished(failureOutcome(failure))
        }
    }

    private fun clientWithin(remaining: Duration): OkHttpClient = guardedClient
        .newBuilder()
        .callTimeout(remaining.inWholeMilliseconds.coerceAtLeast(1L), TimeUnit.MILLISECONDS)
        .build()

    private fun requestFor(address: WebPageAddress): Request? =
        address.uri.toString().toHttpUrlOrNull()?.let { Request.Builder().url(it).build() }

    private fun stepOf(response: Response, address: WebPageAddress): Step = when (response.code) {
        in REDIRECT_CODES -> redirectStep(response, address)
        in SUCCESS_CODES -> Step.Finished(bodies.outcomeOf(response, address))
        else -> Step.Finished(WebPageFetchingOutcome.Unreachable())
    }

    private fun redirectStep(response: Response, address: WebPageAddress): Step {
        val location = response.header(LOCATION)
        return if (location == null) {
            Step.Finished(WebPageFetchingOutcome.Unreachable())
        } else {
            targetStep(address.uri, location)
        }
    }

    private fun targetStep(from: URI, location: String): Step = try {
        val target = WebPageAddress.of(from.resolve(location).toString())
        if (target == null) Step.Finished(WebPageFetchingOutcome.Forbidden()) else Step.Redirect(target)
    } catch (ignored: IllegalArgumentException) {
        Step.Finished(WebPageFetchingOutcome.Unreachable())
    }

    private fun failureOutcome(failure: IOException): WebPageFetchingOutcome {
        val refused = generateSequence<Throwable>(failure) { it.cause }.any { it is RefusedHostAddressException }
        return if (refused) WebPageFetchingOutcome.Forbidden() else WebPageFetchingOutcome.Unreachable()
    }

    override fun toString(): String = "SsrfGuardedWebPageFetcher"

    private sealed interface Step {
        data class Finished(val outcome: WebPageFetchingOutcome) : Step

        data class Redirect(val target: WebPageAddress) : Step
    }

    private companion object {
        val TOTAL_TIME = 10.seconds
        const val MAX_REDIRECTS = 5
        const val LOCATION = "Location"
        val REDIRECT_CODES = setOf(301, 302, 303, 307, 308)
        val SUCCESS_CODES = 200..299
    }
}
