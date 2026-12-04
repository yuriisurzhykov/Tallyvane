package tallyvane.experience.application.model

import tallyvane.experience.domain.followup.MissingExperienceDetailKind

/**
 * The names the missing details go by outside this module.
 */
internal class MissingExperienceDetailKindNames {
    fun nameOf(detail: MissingExperienceDetailKind): String = when (detail) {
        MissingExperienceDetailKind.Company -> "company"
        MissingExperienceDetailKind.Period -> "period"
        MissingExperienceDetailKind.PersonalContribution -> "personal_contribution"
        MissingExperienceDetailKind.MeasurableOutcome -> "measurable_outcome"
    }

    fun detailNamed(name: String): MissingExperienceDetailKind? =
        MissingExperienceDetailKind.entries.firstOrNull { nameOf(it) == name }

    override fun toString(): String = "MissingExperienceDetailKindNames"
}
