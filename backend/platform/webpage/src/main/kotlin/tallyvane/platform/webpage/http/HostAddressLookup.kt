package tallyvane.platform.webpage.http

import java.net.InetAddress

/**
 * Resolves a host name to the addresses it points at.
 *
 * An interface so a test can answer with a local address without touching DNS, and so the name-to-address step
 * is one replaceable piece rather than a call buried in the fetcher.
 */
internal fun interface HostAddressLookup {
    /**
     * The addresses [hostName] resolves to; an empty list when nothing is known about it.
     */
    fun addressesOf(hostName: String): List<InetAddress>
}
