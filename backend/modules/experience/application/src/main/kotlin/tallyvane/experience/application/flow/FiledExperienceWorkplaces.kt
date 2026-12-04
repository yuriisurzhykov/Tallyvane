package tallyvane.experience.application.flow

import tallyvane.experience.domain.fact.ProposedExperienceFact
import tallyvane.experience.domain.workplace.Workplace
import kotlin.uuid.Uuid

/**
 * Where the places of one recording ended up: each proposal with the workplace it belongs to, the workplaces the words
 * named, those spoken of at all, and whether an answer filled the workplace it was about.
 */
internal class FiledExperienceWorkplaces(
    val proposals: List<Pair<ProposedExperienceFact, Uuid?>>,
    val namedIds: List<Uuid>,
    val mentioned: List<Workplace>,
    val answerFilledOpenWorkplace: Boolean,
) {
    override fun toString(): String = "FiledExperienceWorkplaces(named=${namedIds.size}, proposals=${proposals.size})"
}
