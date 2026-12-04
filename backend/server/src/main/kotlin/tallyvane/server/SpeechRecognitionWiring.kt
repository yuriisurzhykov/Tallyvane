package tallyvane.server

import tallyvane.platform.http.RouteModule
import tallyvane.server.config.Configuration
import tallyvane.speechrecognition.application.port.SpeechRecognitionConfigurationProvider
import tallyvane.speechrecognition.application.usecase.show.ShowSpeechRecognitionConfigurationUseCase
import tallyvane.speechrecognition.infrastructure.factory.SpeechRecognitionInfrastructureFactory
import tallyvane.speechrecognition.web.factory.SpeechRecognitionRoutesFactory

/**
 * `speechrecognition`: which speech recognition the client uses. Nothing is stored; the answer comes from the
 * settings of the deploy, which are checked when this class is built.
 */
public class SpeechRecognitionWiring(configuration: Configuration) {
    private val provider: SpeechRecognitionConfigurationProvider =
        SpeechRecognitionInfrastructureFactory().configurationProvider(
            kind = configuration.speechRecognition.kind,
            languages = configuration.speechRecognition.languages,
        )

    private val show: ShowSpeechRecognitionConfigurationUseCase by lazy {
        ShowSpeechRecognitionConfigurationUseCase.ShowSpeechRecognitionConfiguration(provider)
    }

    /**
     * The routes this module serves.
     */
    public val routes: List<RouteModule> by lazy {
        listOf(SpeechRecognitionRoutesFactory().configuration(show))
    }

    override fun toString(): String = "SpeechRecognitionWiring"
}
