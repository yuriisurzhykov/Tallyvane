package tallyvane.resume.application.flow

import tallyvane.catalog.contract.SkillCatalog
import tallyvane.experience.contract.model.WorkExperienceView
import tallyvane.resume.application.model.change.ResumeLineChangeCheck
import tallyvane.resume.domain.line.ResumeLine
import tallyvane.resume.domain.line.ResumeLineSupportingFactsPolicy
import tallyvane.resume.domain.line.UnconfirmedKnowledgeInResumeLinePolicy

/**
 * Checks a new text of a resume line before the line is kept. A number or a known name the text says and no fact of
 * the person gives is not kept: the person confirms it as new experience first. Otherwise the line keeps the facts it
 * had and gains the facts that back what the text says. The known names are the names of the skill catalog.
 */
public class ResumeLineChangeFlow(private val skills: SkillCatalog) {
    private val facts = ResumeFactReading()
    private val unconfirmed = UnconfirmedKnowledgeInResumeLinePolicy()

    /**
     * The check of [newText] for [line], against the facts of [experience].
     */
    public fun check(line: ResumeLine, newText: String, experience: WorkExperienceView): ResumeLineChangeCheck {
        val allFacts = facts.factsOf(experience)
        val names = skills.skills().map { it.name }
        val missing = unconfirmed.findUnconfirmed(newText, allFacts, names)
        return if (missing.isNotEmpty()) {
            ResumeLineChangeCheck.NeedsConfirmation(missing)
        } else {
            val cited = allFacts.filter { it.id in line.factIds }
            val supporting = ResumeLineSupportingFactsPolicy(names).supportingFactIds(newText, cited, allFacts)
            ResumeLineChangeCheck.Accepted((line.factIds + supporting).distinct())
        }
    }

    override fun toString(): String = "ResumeLineChangeFlow"
}
