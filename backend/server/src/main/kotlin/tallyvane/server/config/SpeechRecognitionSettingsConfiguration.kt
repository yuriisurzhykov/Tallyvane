package tallyvane.server.config

/**
 * The speech recognition settings as the deploy wrote them, both optional and still unchecked. The provider
 * built from them is what refuses a bad value, when the process starts.
 */
public class SpeechRecognitionSettingsConfiguration(public val kind: String?, public val languages: String?) {
    override fun toString(): String = "SpeechRecognitionSettingsConfiguration"
}
