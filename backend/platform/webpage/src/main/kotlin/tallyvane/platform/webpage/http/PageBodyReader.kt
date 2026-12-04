package tallyvane.platform.webpage.http

import okhttp3.MediaType
import okhttp3.Response
import okio.BufferedSource
import tallyvane.platform.webpage.WebPageAddress
import tallyvane.platform.webpage.WebPageFetchingOutcome
import tallyvane.platform.webpage.html.VisibleTextExtraction

/**
 * Turns the body of a successful answer into the outcome a caller sees: visible text, or the reason it was not read.
 *
 * Only HTML and plain text are read. The size is checked before the body is decoded, so an oversized page is
 * refused without being held in memory.
 */
internal class PageBodyReader(private val extraction: VisibleTextExtraction) {
    /**
     * The outcome for the body of [response], which was fetched from [address].
     */
    fun outcomeOf(response: Response, address: WebPageAddress): WebPageFetchingOutcome {
        val media = response.body.contentType()
        return if (media == null || !isReadable(media)) {
            WebPageFetchingOutcome.NotText()
        } else {
            readText(response.body.source(), media, address)
        }
    }

    private fun isReadable(media: MediaType): Boolean = media.type == "text" && media.subtype in READABLE_SUBTYPES

    private fun readText(source: BufferedSource, media: MediaType, address: WebPageAddress): WebPageFetchingOutcome =
        if (source.request(MAX_BYTES + 1)) {
            WebPageFetchingOutcome.TooLarge()
        } else {
            val raw = source.readString(media.charset() ?: Charsets.UTF_8)
            val text = if (media.subtype == "html") extraction.textOf(raw) else raw
            WebPageFetchingOutcome.Fetched(text, address.uri)
        }

    override fun toString(): String = "PageBodyReader"

    private companion object {
        const val MAX_BYTES = 2L * 1024 * 1024
        val READABLE_SUBTYPES = setOf("html", "plain")
    }
}
