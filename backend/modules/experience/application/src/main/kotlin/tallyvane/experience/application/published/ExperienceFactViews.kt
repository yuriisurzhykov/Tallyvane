package tallyvane.experience.application.published

import tallyvane.experience.application.model.ExperienceFactSnapshot
import tallyvane.experience.contract.model.ExperienceFactView
import kotlin.time.Instant
import kotlin.uuid.Uuid

/**
 * Shows a fact in the words of the contract.
 */
internal class ExperienceFactViews {
    fun of(said: ExperienceFactSnapshot, workplaceId: Uuid?, saidAt: Instant): ExperienceFactView = ExperienceFactView(
        said.id,
        workplaceId,
        said.category.name.lowercase(),
        said.text,
        said.quotes.map { it.fragment },
        said.technologies,
        said.figures,
        said.skills,
        saidAt,
    )

    override fun toString(): String = "ExperienceFactViews"
}
