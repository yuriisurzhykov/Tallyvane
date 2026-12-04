package tallyvane.speechrecognition.application.usecase.show

import tallyvane.platform.kernel.UseCase
import tallyvane.speechrecognition.application.port.SpeechRecognitionConfigurationProvider

/**
 * Tells the client which speech recognition to use, so that it asks the server instead of guessing. It reads
 * the configuration and keeps nothing.
 */
public interface ShowSpeechRecognitionConfigurationUseCase : UseCase {
    public suspend fun show(): ShowSpeechRecognitionConfigurationOutcome

    public class ShowSpeechRecognitionConfiguration(private val provider: SpeechRecognitionConfigurationProvider) :
        ShowSpeechRecognitionConfigurationUseCase {
        override suspend fun show(): ShowSpeechRecognitionConfigurationOutcome =
            ShowSpeechRecognitionConfigurationOutcome.Shown(provider.current())

        override fun toString(): String = "ShowSpeechRecognitionConfiguration"
    }
}
