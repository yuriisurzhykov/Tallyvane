package tallyvane.speechrecognition.application.usecase.show

import tallyvane.speechrecognition.domain.configuration.SpeechRecognitionConfiguration

/**
 * What asking for the speech recognition configuration answers. It has one answer, and no refusal.
 */
public sealed interface ShowSpeechRecognitionConfigurationOutcome {
    public class Shown(public val configuration: SpeechRecognitionConfiguration) :
        ShowSpeechRecognitionConfigurationOutcome {
        override fun equals(other: Any?): Boolean = other is Shown && other.configuration == configuration

        override fun hashCode(): Int = configuration.hashCode()

        override fun toString(): String = "Shown($configuration)"
    }
}
