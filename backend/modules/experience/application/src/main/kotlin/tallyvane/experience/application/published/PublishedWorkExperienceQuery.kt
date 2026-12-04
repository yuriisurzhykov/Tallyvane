package tallyvane.experience.application.published

import tallyvane.experience.application.flow.ExperienceRepositories
import tallyvane.experience.application.model.ExperienceEntrySnapshot
import tallyvane.experience.application.model.ExperienceFactSnapshot
import tallyvane.experience.application.model.WorkplaceSnapshot
import tallyvane.experience.application.port.storage.DeclaredMissingExperienceRepository
import tallyvane.experience.contract.model.ExperienceFactView
import tallyvane.experience.contract.model.WorkExperienceView
import tallyvane.experience.contract.model.WorkplaceView
import tallyvane.experience.contract.query.WorkExperienceQuery
import tallyvane.experience.domain.workplace.WorkMonthText
import java.time.YearMonth
import kotlin.uuid.Uuid

/**
 * The experience of an account, for the modules that match vacancies, write résumés or prepare for interviews. It
 * reads inside the caller's transaction and opens none of its own.
 *
 * Workplaces come latest start first, those with no known start last. Only facts that nothing has replaced are given;
 * they and the missing topics come in the order they were said.
 */
public class PublishedWorkExperienceQuery(
    private val repositories: ExperienceRepositories,
    private val declarations: DeclaredMissingExperienceRepository,
) : WorkExperienceQuery {
    private val views = ExperienceFactViews()
    private val months = WorkMonthText()

    override fun experienceOf(account: Uuid): WorkExperienceView = WorkExperienceView(
        workplacesOf(account),
        factsOf(account),
        declarations.ofAccount(account).sortedWith(compareBy({ it.declaredAt }, { it.topic })).map { it.topic },
        revisionOf(account),
    )

    override fun revisionOf(account: Uuid): Long = repositories.facts.revisionOf(account)

    private fun workplacesOf(account: Uuid): List<WorkplaceView> = repositories.workplaces.ofAccount(account)
        .map { WorkplaceSnapshot.of(it) }
        .sortedWith(
            compareByDescending<WorkplaceSnapshot, YearMonth?>(nullsFirst()) { it.period.startSortKey() }
                .thenBy { it.id.toString() },
        )
        .map {
            val started = it.period.startedMonth?.let(months::write)
            WorkplaceView(it.id, it.company, it.position, started, it.period.endedMonth?.let(months::write))
        }

    // A fact was said when the entry of its first quote was.
    private fun factsOf(account: Uuid): List<ExperienceFactView> {
        val entries = repositories.entries.ofAccount(account).associateBy { it.id() }
        return repositories.facts.liveOfAccount(account)
            .map { fact ->
                val said = ExperienceFactSnapshot.of(fact)
                val entry = checkNotNull(entries[said.quotes.first().entryId]) { "A fact quotes a kept entry." }
                views.of(said, said.workplaceId, ExperienceEntrySnapshot.of(entry).saidAt)
            }
            .sortedWith(compareBy({ it.saidAt }, { it.id.toString() }))
    }

    override fun toString(): String = "PublishedWorkExperienceQuery"
}
