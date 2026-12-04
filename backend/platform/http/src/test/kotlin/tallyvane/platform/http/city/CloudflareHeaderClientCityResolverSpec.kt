package tallyvane.platform.http.city

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.statement.bodyAsText
import io.ktor.server.application.call
import io.ktor.server.response.respondText
import io.ktor.server.routing.get
import io.ktor.server.routing.routing
import io.ktor.server.testing.testApplication
import kotlin.text.Charsets.ISO_8859_1
import kotlin.text.Charsets.UTF_8

private const val NO_CITY = "none"

private const val CAP = 80

private val RESOLVER = CloudflareHeaderClientCityResolver()

/**
 * What the resolver tells for a request that carries [cityHeader] as its `cf-ipcity`, or nothing when it is
 * null. A text is sent as the server would read it: UTF-8 bytes seen as Latin-1 characters.
 */
private suspend fun cityFor(cityHeader: String?): String {
    var told = ""
    testApplication {
        application {
            routing {
                get("/city") { call.respondText(RESOLVER.resolve(call)?.name ?: NO_CITY) }
            }
        }
        told = client.get("/city") {
            if (cityHeader != null) header("cf-ipcity", cityHeader)
        }.bodyAsText()
    }
    return told
}

private fun asTheServerReads(utf8Text: String): String = utf8Text.toByteArray(UTF_8).toString(ISO_8859_1)

class CloudflareHeaderClientCityResolverSpec :
    StringSpec(
        {
            "reads the city from the cf-ipcity header" {
                cityFor("Lviv") shouldBe "Lviv"
            }

            "a missing header gives no city" {
                cityFor(null) shouldBe NO_CITY
            }

            "an empty value gives no city" {
                cityFor("") shouldBe NO_CITY
            }

            "the unknown marker XX gives no city" {
                cityFor("XX") shouldBe NO_CITY
            }

            "decodes a Cyrillic city written as UTF-8 and read as Latin-1" {
                cityFor(asTheServerReads("Київ")) shouldBe "Київ"
            }

            "decodes a diacritic city written as UTF-8 and read as Latin-1" {
                cityFor(asTheServerReads("Málaga")) shouldBe "Málaga"
            }

            "caps a long city value at 80 characters" {
                cityFor("b".repeat(CAP + 40)) shouldBe "b".repeat(CAP)
            }
        },
    )
