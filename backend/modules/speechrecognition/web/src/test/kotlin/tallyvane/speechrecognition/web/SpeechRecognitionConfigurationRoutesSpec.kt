package tallyvane.speechrecognition.web

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldNotContain
import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsText
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.server.testing.testApplication
import tallyvane.platform.http.APP_ORIGIN
import tallyvane.platform.http.Api
import tallyvane.platform.http.Caller
import tallyvane.platform.http.Callers
import tallyvane.platform.http.Surfaces
import tallyvane.platform.http.TraceHeader
import tallyvane.platform.http.problems.FailureTranslator
import tallyvane.platform.idempotency.LedgerFake
import tallyvane.platform.kernel.ClockFake
import tallyvane.platform.kernel.IdGeneratorFake
import tallyvane.platform.kernel.TransactionRunnerFake
import tallyvane.speechrecognition.application.port.SpeechRecognitionConfigurationProvider
import tallyvane.speechrecognition.application.usecase.show.ShowSpeechRecognitionConfigurationUseCase
import tallyvane.speechrecognition.domain.configuration.BackendAudioUpload
import tallyvane.speechrecognition.domain.configuration.SpeechRecognitionConfiguration
import tallyvane.speechrecognition.domain.configuration.SpeechRecognitionProviderKind
import tallyvane.speechrecognition.web.factory.SpeechRecognitionRoutesFactory
import kotlin.time.Instant
import kotlin.uuid.Uuid

private val ADA: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000a1")
private val SESSION: Uuid = Uuid.parse("0199a000-0000-7000-8000-0000000000e1")
private val AT: Instant = Instant.parse("2026-12-03T09:00:00Z")
private val BROWSER = SpeechRecognitionConfiguration(
    SpeechRecognitionProviderKind.BuiltIntoBrowser,
    listOf("ru-RU", "en-US"),
    null,
)
private val BACKEND = SpeechRecognitionConfiguration(
    SpeechRecognitionProviderKind.ThroughBackend,
    listOf("en-US"),
    BackendAudioUpload("/api/v1/speech/audio", "audio/webm", 60),
)

class SpeechRecognitionConfigurationRoutesSpec : StringSpec() {
    init {
        "shows the browser's recognition in snake_case, never cached, and no upload fields" {
            testApplication {
                application { api(BROWSER, Callers { Caller.Signed(ADA, SESSION) }).install(this) }

                val answer = client.get("/api/v1/speech-recognition-configuration")

                answer.status shouldBe HttpStatusCode.OK
                answer.headers[HttpHeaders.CacheControl] shouldBe "no-store"
                val body = answer.bodyAsText()
                body shouldContain "\"kind\":\"built_into_browser\""
                body shouldContain "\"languages\":[\"ru-RU\",\"en-US\"]"
                body shouldNotContain "upload_path"
                body shouldNotContain "audio_content_type"
                body shouldNotContain "maximum_seconds"
            }
        }

        "shows the upload fields when the backend recognizes the audio" {
            testApplication {
                application { api(BACKEND, Callers { Caller.Signed(ADA, SESSION) }).install(this) }

                val body = client.get("/api/v1/speech-recognition-configuration").bodyAsText()

                body shouldContain "\"kind\":\"through_backend\""
                body shouldContain "\"upload_path\":\"/api/v1/speech/audio\""
                body shouldContain "\"audio_content_type\":\"audio/webm\""
                body shouldContain "\"maximum_seconds\":60"
            }
        }

        "is closed to a request with no session" {
            testApplication {
                application { api(BROWSER, Callers.Anonymous()).install(this) }

                val answer = client.get("/api/v1/speech-recognition-configuration")

                answer.status shouldBe HttpStatusCode.Unauthorized
            }
        }
    }

    private fun provider(configuration: SpeechRecognitionConfiguration): SpeechRecognitionConfigurationProvider =
        object : SpeechRecognitionConfigurationProvider {
            override fun current(): SpeechRecognitionConfiguration = configuration
        }

    private fun api(configuration: SpeechRecognitionConfiguration, callers: Callers): Api {
        val show = ShowSpeechRecognitionConfigurationUseCase.ShowSpeechRecognitionConfiguration(provider(configuration))
        return Api(
            routes = listOf(SpeechRecognitionRoutesFactory().configuration(show)),
            failures = FailureTranslator.Chained(emptyList()),
            trace = TraceHeader(IdGeneratorFake()),
            ledger = LedgerFake(TransactionRunnerFake(), ClockFake(AT)),
            callers = callers,
            surfaces = Surfaces(APP_ORIGIN, "https://admin.example.test"),
        )
    }
}
