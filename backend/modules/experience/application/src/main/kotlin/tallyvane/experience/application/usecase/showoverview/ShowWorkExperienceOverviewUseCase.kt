package tallyvane.experience.application.usecase.showoverview

import tallyvane.experience.application.flow.ExperienceRepositories
import tallyvane.experience.application.model.ExperienceFactSnapshot
import tallyvane.experience.application.model.FactOverviewView
import tallyvane.experience.application.model.WorkExperienceOverviewView
import tallyvane.experience.application.model.WorkplaceOverviewView
import tallyvane.experience.application.model.WorkplaceSnapshot
import tallyvane.experience.domain.workplace.WorkMonthText
import tallyvane.platform.kernel.TransactionRunner
import tallyvane.platform.kernel.UseCase
import tallyvane.platform.kernel.Verdict
import java.time.YearMonth
import kotlin.uuid.Uuid

/**
 * Shows a person everything they have told about their work.
 */
public interface ShowWorkExperienceOverviewUseCase : UseCase {
    /**
     * The workplaces with their facts, and the facts that have no workplace.
     */
    public suspend fun show(request: ShowWorkExperienceOverviewRequest): ShowWorkExperienceOverviewOutcome

    /**
     * Reads everything in one transaction. Workplaces come latest start first, those with no known start last; facts
     * come in the order they were said.
     */
    public class ShowWorkExperienceOverview(
        private val repositories: ExperienceRepositories,
        private val transactions: TransactionRunner,
    ) : ShowWorkExperienceOverviewUseCase {
        private val months = WorkMonthText()

        override suspend fun show(request: ShowWorkExperienceOverviewRequest): ShowWorkExperienceOverviewOutcome =
            transactions.inTransaction {
                Verdict.Rollback(ShowWorkExperienceOverviewOutcome.Shown(overview(request.account)))
            }

        private fun overview(account: Uuid): WorkExperienceOverviewView {
            val facts = facts(account)
            val workplaces = repositories.workplaces.ofAccount(account)
                .map { WorkplaceSnapshot.of(it) }
                .sortedWith(
                    compareByDescending<WorkplaceSnapshot, YearMonth?>(nullsFirst()) { it.period.startSortKey() }
                        .thenBy { it.id.toString() },
                )
                .map { workplace(it, facts[it.id].orEmpty()) }
            return WorkExperienceOverviewView(workplaces, facts[null].orEmpty())
        }

        private fun facts(account: Uuid): Map<Uuid?, List<FactOverviewView>> {
            val entries = repositories.entries.ofAccount(account).associateBy { it.id() }
            return repositories.facts.liveOfAccount(account)
                .map { fact ->
                    val said = ExperienceFactSnapshot.of(fact)
                    val entry = checkNotNull(entries[said.quotes.first().entryId]) { "A fact quotes a kept entry." }
                    said.workplaceId to FactOverviewView.of(fact, entry)
                }
                .sortedWith(compareBy({ it.second.saidAt }, { it.second.id.toString() }))
                .groupBy({ it.first }, { it.second })
        }

        private fun workplace(workplace: WorkplaceSnapshot, facts: List<FactOverviewView>): WorkplaceOverviewView =
            WorkplaceOverviewView(
                workplace.id,
                workplace.company,
                workplace.position,
                workplace.period.startedMonth?.let(months::write),
                workplace.period.endedMonth?.let(months::write),
                facts,
            )

        override fun toString(): String = "ShowWorkExperienceOverview"
    }
}
