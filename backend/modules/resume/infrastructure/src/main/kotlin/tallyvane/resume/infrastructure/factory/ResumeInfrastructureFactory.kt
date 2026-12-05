package tallyvane.resume.infrastructure.factory

import tallyvane.platform.exec.ExternalProcessRunner
import tallyvane.platform.llm.core.Model
import tallyvane.platform.worddocument.factory.WordDocumentFactory
import tallyvane.resume.application.port.document.ResumeFileReadabilityVerifier
import tallyvane.resume.application.port.document.ResumeFileRenderer
import tallyvane.resume.application.port.model.ResumeLineWriter
import tallyvane.resume.application.port.storage.FrozenResumeSnapshotRepository
import tallyvane.resume.application.port.storage.ResumeRepository
import tallyvane.resume.infrastructure.model.LanguageModelResumeLineWriter
import tallyvane.resume.infrastructure.persistence.PostgresFrozenResumeSnapshotRepository
import tallyvane.resume.infrastructure.persistence.PostgresResumeRepository
import tallyvane.resume.infrastructure.render.PdfBoxResumeFileReadabilityVerifier
import tallyvane.resume.infrastructure.render.TypstPdfResumeFileRenderer
import tallyvane.resume.infrastructure.render.WordResumeFileRenderer

/**
 * Hands out the adapters of `resume` as the ports its application layer speaks to.
 */
public class ResumeInfrastructureFactory {
    /**
     * Where the resumes of people are kept, with their sections and lines, in the `resume` schema.
     */
    public fun resumes(): ResumeRepository = PostgresResumeRepository()

    /**
     * Where the copies of sent resumes are kept, one per account and vacancy, in the `resume` schema.
     */
    public fun frozenSnapshots(): FrozenResumeSnapshotRepository = PostgresFrozenResumeSnapshotRepository()

    /**
     * Writes the lines of a resume and rewrites one line by the person's instruction, with [model].
     */
    public fun resumeLineWriter(model: Model): ResumeLineWriter = LanguageModelResumeLineWriter(model)

    /**
     * Makes the Word file of a resume, written by the platform's Word writer.
     */
    public fun wordResumeFileRenderer(): ResumeFileRenderer = WordResumeFileRenderer(WordDocumentFactory().writer())

    /**
     * Makes the PDF of a resume by running the Typst compiler at [typstProgram] through [runner].
     */
    public fun typstPdfResumeFileRenderer(
        runner: ExternalProcessRunner,
        typstProgram: java.nio.file.Path,
    ): ResumeFileRenderer = TypstPdfResumeFileRenderer(runner, typstProgram)

    /**
     * Reads a rendered PDF back with PDFBox to check that its expected lines are in it, in order.
     */
    public fun resumeFileReadabilityVerifier(): ResumeFileReadabilityVerifier = PdfBoxResumeFileReadabilityVerifier()

    override fun toString(): String = "ResumeInfrastructureFactory(schema=resume)"
}
