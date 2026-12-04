package tallyvane.platform.webpage.guard

import java.net.InetAddress

/**
 * Says whether a web page may be requested from one address.
 *
 * An interface so a test can admit a local server while the production policy keeps refusing it; the fetcher
 * depends on the rule, not on the one class that implements it.
 */
internal fun interface AddressPolicy {
    /**
     * True when a page may be requested from [address].
     */
    fun allows(address: InetAddress): Boolean
}
