package tallyvane.experience.application.usecase.showworkplaceentries

import tallyvane.experience.application.flow.ExperienceRepositories
import tallyvane.experience.application.model.ExperienceEntryInputChannelNames
import tallyvane.experience.application.model.ExperienceEntrySnapshot
import tallyvane.experience.application.model.ExperienceEntryTextView
import tallyvane.experience.application.model.ExperienceFactSnapshot
import tallyvane.platform.kernel.TransactionRunner
import tallyvane.platform.kernel.UseCase
import tallyvane.platform.kernel.Verdict
import kotlin.uuid.Uuid

/**
 * Shows a person their own words behind one workplace.
 */
public interface ShowWorkplaceExperienceEntriesUseCase : UseCase {
    /**
     * The entries the facts of the workplace quote, with the quoted places marked.
     */
    public suspend fun show(request: ShowWorkplaceExperienceEntriesRequest): ShowWorkplaceExperienceEntriesOutcome

    /**
     * Reads in one transaction: every quote of every live fact of the workplace is marked, and the entries come in
     * the order they were said.
     */
    public class ShowWorkplaceExperienceEntries(
        private val repositories: ExperienceRepositories,
        private val transactions: TransactionRunner,
    ) : ShowWorkplaceExperienceEntriesUseCase {
        private val channels = ExperienceEntryInputChannelNames()

        override suspend fun show(
            request: ShowWorkplaceExperienceEntriesRequest,
        ): ShowWorkplaceExperienceEntriesOutcome = transactions.inTransaction {
            val known = repositories.workplaces.find(request.workplaceId)?.isOf(request.account) == true
            Verdict.Rollback(
                if (known) {
                    ShowWorkplaceExperienceEntriesOutcome.Shown(entries(request.account, request.workplaceId))
                } else {
                    ShowWorkplaceExperienceEntriesOutcome.Failed.UnknownWorkplace()
                },
            )
        }

        private fun entries(account: Uuid, workplaceId: Uuid): List<ExperienceEntryTextView> {
            val quotes = repositories.facts.liveOfAccount(account)
                .map { ExperienceFactSnapshot.of(it) }
                .filter { it.workplaceId == workplaceId }
                .flatMap { it.quotes }
                .groupBy { it.entryId }
            return repositories.entries.findAll(quotes.keys.toList())
                .map { entry ->
                    val said = ExperienceEntrySnapshot.of(entry)
                    val highlights = quotes[entry.id()].orEmpty()
                        .map { it.position }
                        .distinct()
                        .sortedWith(compareBy({ it.start }, { it.end }))
                    ExperienceEntryTextView(
                        entry.id(),
                        said.saidAt,
                        channels.nameOf(said.channel),
                        said.words,
                        highlights,
                    )
                }
                .sortedWith(compareBy({ it.saidAt }, { it.id.toString() }))
        }

        override fun toString(): String = "ShowWorkplaceExperienceEntries"
    }
}
