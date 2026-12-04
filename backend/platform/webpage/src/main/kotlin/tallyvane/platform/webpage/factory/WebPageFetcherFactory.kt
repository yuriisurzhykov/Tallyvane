package tallyvane.platform.webpage.factory

import okhttp3.OkHttpClient
import tallyvane.platform.kernel.Clock
import tallyvane.platform.webpage.WebPageFetcher
import tallyvane.platform.webpage.guard.PublicNetworkAddressPolicy
import tallyvane.platform.webpage.html.VisibleTextExtraction
import tallyvane.platform.webpage.http.HostAddressLookup
import tallyvane.platform.webpage.http.SsrfGuardedWebPageFetcher
import java.net.InetAddress

/**
 * The composition point for the web page port: the one place that decides which [WebPageFetcher] runs.
 *
 * Callers ask this factory for a fetcher and never name the HTTP client or the policy, so either can be
 * replaced here alone.
 */
public class WebPageFetcherFactory {
    /**
     * A fetcher that refuses every address outside the public internet and resolves names through the system resolver.
     */
    public fun webPageFetcher(clock: Clock): WebPageFetcher = SsrfGuardedWebPageFetcher(
        policy = PublicNetworkAddressPolicy(),
        extraction = VisibleTextExtraction(),
        lookup = HostAddressLookup { hostName -> InetAddress.getAllByName(hostName).toList() },
        client = OkHttpClient(),
        clock = clock,
    )

    override fun toString(): String = "WebPageFetcherFactory"
}
