package tallyvane.platform.webpage.http

import tallyvane.platform.webpage.guard.AddressPolicy
import java.net.InetSocketAddress
import java.net.Socket
import java.net.SocketAddress

/**
 * A socket that refuses to connect to any address the policy does not allow, judged on the address it dials.
 *
 * This is the last check, and it does not depend on how the address was written. A host name, a decimal or
 * zero-padded spelling of an IP address, or a literal all end as one resolved address in [connect], so the policy
 * is applied to what is actually reached. A refusal is raised before the connection is attempted.
 */
internal class AddressCheckedSocket(private val policy: AddressPolicy) : Socket() {
    override fun connect(endpoint: SocketAddress?) {
        connect(endpoint, 0)
    }

    override fun connect(endpoint: SocketAddress?, timeout: Int) {
        val address = (endpoint as? InetSocketAddress)?.address
        if (address == null || !policy.allows(address)) throw RefusedHostAddressException()
        super.connect(endpoint, timeout)
    }

    override fun toString(): String = "AddressCheckedSocket"
}
