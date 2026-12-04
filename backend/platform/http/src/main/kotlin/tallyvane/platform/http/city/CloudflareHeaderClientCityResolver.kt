package tallyvane.platform.http.city

import io.ktor.server.application.ApplicationCall
import kotlin.text.Charsets.ISO_8859_1
import kotlin.text.Charsets.UTF_8

/**
 * Reads the city from the `cf-ipcity` header that Cloudflare adds when its visitor location headers are
 * switched on. Cloudflare writes `XX` when it does not know the city, and that counts as no city.
 *
 * The header arrives as UTF-8 bytes, which the server reads as Latin-1 characters, so non-ASCII text is
 * decoded back to UTF-8 before it is used.
 */
public class CloudflareHeaderClientCityResolver : ClientCityResolver {
    override fun resolve(call: ApplicationCall): ClientCity? {
        val raw = call.request.headers[HEADER]?.let { readAsUtf8(it) }
        return ClientCity.of(raw)?.takeUnless { it.name == UNKNOWN }
    }

    private fun readAsUtf8(value: String): String =
        if (value.all { it.code < ASCII_LIMIT }) value else value.toByteArray(ISO_8859_1).toString(UTF_8)

    private companion object {
        const val HEADER = "cf-ipcity"

        const val UNKNOWN = "XX"

        const val ASCII_LIMIT = 128
    }
}
