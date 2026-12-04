package tallyvane.resume.application.flow

import tallyvane.experience.contract.model.ExperienceFactView
import tallyvane.experience.contract.model.WorkExperienceView
import tallyvane.resume.application.model.screen.ResumeLineSourceView
import tallyvane.resume.application.model.screen.ResumeLineView
import tallyvane.resume.application.model.screen.ResumeScreenView
import tallyvane.resume.application.model.screen.ResumeSectionView
import tallyvane.resume.application.model.screen.ResumeTemplateChoiceView
import tallyvane.resume.domain.line.ResumeLine
import tallyvane.resume.domain.resume.Resume
import tallyvane.resume.domain.resume.ResumeTemplate
import kotlin.uuid.Uuid

/**
 * Builds the resume screen a person sees: the headline, the skills, the sections with their lines and where each line
 * comes from, the templates to choose from, and whether the resume is frozen. A source shows the first quote of a cited
 * fact and the moment it was said; a fact with no quote shows nothing.
 */
public class ResumeScreenFlow {
    /**
     * The screen of [resume] as it stands, with the sources of its lines read from [experience].
     */
    public fun assemble(resume: Resume, experience: WorkExperienceView): ResumeScreenView {
        val state = ResumeStateReader().stateOf(resume)
        val facts = experience.facts.associateBy { it.id }
        return ResumeScreenView(
            state.headline,
            state.skills,
            state.sections.map { section ->
                ResumeSectionView(section.id, section.heading, section.period, section.lines.map { lineOf(it, facts) })
            },
            templatesOf(state.template),
            resume.isFrozen(),
        )
    }

    /**
     * The line [line] as the screen shows it, with its sources read from [experience].
     */
    public fun lineViewOf(line: ResumeLine, experience: WorkExperienceView): ResumeLineView =
        lineOf(line, experience.facts.associateBy { it.id })

    private fun lineOf(line: ResumeLine, facts: Map<Uuid, ExperienceFactView>): ResumeLineView =
        ResumeLineView(line.id, line.text, line.style.key, sourcesOf(line, facts))

    private fun sourcesOf(line: ResumeLine, facts: Map<Uuid, ExperienceFactView>): List<ResumeLineSourceView> =
        line.factIds.mapNotNull { facts[it] }.mapNotNull { fact ->
            fact.quotes.firstOrNull()?.let { ResumeLineSourceView(it, fact.saidAt) }
        }

    private fun templatesOf(chosen: ResumeTemplate): List<ResumeTemplateChoiceView> = ResumeTemplate.entries.map {
        ResumeTemplateChoiceView(it.key, it.suitsApplicantTrackingSystems, it == chosen)
    }

    override fun toString(): String = "ResumeScreenFlow"
}
