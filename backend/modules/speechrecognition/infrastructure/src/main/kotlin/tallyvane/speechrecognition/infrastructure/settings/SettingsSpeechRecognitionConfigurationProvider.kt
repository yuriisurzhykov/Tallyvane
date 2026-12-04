package tallyvane.speechrecognition.infrastructure.settings

import tallyvane.speechrecognition.application.port.SpeechRecognitionConfigurationProvider
import tallyvane.speechrecognition.domain.configuration.SpeechRecognitionConfiguration
import tallyvane.speechrecognition.domain.configuration.SpeechRecognitionProviderKind

/**
 * Builds the speech recognition configuration from the two values the deploy gives it. It checks them when it
 * is built, not when it is asked, so a wrong value stops the process at startup. It reads no environment itself;
 * the caller passes the values in.
 */
internal class SettingsSpeechRecognitionConfigurationProvider(kind: String?, languages: String?) :
    SpeechRecognitionConfigurationProvider {
    private val configuration: SpeechRecognitionConfiguration = SpeechRecognitionConfiguration(
        kind = kindOf(kind),
        languages = languagesOf(languages),
        upload = null,
    )

    override fun current(): SpeechRecognitionConfiguration = configuration

    override fun toString(): String = "SettingsSpeechRecognitionConfigurationProvider"

    private fun kindOf(raw: String?): SpeechRecognitionProviderKind {
        val value = raw?.trim()?.takeIf { it.isNotEmpty() } ?: BUILT_INTO_BROWSER
        require(value == BUILT_INTO_BROWSER) {
            "The speech recognition kind is not known; the only one for now is $BUILT_INTO_BROWSER."
        }
        return SpeechRecognitionProviderKind.BuiltIntoBrowser
    }

    private fun languagesOf(raw: String?): List<String> {
        val value = raw?.takeIf { it.isNotBlank() } ?: DEFAULT_LANGUAGES
        return value.split(",").map { it.trim() }.filter { it.isNotEmpty() }
    }

    private companion object {
        const val BUILT_INTO_BROWSER = "built_into_browser"

        const val DEFAULT_LANGUAGES = "ru-RU,en-US"
    }
}
