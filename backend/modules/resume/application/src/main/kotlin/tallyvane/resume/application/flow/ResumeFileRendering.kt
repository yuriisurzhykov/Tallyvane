package tallyvane.resume.application.flow

import tallyvane.resume.application.model.file.ResumeFileFormat
import tallyvane.resume.application.port.document.ResumeFileReadabilityVerifier
import tallyvane.resume.application.port.document.ResumeFileRenderer

/**
 * The renderers of the file formats and the verifier that reads a rendered PDF back. Grouped so a use case takes one
 * collaborator for both, the way [ResumeStorage] groups the storage.
 */
public class ResumeFileRendering(
    public val renderers: List<ResumeFileRenderer>,
    public val verifier: ResumeFileReadabilityVerifier,
) {
    /**
     * The renderer of [format], or null when no renderer makes that format.
     */
    public fun rendererFor(format: ResumeFileFormat): ResumeFileRenderer? =
        renderers.firstOrNull { it.format == format }

    override fun toString(): String = "ResumeFileRendering"
}
