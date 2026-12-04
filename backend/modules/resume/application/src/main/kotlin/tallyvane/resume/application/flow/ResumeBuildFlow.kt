package tallyvane.resume.application.flow

import tallyvane.experience.contract.model.WorkExperienceView
import tallyvane.platform.kernel.Clock
import tallyvane.platform.kernel.IdGenerator
import tallyvane.resume.application.model.writing.WrittenResumeLineView
import tallyvane.resume.domain.line.ResumeFactSelectionPolicy
import tallyvane.resume.domain.line.ResumeSourceFact
import tallyvane.resume.domain.resume.Resume
import tallyvane.resume.domain.resume.ResumeContent
import tallyvane.resume.domain.resume.ResumeKey
import tallyvane.resume.domain.resume.ResumeSection
import tallyvane.vacancymatching.contract.model.VacancyComparisonView
import kotlin.uuid.Uuid

/**
 * Plans a build of a resume: which facts the model may write from, and what the resume holds once the lines are known.
 * A rebuilt resume keeps the template and the lines the person edited; a frozen one is not rebuilt at all.
 */
public class ResumeBuildFlow(
    private val clock: Clock,
    private val ids: IdGenerator,
    private val linesPerWorkplace: Int,
) {
    private val facts = ResumeFactReading()
    private val selection = ResumeFactSelectionPolicy()
    private val lines = ResumeLineWritingFlow(ids)
    private val content = ResumeContentFlow(ids)

    /**
     * The facts of [experience] the resume may show for [comparison]: those that support a requirement first, at most
     * [linesPerWorkplace] for each workplace.
     */
    public fun selectedOf(comparison: VacancyComparisonView, experience: WorkExperienceView): List<ResumeSourceFact> =
        selection.select(facts.supportsOf(comparison), facts.factsOf(experience), linesPerWorkplace)

    /**
     * The content of the resume a build of [basis] gives, from the lines the model [written] and the templated lines
     * for the facts it did not cover.
     */
    public fun contentOf(basis: ResumeBuildBasis, written: List<WrittenResumeLineView>): ResumeContent {
        val placed = lines.placementsOf(basis.selected, facts.factsOf(basis.experience), written)
        return content.contentOf(basis.vacancy, basis.experience, placed)
    }

    /**
     * A new key for a resume of [account] built for [vacancyId].
     */
    public fun keyOf(account: Uuid, vacancyId: Uuid): ResumeKey = ResumeKey(ids.next(), account, vacancyId)

    /**
     * The part of [content] that [experience] still holds: a line that cites a fact no longer in the experience is
     * dropped. A section stays while it has a line or while its workplace still exists.
     */
    public fun stillHeldBy(content: ResumeContent, experience: WorkExperienceView): ResumeContent {
        val facts = experience.facts.map { it.id }.toSet()
        val workplaces: Set<Uuid?> = experience.workplaces.map { it.id }.toSet()
        val sections = content.sections.mapNotNull { section ->
            val lines = section.lines.filter { line -> line.factIds.all { it in facts } }
            val kept = lines.isNotEmpty() || section.workplaceId in workplaces
            if (kept) ResumeSection(section.id, section.workplaceId, section.heading, section.period, lines) else null
        }
        return ResumeContent(content.headline, content.skills, sections)
    }

    /**
     * The resume after a build with [content]: a new one with [key] when there is none yet, or [existing] rebuilt with
     * it. Null when [existing] is frozen.
     */
    public fun resumeOf(existing: Resume?, key: ResumeKey, content: ResumeContent): Resume? {
        val at = clock.now()
        return if (existing == null) Resume.built(key, content, at) else existing.rebuiltWith(content, at)
    }

    override fun toString(): String = "ResumeBuildFlow"
}
