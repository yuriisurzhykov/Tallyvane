package tallyvane.platform.webpage.guard

import java.net.InetAddress

/**
 * Decides whether a web page may be requested from an address: only ordinary public addresses pass.
 *
 * This is an allow list, not a list of known bad ranges. An IPv4 address passes only when its first octet
 * is a unicast class and it sits outside every special-purpose block. An IPv6 address passes only inside the
 * global unicast block and outside the special-purpose blocks within it. Anything else is refused, so an
 * unusual or newly assigned form (such as the NAT64 prefix) cannot pass by not being listed.
 */
internal class PublicNetworkAddressPolicy : AddressPolicy {
    /**
     * True when a page may be requested from [address]; false for everything this policy does not recognise as public.
     */
    override fun allows(address: InetAddress): Boolean {
        val bytes = address.address
        return when (bytes.size) {
            IPV4_LENGTH -> allowsIpv4(bytes)
            IPV6_LENGTH -> allowsIpv6(bytes)
            else -> false
        }
    }

    private fun allowsIpv4(bytes: ByteArray): Boolean {
        val firstOctet = bytes[0].toInt() and BYTE_MASK
        return firstOctet in UNICAST_FIRST_OCTETS && REFUSED_IPV4.none { it.contains(bytes) }
    }

    private fun allowsIpv6(bytes: ByteArray): Boolean =
        GLOBAL_UNICAST_IPV6.contains(bytes) && REFUSED_IPV6.none { it.contains(bytes) }

    override fun toString(): String = "PublicNetworkAddressPolicy"

    /**
     * An address block written as `address/prefix`, matched one bit at a time.
     */
    private class Network(cidr: String) {
        private val network = InetAddress.getByName(cidr.substringBefore('/')).address
        private val prefixBits = cidr.substringAfter('/').toInt()

        /**
         * True when [address] has the same leading bits as this block; false for an address of another length.
         */
        fun contains(address: ByteArray): Boolean = address.size == network.size &&
            (0 until prefixBits).all { bit -> bitAt(address, bit) == bitAt(network, bit) }

        private fun bitAt(bytes: ByteArray, index: Int): Int =
            (bytes[index / BITS_PER_BYTE].toInt() shr (BITS_PER_BYTE - 1 - index % BITS_PER_BYTE)) and 1
    }

    private companion object {
        const val IPV4_LENGTH = 4
        const val IPV6_LENGTH = 16
        const val BYTE_MASK = 0xff
        const val BITS_PER_BYTE = 8
        val UNICAST_FIRST_OCTETS = 1..223

        // Special-purpose IPv4 blocks inside the unicast classes: private, shared, loopback, link-local,
        // documentation, benchmarking and the protocol-assignment block.
        val REFUSED_IPV4 =
            listOf(
                "10.0.0.0/8",
                "100.64.0.0/10",
                "127.0.0.0/8",
                "169.254.0.0/16",
                "172.16.0.0/12",
                "192.0.0.0/24",
                "192.0.2.0/24",
                "192.31.196.0/24",
                "192.52.193.0/24",
                "192.88.99.0/24",
                "192.168.0.0/16",
                "198.18.0.0/15",
                "198.51.100.0/24",
                "203.0.113.0/24",
            ).map(::Network)

        val GLOBAL_UNICAST_IPV6 = Network("2000::/3")

        // Special-purpose IPv6 blocks inside the global unicast block: the IETF protocol assignments (Teredo and
        // others), documentation, 6to4 (which embeds an IPv4 address) and the newer documentation block.
        val REFUSED_IPV6 =
            listOf(
                "2001::/23",
                "2001:db8::/32",
                "2002::/16",
                "3fff::/20",
            ).map(::Network)
    }
}
