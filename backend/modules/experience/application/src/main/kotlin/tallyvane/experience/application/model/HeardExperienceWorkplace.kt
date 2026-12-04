package tallyvane.experience.application.model

import tallyvane.experience.domain.fact.ProposedExperienceFact
import tallyvane.experience.domain.workplace.WorkPeriod

/**
 * One place the model heard in the words, as far as the words name it, and the facts it heard about it. A place with
 * neither company nor position is not named: it may carry only dates.
 */
public class HeardExperienceWorkplace(
    public val company: String?,
    public val position: String?,
    public val period: WorkPeriod,
    public val facts: List<ProposedExperienceFact>,
) {
    override fun equals(other: Any?): Boolean = other is HeardExperienceWorkplace &&
        other.company == company &&
        other.position == position &&
        other.period == period &&
        other.facts == facts

    override fun hashCode(): Int = listOf(company, position, period, facts).hashCode()

    override fun toString(): String = "HeardExperienceWorkplace(facts=${facts.size})"
}
