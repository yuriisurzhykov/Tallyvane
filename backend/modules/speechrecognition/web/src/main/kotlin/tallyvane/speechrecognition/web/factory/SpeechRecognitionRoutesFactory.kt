package tallyvane.speechrecognition.web.factory

import tallyvane.platform.http.RouteModule
import tallyvane.speechrecognition.application.usecase.show.ShowSpeechRecognitionConfigurationUseCase
import tallyvane.speechrecognition.web.route.SpeechRecognitionConfigurationRoutes

/**
 * Builds the speech recognition routes for the composition root.
 */
public class SpeechRecognitionRoutesFactory {
    public fun configuration(show: ShowSpeechRecognitionConfigurationUseCase): RouteModule =
        SpeechRecognitionConfigurationRoutes(show)

    override fun toString(): String = "SpeechRecognitionRoutesFactory"
}
