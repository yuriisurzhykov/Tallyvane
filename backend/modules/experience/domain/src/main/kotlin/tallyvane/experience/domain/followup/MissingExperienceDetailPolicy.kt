package tallyvane.experience.domain.followup

import tallyvane.experience.domain.entry.TextFragmentPosition
import tallyvane.experience.domain.fact.ExperienceFact
import tallyvane.experience.domain.fact.ExperienceFactCategory
import tallyvane.experience.domain.workplace.WorkMonth
import tallyvane.experience.domain.workplace.Workplace
import kotlin.uuid.Uuid

/**
 * Chooses the one question to ask after a person has told something: the first detail still missing.
 */
public class MissingExperienceDetailPolicy {
    /**
     * The first detail that [added] and [workplace] lack and that is not among [asked]; null when nothing was
     * added or nothing is left to ask.
     */
    public fun firstMissing(
        added: List<ExperienceFact>,
        workplace: Workplace?,
        asked: Set<MissingExperienceDetailKind>,
    ): MissingExperienceDetailKind? = if (added.isEmpty()) {
        null
    } else {
        MissingExperienceDetailKind.entries.firstOrNull { it !in asked && isLacking(it, added, workplace) }
    }

    private fun isLacking(
        detail: MissingExperienceDetailKind,
        added: List<ExperienceFact>,
        workplace: Workplace?,
    ): Boolean {
        val told = Told()
        added.forEach { it.writeTo(told) }
        return when (detail) {
            MissingExperienceDetailKind.Company -> !hasCompany(workplace)
            MissingExperienceDetailKind.Period -> !hasStart(workplace)
            MissingExperienceDetailKind.PersonalContribution ->
                told.categories.all { it == ExperienceFactCategory.Workplace }

            MissingExperienceDetailKind.MeasurableOutcome ->
                told.figures.isEmpty() && ExperienceFactCategory.Result !in told.categories
        }
    }

    private fun hasCompany(workplace: Workplace?): Boolean {
        val companies = mutableListOf<String>()
        workplace?.writeTo { _, _, company, _, _ -> companies.addAll(listOfNotNull(company)) }
        return companies.any { it.isNotBlank() }
    }

    // A start known only by its year is not enough: the question asks for the month.
    private fun hasStart(workplace: Workplace?): Boolean {
        val starts = mutableListOf<WorkMonth>()
        workplace?.writeTo { _, _, _, _, period -> starts.addAll(listOfNotNull(period.startedMonth)) }
        return starts.any { it.month != null }
    }

    override fun toString(): String = "MissingExperienceDetailPolicy"

    private class Told : ExperienceFact.Record {
        val categories = mutableListOf<ExperienceFactCategory>()
        val figures = mutableListOf<Double>()

        override fun fact(
            id: Uuid,
            account: Uuid,
            workplaceId: Uuid?,
            category: ExperienceFactCategory,
            text: String,
            figures: List<Double>,
            technologies: List<String>,
            skills: List<String>,
            replacedBy: Uuid?,
        ) {
            categories.add(category)
            this.figures.addAll(figures)
        }

        override fun quote(entryId: Uuid, fragment: String, position: TextFragmentPosition): Unit = Unit

        override fun toString(): String = "Told(${categories.size})"
    }
}
