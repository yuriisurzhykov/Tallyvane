package tallyvane.speechrecognition.domain.configuration

/**
 * Which speech recognition the client uses, and in which languages. The upload is present exactly when the
 * backend recognizes the audio, because only then is there a place to send it.
 */
public class SpeechRecognitionConfiguration(
    public val kind: SpeechRecognitionProviderKind,
    public val languages: List<String>,
    public val upload: BackendAudioUpload?,
) {
    init {
        require(languages.isNotEmpty()) { "At least one recognition language is needed." }
        require((upload != null) == (kind == SpeechRecognitionProviderKind.ThroughBackend)) {
            "An audio upload is given exactly when the backend recognizes the audio."
        }
    }

    override fun equals(other: Any?): Boolean = other is SpeechRecognitionConfiguration &&
        other.kind == kind &&
        other.languages == languages &&
        other.upload == upload

    override fun hashCode(): Int = listOf(kind, languages, upload).hashCode()

    override fun toString(): String = "SpeechRecognitionConfiguration($kind)"
}
