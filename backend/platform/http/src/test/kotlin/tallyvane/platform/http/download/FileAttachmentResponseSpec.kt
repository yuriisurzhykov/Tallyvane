package tallyvane.platform.http.download

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.ktor.client.request.get
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsBytes
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.server.application.call
import io.ktor.server.routing.get
import io.ktor.server.routing.routing
import io.ktor.server.testing.testApplication

private val FILE_BYTES = byteArrayOf(0, 1, 2, -1, 127)

/**
 * A name with Cyrillic, quotes, slashes and a line break: the characters a header value must not carry.
 */
private const val HOSTILE_NAME = "Резюме \"final\"/..\\x\r\n.pdf"

private const val EXPECTED_DISPOSITION =
    "attachment; filename=\"______ final..x.pdf\"; " +
        "filename*=UTF-8''%D0%A0%D0%B5%D0%B7%D1%8E%D0%BC%D0%B5%20final..x.pdf"

/**
 * Asks for the file named [fileName] and hands the answer to [check].
 */
private suspend fun download(fileName: String, check: suspend (HttpResponse) -> Unit) {
    testApplication {
        application {
            routing {
                get("/file") {
                    FileAttachmentResponse(fileName, ContentType.Application.Pdf, FILE_BYTES).sendTo(call)
                }
            }
        }
        check(client.get("/file"))
    }
}

class FileAttachmentResponseSpec :
    StringSpec(
        {
            "a Cyrillic name with quotes and slashes is sent safely in both forms" {
                download(HOSTILE_NAME) { response ->
                    response.headers[HttpHeaders.ContentDisposition] shouldBe EXPECTED_DISPOSITION
                }
            }

            "the file is sent as the bytes given, never kept by a cache, and not sniffed" {
                download("report.pdf") { response ->
                    response.bodyAsBytes().toList() shouldBe FILE_BYTES.toList()
                    response.headers[HttpHeaders.CacheControl] shouldBe "no-store"
                    response.headers["X-Content-Type-Options"] shouldBe "nosniff"
                    response.headers[HttpHeaders.ContentType] shouldBe ContentType.Application.Pdf.toString()
                }
            }
        },
    )
