package tallyvane.speechrecognition.domain.configuration

/**
 * Who turns the voice into text: the browser the person uses, or this backend.
 *
 * Only the browser is offered for now. The backend option is named already, so that the answer keeps its shape
 * when the backend starts recognizing.
 */
public enum class SpeechRecognitionProviderKind {
    /**
     * The speech recognition the person's browser already has.
     */
    BuiltIntoBrowser,

    /**
     * This backend recognizes the audio that the browser sends it.
     */
    ThroughBackend,
}
