package tallyvane.platform.webpage.http

import com.sun.net.httpserver.HttpExchange
import com.sun.net.httpserver.HttpServer
import com.sun.net.httpserver.HttpsConfigurator
import com.sun.net.httpserver.HttpsServer
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import okhttp3.OkHttpClient
import okhttp3.tls.HandshakeCertificates
import okhttp3.tls.HeldCertificate
import tallyvane.platform.kernel.ClockFake
import tallyvane.platform.webpage.WebPageAddress
import tallyvane.platform.webpage.WebPageFetcher
import tallyvane.platform.webpage.WebPageFetchingOutcome
import tallyvane.platform.webpage.guard.AddressPolicy
import tallyvane.platform.webpage.guard.PublicNetworkAddressPolicy
import tallyvane.platform.webpage.html.VisibleTextExtraction
import java.io.IOException
import java.net.InetAddress
import java.net.InetSocketAddress
import java.net.Proxy
import java.net.ProxySelector
import java.net.ServerSocket
import java.net.SocketAddress
import java.net.URI
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicInteger
import kotlin.time.Instant

private val LOOPBACK: InetAddress = InetAddress.getByName("127.0.0.1")
private val NOW: Instant = Instant.parse("2026-01-01T00:00:00Z")
private const val PAGE_TEXT = "Senior engineer"
private const val SECURE_TEXT = "secure"
private const val MEGABYTE = 1024 * 1024

class SsrfGuardedWebPageFetcherSpec :
    StringSpec({
        // A local server stands in for a public page. This policy admits loopback so that server can be reached;
        // every other address still goes through the production policy.
        val loopbackPolicy = AddressPolicy { it.isLoopbackAddress || PublicNetworkAddressPolicy().allows(it) }
        val publicPolicy = PublicNetworkAddressPolicy()
        val pages = ConcurrentHashMap<String, (HttpExchange) -> Unit>()
        val hostsSeen = CopyOnWriteArrayList<String>()
        val lookups = CopyOnWriteArrayList<String>()
        val servers = mutableListOf<HttpServer>()
        val requestsReceived = AtomicInteger()
        val admitLoopback = AtomicBoolean(true)
        // Admits loopback only while admitLoopback is set, so a page can close loopback off mid-fetch.
        val switchablePolicy = AddressPolicy {
            if (it.isLoopbackAddress) admitLoopback.get() else PublicNetworkAddressPolicy().allows(it)
        }

        fun typed(exchange: HttpExchange, type: String, body: ByteArray) {
            exchange.responseHeaders.add("Content-Type", type)
            exchange.sendResponseHeaders(200, body.size.toLong())
            exchange.responseBody.use { it.write(body) }
        }

        fun redirect(exchange: HttpExchange, location: String) {
            exchange.responseHeaders.add("Location", location)
            exchange.sendResponseHeaders(302, -1)
            exchange.close()
        }

        fun status(exchange: HttpExchange, code: Int) {
            exchange.sendResponseHeaders(code, -1)
            exchange.close()
        }

        val server = HttpServer.create(InetSocketAddress(LOOPBACK, 0), 0)
        server.createContext("/") { exchange ->
            requestsReceived.incrementAndGet()
            hostsSeen += exchange.requestHeaders.getFirst("Host").orEmpty()
            pages[exchange.requestURI.path]?.invoke(exchange) ?: status(exchange, 404)
        }
        server.start()
        servers += server

        // A TLS server whose certificate is the one given; the hostname check is what the tests exercise.
        fun tlsServerPresenting(certificate: HeldCertificate): HttpsServer {
            val tls = HttpsServer.create(InetSocketAddress(LOOPBACK, 0), 0)
            val sslContext = HandshakeCertificates.Builder().heldCertificate(certificate).build().sslContext()
            tls.httpsConfigurator = HttpsConfigurator(sslContext)
            tls.createContext("/") { typed(it, "text/plain", SECURE_TEXT.toByteArray()) }
            tls.start()
            servers += tls
            return tls
        }

        afterSpec { servers.forEach { it.stop(0) } }

        fun url(path: String): String = "http://127.0.0.1:${server.address.port}$path"

        fun addressOf(raw: String): WebPageAddress = checkNotNull(WebPageAddress.of(raw)) { "test address is invalid" }

        fun resolvingTo(vararg addresses: InetAddress): HostAddressLookup = HostAddressLookup { name ->
            lookups += name
            addresses.toList()
        }

        fun fetcherWith(
            policy: AddressPolicy,
            lookup: HostAddressLookup = resolvingTo(LOOPBACK),
            client: OkHttpClient = OkHttpClient(),
        ): WebPageFetcher = SsrfGuardedWebPageFetcher(policy, VisibleTextExtraction(), lookup, client, ClockFake(NOW))

        "refuses each literal address that is not public, without resolving or connecting to it" {
            lookups.clear()
            val literals =
                listOf(
                    "http://127.0.0.1:9/",
                    "http://10.0.0.1/",
                    "http://169.254.169.254/latest/meta-data/",
                    "http://[::1]/",
                    "http://[::ffff:127.0.0.1]/",
                    "http://[::ffff:8.8.8.8]/",
                    "http://[64:ff9b::808:808]/",
                )
            val fetcher = fetcherWith(publicPolicy, lookup = resolvingTo())

            literals.forEach { fetcher.fetch(addressOf(it)) shouldBe WebPageFetchingOutcome.Forbidden() }
            lookups.isEmpty() shouldBe true
        }

        "refuses a name that resolves to a private address" {
            val fetcher = fetcherWith(publicPolicy, lookup = resolvingTo(InetAddress.getByName("10.0.0.1")))

            fetcher.fetch(addressOf("http://internal.example/")) shouldBe WebPageFetchingOutcome.Forbidden()
        }

        "refuses the whole name when one of its addresses is private" {
            val mixed = resolvingTo(InetAddress.getByName("8.8.8.8"), InetAddress.getByName("10.0.0.1"))
            val fetcher = fetcherWith(publicPolicy, lookup = mixed)

            fetcher.fetch(addressOf("http://mixed.example/")) shouldBe WebPageFetchingOutcome.Forbidden()
        }

        "refuses a name that resolves to no address" {
            val fetcher = fetcherWith(publicPolicy, lookup = resolvingTo())

            fetcher.fetch(addressOf("http://nowhere.example/")) shouldBe WebPageFetchingOutcome.Unreachable()
        }

        "connects to the address the resolver returned and keeps the name in the Host header" {
            pages["/named"] = { typed(it, "text/plain", "by name".toByteArray()) }
            val fetcher = fetcherWith(loopbackPolicy)

            val outcome = fetcher.fetch(addressOf("http://pages.example:${server.address.port}/named"))

            outcome.shouldBeInstanceOf<WebPageFetchingOutcome.Fetched>().text shouldBe "by name"
            hostsSeen.last().substringBefore(':') shouldBe "pages.example"
        }

        "does not ask the resolver for a URL that already holds an IP address" {
            lookups.clear()
            pages["/literal"] = { typed(it, "text/plain", "by address".toByteArray()) }
            val fetcher = fetcherWith(loopbackPolicy, lookup = resolvingTo())

            val outcome = fetcher.fetch(addressOf(url("/literal")))

            outcome.shouldBeInstanceOf<WebPageFetchingOutcome.Fetched>().text shouldBe "by address"
            lookups.isEmpty() shouldBe true
        }

        "does not use a proxy even when the system names one" {
            pages["/direct"] = { typed(it, "text/plain", "direct".toByteArray()) }
            val unusedPort = ServerSocket(0).use { it.localPort }
            val previous = ProxySelector.getDefault()
            ProxySelector.setDefault(
                object : ProxySelector() {
                    override fun select(uri: URI?): List<Proxy> =
                        listOf(Proxy(Proxy.Type.HTTP, InetSocketAddress(LOOPBACK, unusedPort)))

                    override fun connectFailed(uri: URI?, sa: SocketAddress?, ioe: IOException?) = Unit
                },
            )
            try {
                val fetcher = fetcherWith(loopbackPolicy, client = OkHttpClient())

                val outcome = fetcher.fetch(addressOf(url("/direct")))

                outcome.shouldBeInstanceOf<WebPageFetchingOutcome.Fetched>().text shouldBe "direct"
            } finally {
                ProxySelector.setDefault(previous)
            }
        }

        "refuses a decimal and a zero-padded spelling of loopback before any request reaches the server" {
            pages["/probe"] = { typed(it, "text/plain", "reached".toByteArray()) }
            val port = server.address.port
            val fetcher = fetcherWith(publicPolicy)
            val before = requestsReceived.get()

            fetcher.fetch(addressOf("http://2130706433:$port/probe")) shouldBe WebPageFetchingOutcome.Forbidden()
            fetcher.fetch(addressOf("http://127.000.000.001:$port/probe")) shouldBe WebPageFetchingOutcome.Forbidden()
            requestsReceived.get() shouldBe before
        }

        "refuses a redirect to a decimal spelling of loopback before any request reaches it" {
            val port = server.address.port
            val targetHits = AtomicInteger()
            admitLoopback.set(true)
            pages["/first"] = {
                admitLoopback.set(false)
                redirect(it, "http://2130706433:$port/target")
            }
            pages["/target"] = {
                targetHits.incrementAndGet()
                typed(it, "text/plain", "reached".toByteArray())
            }
            val fetcher = fetcherWith(switchablePolicy)

            fetcher.fetch(addressOf(url("/first"))) shouldBe WebPageFetchingOutcome.Forbidden()
            targetHits.get() shouldBe 0
        }

        "checks a name and a literal address again when the socket connects" {
            val probes = CopyOnWriteArrayList<InetAddress>()
            val counting = AddressPolicy {
                probes += it
                it.isLoopbackAddress
            }
            pages["/counted"] = { typed(it, "text/plain", "counted".toByteArray()) }
            val fetcher = fetcherWith(counting)

            val byName = fetcher.fetch(addressOf("http://pages.example:${server.address.port}/counted"))

            byName.shouldBeInstanceOf<WebPageFetchingOutcome.Fetched>()
            (probes.size >= 2) shouldBe true
            probes.clear()
            val byLiteral = fetcher.fetch(addressOf(url("/counted")))

            byLiteral.shouldBeInstanceOf<WebPageFetchingOutcome.Fetched>()
            (probes.size >= 2) shouldBe true
        }

        "refuses to connect a socket to an address the policy does not allow" {
            val before = requestsReceived.get()
            val socket = AddressCheckedSocket(publicPolicy)

            shouldThrow<RefusedHostAddressException> {
                socket.connect(InetSocketAddress(LOOPBACK, server.address.port), 1000)
            }
            socket.close()
            requestsReceived.get() shouldBe before
        }

        "refuses a redirect to a private address" {
            pages["/to-private"] = { redirect(it, "http://10.0.0.1/") }
            val fetcher = fetcherWith(loopbackPolicy)

            fetcher.fetch(addressOf(url("/to-private"))) shouldBe WebPageFetchingOutcome.Forbidden()
        }

        "follows five redirects and reports the address the page finally came from" {
            (1..5).forEach { step -> pages["/ok/$step"] = { redirect(it, "/ok/${step + 1}") } }
            pages["/ok/6"] = { typed(it, "text/plain", "arrived".toByteArray()) }
            val fetcher = fetcherWith(loopbackPolicy)

            val outcome = fetcher.fetch(addressOf(url("/ok/1")))

            val fetched = outcome.shouldBeInstanceOf<WebPageFetchingOutcome.Fetched>()
            fetched.text shouldBe "arrived"
            fetched.finalAddress.path shouldBe "/ok/6"
        }

        "gives up after six redirects in a row" {
            (1..6).forEach { step -> pages["/chain/$step"] = { redirect(it, "/chain/${step + 1}") } }
            val fetcher = fetcherWith(loopbackPolicy)

            fetcher.fetch(addressOf(url("/chain/1"))) shouldBe WebPageFetchingOutcome.Unreachable()
        }

        "refuses a page larger than two megabytes" {
            pages["/large"] = { typed(it, "text/plain", ByteArray(2 * MEGABYTE + 1) { 'a'.code.toByte() }) }
            val fetcher = fetcherWith(loopbackPolicy)

            fetcher.fetch(addressOf(url("/large"))) shouldBe WebPageFetchingOutcome.TooLarge()
        }

        "refuses an image as not text" {
            pages["/picture"] = { typed(it, "image/png", byteArrayOf(1, 2, 3)) }
            val fetcher = fetcherWith(loopbackPolicy)

            fetcher.fetch(addressOf(url("/picture"))) shouldBe WebPageFetchingOutcome.NotText()
        }

        "keeps the visible text of an HTML page and drops its script" {
            val html = "<html><script>alert(1)</script><p>$PAGE_TEXT</p></html>"
            pages["/html"] = { typed(it, "text/html; charset=utf-8", html.toByteArray()) }
            val fetcher = fetcherWith(loopbackPolicy)

            val outcome = fetcher.fetch(addressOf(url("/html")))

            outcome.shouldBeInstanceOf<WebPageFetchingOutcome.Fetched>().text shouldBe PAGE_TEXT
        }

        "reports a server error as unreachable" {
            pages["/broken"] = { status(it, 500) }
            val fetcher = fetcherWith(loopbackPolicy)

            fetcher.fetch(addressOf(url("/broken"))) shouldBe WebPageFetchingOutcome.Unreachable()
        }

        "accepts a certificate that names the host the person typed" {
            val authority = HeldCertificate.Builder().certificateAuthority(0).build()
            val leaf = HeldCertificate.Builder().signedBy(authority).addSubjectAlternativeName("localhost").build()
            val tls = tlsServerPresenting(leaf)
            val trust = HandshakeCertificates.Builder().addTrustedCertificate(authority.certificate).build()
            val client = OkHttpClient.Builder().sslSocketFactory(trust.sslSocketFactory(), trust.trustManager).build()
            val fetcher = fetcherWith(loopbackPolicy, client = client)

            val outcome = fetcher.fetch(addressOf("https://localhost:${tls.address.port}/secure"))

            outcome.shouldBeInstanceOf<WebPageFetchingOutcome.Fetched>().text shouldBe SECURE_TEXT
        }

        "refuses a certificate that names another host" {
            val authority = HeldCertificate.Builder().certificateAuthority(0).build()
            val leaf = HeldCertificate.Builder().signedBy(authority).addSubjectAlternativeName("other.test").build()
            val tls = tlsServerPresenting(leaf)
            val trust = HandshakeCertificates.Builder().addTrustedCertificate(authority.certificate).build()
            val client = OkHttpClient.Builder().sslSocketFactory(trust.sslSocketFactory(), trust.trustManager).build()
            val fetcher = fetcherWith(loopbackPolicy, client = client)

            fetcher.fetch(addressOf("https://localhost:${tls.address.port}/secure")) shouldBe
                WebPageFetchingOutcome.Unreachable()
        }
    })
