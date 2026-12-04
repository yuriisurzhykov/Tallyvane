package tallyvane.resume.application.flow

/**
 * How long the texts a person gives a resume may be, in characters: a line of the resume, and an instruction to rewrite
 * one line. Longer texts are refused before anything is asked of the model or written.
 */
public object ResumeTextLimits {
    public const val LINE: Int = 250
    public const val INSTRUCTION: Int = 1000
}
