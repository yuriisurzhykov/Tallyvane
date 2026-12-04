package tallyvane.experience.application.flow

import tallyvane.experience.domain.fact.ProposedExperienceFact
import tallyvane.experience.domain.workplace.Workplace
import kotlin.uuid.Uuid

/**
 * Where the places of one recording ended up: each proposal with the workplace it belongs to, the workplaces the words
 * named, those spoken of at all, and whether any workplace was created or filled.
 */
internal class FiledExperienceWorkplaces(
    val proposals: List<Pair<ProposedExperienceFact, Uuid?>>,
    val namedIds: List<Uuid>,
    val mentioned: List<Workplace>,
    val changedWorkplaces: Boolean,
) {
    override fun toString(): String = "FiledExperienceWorkplaces(named=${namedIds.size}, proposals=${proposals.size})"
}
