package tallyvane.platform.webpage.http

import java.io.IOException

/**
 * Raised inside the HTTP client when a host name resolves to an address the policy refuses.
 *
 * It is an [IOException] so the client treats it as a failed connection, and the fetcher recognises it by type
 * to answer a refusal rather than an ordinary unreachable page.
 */
internal class RefusedHostAddressException : IOException("the host name resolves to a refused address")
