package tallyvane.speechrecognition.web.route

import io.ktor.http.HttpHeaders
import io.ktor.server.response.header
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.get
import tallyvane.platform.http.BasePath
import tallyvane.platform.http.RouteModule
import tallyvane.speechrecognition.application.usecase.show.ShowSpeechRecognitionConfigurationOutcome
import tallyvane.speechrecognition.application.usecase.show.ShowSpeechRecognitionConfigurationUseCase
import tallyvane.speechrecognition.web.response.SpeechRecognitionConfigurationHttpResponse

/**
 * `GET /speech-recognition-configuration`: which speech recognition the client uses. It is closed to anyone
 * without a session, and never cached.
 */
internal class SpeechRecognitionConfigurationRoutes(private val show: ShowSpeechRecognitionConfigurationUseCase) :
    RouteModule {
    override val basePath: BasePath = BasePath("/speech-recognition-configuration")

    override fun install(route: Route) {
        route.get {
            call.response.header(HttpHeaders.CacheControl, "no-store")
            when (val outcome = show.show()) {
                is ShowSpeechRecognitionConfigurationOutcome.Shown ->
                    call.respond(SpeechRecognitionConfigurationHttpResponse.of(outcome.configuration))
            }
        }
    }

    override fun toString(): String = "SpeechRecognitionConfigurationRoutes"
}
