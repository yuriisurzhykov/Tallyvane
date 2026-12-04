package tallyvane.platform.webpage.http

import tallyvane.platform.webpage.guard.AddressPolicy
import java.net.InetAddress
import java.net.InetSocketAddress
import java.net.Socket
import javax.net.SocketFactory

/**
 * Hands the HTTP client sockets that check every address they connect to against the policy.
 *
 * The client creates its sockets here and connects them, so the policy sees the address the connection goes to.
 * The overloads that take a host or an address connect right away and go through the same check.
 */
internal class AddressCheckedSocketFactory(private val policy: AddressPolicy) : SocketFactory() {
    override fun createSocket(): Socket = AddressCheckedSocket(policy)

    override fun createSocket(host: String, port: Int): Socket = connected(InetSocketAddress(host, port))

    override fun createSocket(host: String, port: Int, localHost: InetAddress, localPort: Int): Socket =
        bound(localHost, localPort, InetSocketAddress(host, port))

    override fun createSocket(host: InetAddress, port: Int): Socket = connected(InetSocketAddress(host, port))

    override fun createSocket(host: InetAddress, port: Int, localAddress: InetAddress, localPort: Int): Socket =
        bound(localAddress, localPort, InetSocketAddress(host, port))

    private fun connected(endpoint: InetSocketAddress): Socket =
        AddressCheckedSocket(policy).also { it.connect(endpoint) }

    private fun bound(local: InetAddress, localPort: Int, endpoint: InetSocketAddress): Socket =
        AddressCheckedSocket(policy).also {
            it.bind(InetSocketAddress(local, localPort))
            it.connect(endpoint)
        }

    override fun toString(): String = "AddressCheckedSocketFactory"
}
