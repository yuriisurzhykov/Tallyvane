package tallyvane.speechrecognition.domain.configuration

/**
 * Where the browser sends its audio when this backend does the recognizing: the path, the audio type and the
 * longest recording in seconds the backend takes.
 */
public class BackendAudioUpload(
    public val uploadPath: String,
    public val audioContentType: String,
    public val maximumSeconds: Int,
) {
    override fun equals(other: Any?): Boolean = other is BackendAudioUpload &&
        other.uploadPath == uploadPath &&
        other.audioContentType == audioContentType &&
        other.maximumSeconds == maximumSeconds

    override fun hashCode(): Int = listOf(uploadPath, audioContentType, maximumSeconds).hashCode()

    override fun toString(): String = "BackendAudioUpload($maximumSeconds s)"
}
