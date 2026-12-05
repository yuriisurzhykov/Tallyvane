package tallyvane.resume.application.port.document

import tallyvane.resume.application.model.file.ResumeFileReadabilityOutcome

/**
 * Reads a rendered PDF back and checks that the expected lines are in it, in order.
 *
 * The file is untrusted input: a file that is not a PDF at all gives an unreadable outcome, never an exception.
 */
public interface ResumeFileReadabilityVerifier {
    /**
     * Whether every line of [expectedLines] can be read from [file] in the same order.
     */
    public fun verify(file: ByteArray, expectedLines: List<String>): ResumeFileReadabilityOutcome
}
