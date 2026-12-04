package tallyvane.speechrecognition.application.usecase.show

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import tallyvane.speechrecognition.application.port.SpeechRecognitionConfigurationProvider
import tallyvane.speechrecognition.domain.configuration.SpeechRecognitionConfiguration
import tallyvane.speechrecognition.domain.configuration.SpeechRecognitionProviderKind

private val BROWSER = SpeechRecognitionConfiguration(
    SpeechRecognitionProviderKind.BuiltIntoBrowser,
    listOf("ru-RU", "en-US"),
    null,
)

class ShowSpeechRecognitionConfigurationSpec : StringSpec() {
    init {
        "shows the configuration the provider gives" {
            val provider = object : SpeechRecognitionConfigurationProvider {
                override fun current(): SpeechRecognitionConfiguration = BROWSER
            }

            val outcome = ShowSpeechRecognitionConfigurationUseCase.ShowSpeechRecognitionConfiguration(provider).show()

            outcome.shouldBeInstanceOf<ShowSpeechRecognitionConfigurationOutcome.Shown>()
            outcome.configuration shouldBe BROWSER
        }

        "asks the provider again on every call, and keeps nothing itself" {
            var asked = 0
            val provider = object : SpeechRecognitionConfigurationProvider {
                override fun current(): SpeechRecognitionConfiguration {
                    asked += 1
                    return BROWSER
                }
            }
            val useCase = ShowSpeechRecognitionConfigurationUseCase.ShowSpeechRecognitionConfiguration(provider)

            useCase.show()
            useCase.show()

            asked shouldBe 2
        }
    }
}
