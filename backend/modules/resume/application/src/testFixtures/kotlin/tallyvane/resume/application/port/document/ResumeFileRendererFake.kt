package tallyvane.resume.application.port.document

import tallyvane.resume.application.model.file.ResumeFileFormat
import tallyvane.resume.application.model.file.ResumeFileRenderingOutcome
import tallyvane.resume.domain.snapshot.ResumeDocument

/**
 * A [ResumeFileRenderer] for one [format] that answers every document with a fixed [outcome] and keeps every document
 * it was asked to render.
 */
class ResumeFileRendererFake(override val format: ResumeFileFormat, private val outcome: ResumeFileRenderingOutcome) :
    ResumeFileRenderer {
    private val asked = mutableListOf<ResumeDocument>()

    /**
     * The documents the fake was asked to render, in order.
     */
    val documents: List<ResumeDocument> get() = asked.toList()

    override suspend fun render(document: ResumeDocument): ResumeFileRenderingOutcome {
        asked += document
        return outcome
    }

    override fun toString(): String = "ResumeFileRendererFake(${format.key}, ${asked.size})"
}
