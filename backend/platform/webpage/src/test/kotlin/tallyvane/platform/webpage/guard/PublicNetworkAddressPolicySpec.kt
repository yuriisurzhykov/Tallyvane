package tallyvane.platform.webpage.guard

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import java.net.Inet6Address
import java.net.InetAddress

class PublicNetworkAddressPolicySpec :
    StringSpec({
        val policy = PublicNetworkAddressPolicy()

        fun address(literal: String): InetAddress = InetAddress.getByName(literal)

        // InetAddress.getByName turns an IPv4-mapped literal into an IPv4 address, so the mapped form is built
        // as an IPv6 address directly, to test the policy against the bytes it would really be given.
        fun ipv6Bytes(vararg bytes: Int): ByteArray = ByteArray(bytes.size) { bytes[it].toByte() }

        fun unconvertedIpv6(bytes: ByteArray): InetAddress = Inet6Address.getByAddress(null, bytes, 0)

        val mappedPublic = ipv6Bytes(*IntArray(10), 0xff, 0xff, 8, 8, 8, 8)

        "refuses the loopback address 127.0.0.1" {
            policy.allows(address("127.0.0.1")) shouldBe false
        }

        "refuses the whole 127.0.0.0/8 range" {
            policy.allows(address("127.255.255.254")) shouldBe false
        }

        "refuses the private ranges 10/8, 172.16/12 and 192.168/16" {
            policy.allows(address("10.0.0.1")) shouldBe false
            policy.allows(address("172.31.255.254")) shouldBe false
            policy.allows(address("192.168.1.1")) shouldBe false
        }

        "refuses the cloud metadata address 169.254.169.254" {
            policy.allows(address("169.254.169.254")) shouldBe false
        }

        "refuses the unspecified address and the whole 0.0.0.0/8 range" {
            policy.allows(address("0.0.0.0")) shouldBe false
            policy.allows(address("0.1.2.3")) shouldBe false
        }

        "refuses the carrier-grade NAT range 100.64.0.0/10" {
            policy.allows(address("100.127.255.254")) shouldBe false
        }

        "refuses multicast, reserved and broadcast addresses" {
            policy.allows(address("224.0.0.1")) shouldBe false
            policy.allows(address("240.0.0.1")) shouldBe false
            policy.allows(address("255.255.255.255")) shouldBe false
        }

        "refuses the IPv4 documentation and benchmarking blocks" {
            policy.allows(address("192.0.2.1")) shouldBe false
            policy.allows(address("198.51.100.1")) shouldBe false
            policy.allows(address("203.0.113.1")) shouldBe false
            policy.allows(address("198.18.0.1")) shouldBe false
        }

        "refuses the IPv6 loopback and unspecified addresses" {
            policy.allows(address("::1")) shouldBe false
            policy.allows(address("::")) shouldBe false
        }

        "refuses an IPv6 unique local address" {
            policy.allows(address("fd00::1")) shouldBe false
        }

        "refuses an IPv6 link-local address" {
            policy.allows(address("fe80::1")) shouldBe false
        }

        "refuses an IPv6 multicast address" {
            policy.allows(address("ff02::1")) shouldBe false
        }

        "refuses the NAT64 well-known prefix 64:ff9b::/96" {
            policy.allows(address("64:ff9b::808:808")) shouldBe false
        }

        "refuses the local-use NAT64 prefix 64:ff9b:1::/48" {
            policy.allows(address("64:ff9b:1::1")) shouldBe false
        }

        "refuses the 6to4 block 2002::/16, which carries an IPv4 address" {
            policy.allows(address("2002:808:808::1")) shouldBe false
        }

        "refuses the Teredo block 2001::/32" {
            policy.allows(address("2001:0:4136:e378::1")) shouldBe false
        }

        "refuses the IPv6 documentation block 2001:db8::/32" {
            policy.allows(address("2001:db8::1")) shouldBe false
        }

        "refuses the IPv6 documentation block 3fff::/20" {
            policy.allows(address("3fff::1")) shouldBe false
        }

        "refuses an IPv4-mapped IPv6 address, even when its IPv4 part is public" {
            policy.allows(unconvertedIpv6(mappedPublic)) shouldBe false
        }

        "refuses an IPv4-compatible IPv6 address, even when its IPv4 part is public" {
            policy.allows(unconvertedIpv6(ipv6Bytes(*IntArray(12), 8, 8, 8, 8))) shouldBe false
        }

        "allows a public IPv4 address" {
            policy.allows(address("8.8.8.8")) shouldBe true
            policy.allows(address("223.255.255.255")) shouldBe true
        }

        "allows a public IPv6 address" {
            policy.allows(address("2606:4700:4700::1111")) shouldBe true
            policy.allows(address("2001:4860:4860::8888")) shouldBe true
        }
    })
