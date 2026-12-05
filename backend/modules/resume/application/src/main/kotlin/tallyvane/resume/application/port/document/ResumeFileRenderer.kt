package tallyvane.resume.application.port.document

import tallyvane.resume.application.model.file.ResumeFileFormat
import tallyvane.resume.application.model.file.ResumeFileRenderingOutcome
import tallyvane.resume.domain.snapshot.ResumeDocument

/**
 * Makes the file of one format from a resume document.
 *
 * Never called inside a transaction, because rendering takes time and runs an outside program or a library. A renderer
 * that cannot show a document answers a failed outcome; it does not throw.
 */
public interface ResumeFileRenderer {
    /**
     * The format of the files this renderer makes.
     */
    public val format: ResumeFileFormat

    /**
     * The file of [document] in [format], or the reason no file was made.
     */
    public suspend fun render(document: ResumeDocument): ResumeFileRenderingOutcome
}
