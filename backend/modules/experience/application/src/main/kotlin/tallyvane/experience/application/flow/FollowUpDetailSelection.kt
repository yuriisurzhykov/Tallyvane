package tallyvane.experience.application.flow

import tallyvane.experience.application.model.ExperienceFactSnapshot
import tallyvane.experience.application.model.KeptExperienceRecording
import tallyvane.experience.domain.followup.MissingExperienceDetailKind
import tallyvane.experience.domain.followup.MissingExperienceDetailPolicy
import kotlin.uuid.Uuid

/**
 * Chooses the one detail to ask about after a recording, and the workplace it is about. Questions only go forward:
 * the answered detail and all before it count as asked.
 */
internal class FollowUpDetailSelection {
    private val policy = MissingExperienceDetailPolicy()

    /**
     * The first missing detail with its workplace: new facts with no workplace are looked at first, then each
     * workplace in the order it was mentioned. Null when nothing is left to ask.
     */
    fun first(
        kept: KeptExperienceRecording,
        answered: MissingExperienceDetailKind?,
    ): Pair<MissingExperienceDetailKind, Uuid?>? {
        val asked = MissingExperienceDetailKind.entries.filter { answered != null && it <= answered }.toSet()
        val unplaced = kept.addedFacts.filter { ExperienceFactSnapshot.of(it).workplaceId == null }
        // There is no period to ask about where there is no workplace.
        val ofUnplaced = policy.firstMissing(unplaced, null, asked + MissingExperienceDetailKind.Period)
        val told = kept.addedFacts + kept.movedFacts
        return ofUnplaced?.let { it to null } ?: kept.workplaces.firstNotNullOfOrNull { workplace ->
            val there = told.filter { ExperienceFactSnapshot.of(it).workplaceId == workplace.id() }
            policy.firstMissing(there, workplace, asked)?.let { it to workplace.id() }
        }
    }

    override fun toString(): String = "FollowUpDetailSelection"
}
