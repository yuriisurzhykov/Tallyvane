package tallyvane.speechrecognition.domain.configuration

import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe

private val UPLOAD = BackendAudioUpload("/speech/audio", "audio/webm", 60)

class SpeechRecognitionConfigurationSpec : StringSpec() {
    init {
        "accepts the browser's recognition with languages and no upload" {
            val configuration = SpeechRecognitionConfiguration(
                SpeechRecognitionProviderKind.BuiltIntoBrowser,
                listOf("ru-RU", "en-US"),
                null,
            )

            configuration.upload shouldBe null
        }

        "accepts the backend's recognition only with an upload" {
            val configuration = SpeechRecognitionConfiguration(
                SpeechRecognitionProviderKind.ThroughBackend,
                listOf("en-US"),
                UPLOAD,
            )

            configuration.upload shouldBe UPLOAD
        }

        "refuses a configuration with no language" {
            shouldThrow<IllegalArgumentException> {
                SpeechRecognitionConfiguration(SpeechRecognitionProviderKind.BuiltIntoBrowser, emptyList(), null)
            }
        }

        "refuses the backend's recognition without an upload" {
            shouldThrow<IllegalArgumentException> {
                SpeechRecognitionConfiguration(SpeechRecognitionProviderKind.ThroughBackend, listOf("en-US"), null)
            }
        }

        "refuses the browser's recognition with an upload" {
            shouldThrow<IllegalArgumentException> {
                SpeechRecognitionConfiguration(
                    SpeechRecognitionProviderKind.BuiltIntoBrowser,
                    listOf("en-US"),
                    UPLOAD,
                )
            }
        }
    }
}
