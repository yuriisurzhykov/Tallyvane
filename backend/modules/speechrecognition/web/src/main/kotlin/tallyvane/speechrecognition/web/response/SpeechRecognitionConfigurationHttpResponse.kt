package tallyvane.speechrecognition.web.response

import kotlinx.serialization.Serializable
import tallyvane.speechrecognition.domain.configuration.SpeechRecognitionConfiguration

/**
 * The body of `GET /speech-recognition-configuration`. The three upload fields are present only when the backend
 * recognizes the audio; a field that is not there is left out of the JSON, not sent as `null`.
 */
@Serializable
internal class SpeechRecognitionConfigurationHttpResponse(
    val kind: String,
    val languages: List<String>,
    val uploadPath: String? = null,
    val audioContentType: String? = null,
    val maximumSeconds: Int? = null,
) {
    override fun toString(): String = "SpeechRecognitionConfigurationHttpResponse($kind)"

    companion object {
        /**
         * Splits the enum name at each capital letter, so `BuiltIntoBrowser` becomes the wire name
         * `built_into_browser` without a table that could fall out of step with the enum.
         */
        private val WORD_START = Regex("(?<=[a-z])(?=[A-Z])")

        fun of(configuration: SpeechRecognitionConfiguration): SpeechRecognitionConfigurationHttpResponse {
            val upload = configuration.upload
            return SpeechRecognitionConfigurationHttpResponse(
                kind = configuration.kind.name.replace(WORD_START, "_").lowercase(),
                languages = configuration.languages,
                uploadPath = upload?.uploadPath,
                audioContentType = upload?.audioContentType,
                maximumSeconds = upload?.maximumSeconds,
            )
        }
    }
}
