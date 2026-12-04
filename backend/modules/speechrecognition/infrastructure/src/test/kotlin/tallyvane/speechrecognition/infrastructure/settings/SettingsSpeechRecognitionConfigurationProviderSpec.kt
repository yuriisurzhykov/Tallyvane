package tallyvane.speechrecognition.infrastructure.settings

import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import tallyvane.speechrecognition.domain.configuration.SpeechRecognitionProviderKind

class SettingsSpeechRecognitionConfigurationProviderSpec : StringSpec() {
    init {
        "defaults to the browser's recognition in Russian and English when nothing is set" {
            val configuration = SettingsSpeechRecognitionConfigurationProvider(null, null).current()

            configuration.kind shouldBe SpeechRecognitionProviderKind.BuiltIntoBrowser
            configuration.languages shouldBe listOf("ru-RU", "en-US")
            configuration.upload shouldBe null
        }

        "treats blank settings as not set" {
            val configuration = SettingsSpeechRecognitionConfigurationProvider("  ", "").current()

            configuration.kind shouldBe SpeechRecognitionProviderKind.BuiltIntoBrowser
            configuration.languages shouldBe listOf("ru-RU", "en-US")
        }

        "splits the languages on commas and trims them" {
            val configuration = SettingsSpeechRecognitionConfigurationProvider(
                "built_into_browser",
                " de-DE , fr-FR ,",
            ).current()

            configuration.languages shouldBe listOf("de-DE", "fr-FR")
        }

        "refuses a kind it does not know" {
            shouldThrow<IllegalArgumentException> {
                SettingsSpeechRecognitionConfigurationProvider("through_backend", null)
            }
        }

        "refuses a list of languages that holds no language" {
            shouldThrow<IllegalArgumentException> {
                SettingsSpeechRecognitionConfigurationProvider(null, " , ,")
            }
        }
    }
}
