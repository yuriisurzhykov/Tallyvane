package tallyvane.resume.application.flow

import tallyvane.experience.contract.model.WorkExperienceView
import tallyvane.experience.contract.model.WorkplaceView
import tallyvane.platform.kernel.IdGenerator
import tallyvane.resume.domain.line.ResumeLine
import tallyvane.resume.domain.resume.ResumeContent
import tallyvane.resume.domain.resume.ResumeSection
import tallyvane.vacancies.contract.model.VacancyView
import java.time.YearMonth
import kotlin.uuid.Uuid

/**
 * Arranges the lines of a build into the content of a resume: the headline, the skills the vacancy asks for first, and
 * a section per workplace from the newest to the oldest. Facts with no workplace go to the last section, `Other`.
 */
public class ResumeContentFlow(private val ids: IdGenerator) {
    private val periods = ResumePeriodText()

    /**
     * The content of the resume for [vacancy] from the person's [experience], with the [placed] lines under their
     * workplaces.
     */
    public fun contentOf(
        vacancy: VacancyView,
        experience: WorkExperienceView,
        placed: List<Pair<Uuid?, ResumeLine>>,
    ): ResumeContent {
        val ordered = experience.workplaces.sortedWith(newestFirst())
        return ResumeContent(headlineOf(ordered), skillsOf(vacancy, experience), sectionsOf(ordered, placed))
    }

    private fun newestFirst(): Comparator<WorkplaceView> = Comparator { first, second ->
        compareNewestFirst(periods.startOf(first.startedMonth), periods.startOf(second.startedMonth))
    }

    private fun compareNewestFirst(first: YearMonth?, second: YearMonth?): Int = when {
        first == null -> if (second == null) 0 else 1
        second == null -> -1
        else -> second.compareTo(first)
    }

    private fun headlineOf(ordered: List<WorkplaceView>): String =
        ordered.firstNotNullOfOrNull { textOrNull(it.position) } ?: ""

    private fun skillsOf(vacancy: VacancyView, experience: WorkExperienceView): List<String> {
        val wanted = vacancy.requirements.flatMap { it.skills }.map { it.lowercase() }.toSet()
        val known = experience.facts.flatMap { it.skills }.mapNotNull { textOrNull(it) }.distinctBy { it.lowercase() }
        return (known.filter { it.lowercase() in wanted } + known.filter { it.lowercase() !in wanted })
            .take(SKILL_LIMIT)
    }

    private fun sectionsOf(ordered: List<WorkplaceView>, placed: List<Pair<Uuid?, ResumeLine>>): List<ResumeSection> {
        val known = ordered.map { it.id }.toSet()
        val workplaceSections = ordered.map { place ->
            workplaceSectionOf(place, placed.filter { it.first == place.id }.map { it.second })
        }
        val unplaced = placed.filter { (workplace, _) -> workplace == null || workplace !in known }.map { it.second }
        return workplaceSections + listOfNotNull(otherSectionOf(unplaced))
    }

    // A workplace is always a section, even with no lines: a job with no facts still shows its heading and period.
    private fun workplaceSectionOf(place: WorkplaceView, lines: List<ResumeLine>): ResumeSection =
        ResumeSection(ids.next(), place.id, headingOf(place), periods.of(place.startedMonth, place.endedMonth), lines)

    private fun otherSectionOf(lines: List<ResumeLine>): ResumeSection? =
        if (lines.isEmpty()) null else ResumeSection(ids.next(), null, OTHER_HEADING, "", lines)

    private fun headingOf(place: WorkplaceView): String =
        listOfNotNull(textOrNull(place.position), textOrNull(place.company)).joinToString(", ")

    private fun textOrNull(text: String?): String? = text?.trim()?.takeIf { it.isNotEmpty() }

    override fun toString(): String = "ResumeContentFlow"

    private companion object {
        const val SKILL_LIMIT = 15
        const val OTHER_HEADING = "Other"
    }
}
