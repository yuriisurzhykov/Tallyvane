package tallyvane.speechrecognition.application.port

import tallyvane.speechrecognition.domain.configuration.SpeechRecognitionConfiguration

/**
 * Gives the configuration of speech recognition that the deploy chose. The adapter reads it from the settings
 * of the deploy; nothing is kept per person.
 */
public interface SpeechRecognitionConfigurationProvider {
    public fun current(): SpeechRecognitionConfiguration
}
