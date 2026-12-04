package tallyvane.platform.webpage.http

import okhttp3.Dns
import tallyvane.platform.webpage.guard.AddressPolicy
import java.net.Inet4Address
import java.net.InetAddress
import java.net.UnknownHostException

/**
 * The gate between the HTTP client and the network: names are resolved through a checked lookup, and literal
 * addresses are checked on their own.
 *
 * As the client's [Dns] hook, [lookup] returns only addresses that all pass the policy. One private address in
 * the answer refuses the whole name, so the client never gets a choice that includes a refused address. A
 * literal address never reaches [Dns] at all; [refusesLiteral] checks it before the request is made.
 */
internal class HostAddressGuard(private val policy: AddressPolicy, private val resolver: HostAddressLookup) : Dns {
    override fun lookup(hostname: String): List<InetAddress> {
        val addresses = resolver.addressesOf(hostname)
        if (addresses.isEmpty()) throw UnknownHostException("no address for the host name")
        if (addresses.any { !policy.allows(it) }) throw RefusedHostAddressException()
        return addresses
    }

    /**
     * True when [host] is a literal IP address the policy refuses, or a literal the platform cannot read.
     *
     * A host that is not written as an IP address is a name and is left to [lookup]. An IPv6 literal that
     * resolves to an IPv4 address is refused too, because it is an IPv4 address dressed as IPv6.
     */
    fun refusesLiteral(host: String): Boolean {
        val bare = host.removePrefix("[").removeSuffix("]")
        val isIpv6 = bare.contains(':')
        if (!isIpv6 && !DOTTED_QUAD.matches(bare)) return false
        return try {
            InetAddress.getAllByName(bare).any { !policy.allows(it) || (isIpv6 && it is Inet4Address) }
        } catch (ignored: UnknownHostException) {
            // A literal the platform cannot read is refused; its reason is not kept, so the address never leaks.
            true
        }
    }

    override fun toString(): String = "HostAddressGuard"

    private companion object {
        const val OCTET = "(25[0-5]|2[0-4][0-9]|1[0-9]{2}|[1-9]?[0-9])"
        val DOTTED_QUAD = Regex("$OCTET(\\.$OCTET){3}")
    }
}
