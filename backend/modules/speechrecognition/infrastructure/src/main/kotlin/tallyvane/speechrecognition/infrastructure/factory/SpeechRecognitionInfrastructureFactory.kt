package tallyvane.speechrecognition.infrastructure.factory

import tallyvane.speechrecognition.application.port.SpeechRecognitionConfigurationProvider
import tallyvane.speechrecognition.infrastructure.settings.SettingsSpeechRecognitionConfigurationProvider

/**
 * Builds the speech recognition adapters for the composition root.
 */
public class SpeechRecognitionInfrastructureFactory {
    /**
     * Builds the provider from the two settings of the deploy, both optional. A blank kind means the browser's
     * recognition; a blank list of languages means Russian and English.
     *
     * @throws IllegalArgumentException when a setting is not one this build knows, with the reason in its message.
     */
    public fun configurationProvider(kind: String?, languages: String?): SpeechRecognitionConfigurationProvider =
        SettingsSpeechRecognitionConfigurationProvider(kind, languages)

    override fun toString(): String = "SpeechRecognitionInfrastructureFactory"
}
