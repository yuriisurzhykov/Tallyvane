package tallyvane.platform.http.download

import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.server.application.ApplicationCall
import io.ktor.server.response.respondBytes
import java.net.URLEncoder
import kotlin.text.Charsets.UTF_8

/**
 * A binary file sent as an attachment, so a browser saves it instead of showing it, and no cache keeps
 * it. The name loses the characters that could end the quoted header value early.
 */
public class FileAttachmentResponse(
    private val fileName: String,
    private val contentType: ContentType,
    private val bytes: ByteArray,
) {
    /**
     * Sends the file as the answer of [call].
     */
    public suspend fun sendTo(call: ApplicationCall) {
        val name = fileName.filterNot { it in UNSAFE_NAME_CHARACTERS }
        call.response.headers.append(HttpHeaders.ContentDisposition, disposition(name))
        call.response.headers.append(HttpHeaders.CacheControl, NO_STORE)
        // Set here rather than left to the edge: a browser that sniffs a file could run it as a page.
        call.response.headers.append(NOSNIFF_HEADER, NOSNIFF)
        call.respondBytes(bytes, contentType)
    }

    override fun toString(): String = "FileAttachmentResponse(contentType=$contentType, size=${bytes.size})"

    /**
     * The plain name for old clients, where anything outside printable ASCII becomes `_`, and the exact
     * name for those that read `filename*`, percent-encoded as UTF-8 (RFC 6266).
     */
    private fun disposition(name: String): String {
        val ascii = name.map { if (it.code in PRINTABLE_ASCII) it else '_' }.joinToString("")
        val encoded = URLEncoder.encode(name, UTF_8).replace("+", "%20").replace("*", "%2A")
        return "attachment; filename=\"$ascii\"; filename*=UTF-8''$encoded"
    }

    private companion object {
        const val NO_STORE = "no-store"

        const val NOSNIFF_HEADER = "X-Content-Type-Options"

        const val NOSNIFF = "nosniff"

        val PRINTABLE_ASCII = 0x20..0x7E

        val UNSAFE_NAME_CHARACTERS = setOf('"', '\\', '/', '\r', '\n')
    }
}
