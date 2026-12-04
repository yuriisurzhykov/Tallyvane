package tallyvane.platform.webpage

import java.net.URI
import java.net.URISyntaxException

/**
 * A web address a person sent us, accepted only when it names a remote web page that may be fetched.
 *
 * Only plain `http` and `https` addresses with a host name and no user information pass, so a link
 * cannot smuggle in a local file, another protocol or a password.
 */
public class WebPageAddress private constructor(public val uri: URI) {
    /**
     * Reads a web page address from text the person typed or pasted.
     */
    public companion object {
        /**
         * The address parsed from [raw], or null for text that is not an address this platform accepts.
         */
        public fun of(raw: String): WebPageAddress? = Parsing(raw).address()
    }

    /**
     * Reads the raw text once and decides whether it is an acceptable web address.
     */
    private class Parsing(private val raw: String) {
        fun address(): WebPageAddress? {
            val uri = parsedOrNull() ?: return null
            val accepted = isWebScheme(uri) && uri.host != null && uri.rawUserInfo == null
            return if (accepted) WebPageAddress(uri) else null
        }

        private fun parsedOrNull(): URI? = try {
            URI(raw)
        } catch (ignored: URISyntaxException) {
            null
        }

        private fun isWebScheme(uri: URI): Boolean =
            "http".equals(uri.scheme, ignoreCase = true) || "https".equals(uri.scheme, ignoreCase = true)
    }

    override fun equals(other: Any?): Boolean = other is WebPageAddress && uri == other.uri

    override fun hashCode(): Int = uri.hashCode()

    override fun toString(): String = "WebPageAddress"
}
