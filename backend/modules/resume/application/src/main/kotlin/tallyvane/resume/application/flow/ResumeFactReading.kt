package tallyvane.resume.application.flow

import tallyvane.experience.contract.model.WorkExperienceView
import tallyvane.resume.domain.line.ResumeRequirementImportance
import tallyvane.resume.domain.line.ResumeRequirementSupport
import tallyvane.resume.domain.line.ResumeSourceFact
import tallyvane.vacancymatching.contract.model.VacancyComparisonView

/**
 * Reads the experience and the comparison of a person into the copies the resume keeps: its own facts, and the
 * requirements the person meets. The resume never reads another module's types past this point.
 */
public class ResumeFactReading {
    /**
     * The facts of [experience] a resume may cite. A fact whose text is blank says nothing and is left out.
     */
    public fun factsOf(experience: WorkExperienceView): List<ResumeSourceFact> =
        experience.facts.filter { it.text.isNotBlank() }.map { fact ->
            ResumeSourceFact(
                fact.id,
                fact.workplaceId,
                fact.category,
                fact.text.trim(),
                fact.quotes.firstOrNull().orEmpty(),
                fact.technologies,
                fact.figures,
                fact.saidAt,
            )
        }

    /**
     * The requirements of [comparison] that the person meets in full or in part, with the facts that show it.
     */
    public fun supportsOf(comparison: VacancyComparisonView): List<ResumeRequirementSupport> =
        comparison.coverages.filter { it.level in SUPPORTING_LEVELS }.map { coverage ->
            ResumeRequirementSupport(importanceOf(coverage.priority), coverage.factIds)
        }

    private fun importanceOf(priority: String): ResumeRequirementImportance =
        if (priority == REQUIRED) ResumeRequirementImportance.Required else ResumeRequirementImportance.NiceToHave

    override fun toString(): String = "ResumeFactReading"

    private companion object {
        const val REQUIRED = "required"
        val SUPPORTING_LEVELS = setOf("present", "partial")
    }
}
