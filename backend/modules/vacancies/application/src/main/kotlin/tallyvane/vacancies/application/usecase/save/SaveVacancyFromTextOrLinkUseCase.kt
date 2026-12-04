package tallyvane.vacancies.application.usecase.save

import tallyvane.platform.events.EventPublisher
import tallyvane.platform.kernel.Clock
import tallyvane.platform.kernel.IdGenerator
import tallyvane.platform.kernel.TransactionRunner
import tallyvane.platform.kernel.UntrustedText
import tallyvane.platform.kernel.UseCase
import tallyvane.platform.kernel.Verdict
import tallyvane.vacancies.application.model.VacancyPageOutcome
import tallyvane.vacancies.application.port.page.VacancyPageFetcher
import tallyvane.vacancies.application.port.storage.VacancyRepository
import tallyvane.vacancies.contract.event.VacancySavedEvent
import tallyvane.vacancies.domain.vacancy.Vacancy
import tallyvane.vacancies.domain.vacancy.VacancyTextFingerprint
import kotlin.uuid.Uuid

/**
 * Keeps a vacancy a person pasted, or the vacancy on the page a person linked to.
 */
public interface SaveVacancyFromTextOrLinkUseCase : UseCase {
    /**
     * Saves the vacancy, or answers that the same text is already saved, or refuses it with its reason.
     */
    public suspend fun save(request: SaveVacancyFromTextOrLinkRequest): SaveVacancyFromTextOrLinkOutcome

    /**
     * Reads a link before any transaction, because a page takes seconds, and only then opens one transaction. A text
     * that is already kept for the account is answered without writing; a new one is kept and announced in the same
     * commit.
     */
    @Suppress("LongParameterList") // The use case needs each of these collaborators, and none can be grouped.
    public class SaveVacancyFromTextOrLink(
        private val vacancies: VacancyRepository,
        private val pages: VacancyPageFetcher,
        private val transactions: TransactionRunner,
        private val ids: IdGenerator,
        private val clock: Clock,
        private val events: EventPublisher,
    ) : SaveVacancyFromTextOrLinkUseCase {
        override suspend fun save(request: SaveVacancyFromTextOrLinkRequest): SaveVacancyFromTextOrLinkOutcome {
            val typed = request.textOrLink.trim()
            val link = typed.takeIf { isLink(it) }
            val raw: String? = if (link == null) typed else readPage(link)
            return when {
                raw == null -> SaveVacancyFromTextOrLinkOutcome.Failed.PageUnreadable()
                raw.length > UntrustedText.LIMIT -> SaveVacancyFromTextOrLinkOutcome.Failed.TooLong()
                else -> keepText(request.account, raw, link)
            }
        }

        private suspend fun keepText(account: Uuid, raw: String, link: String?): SaveVacancyFromTextOrLinkOutcome {
            val text = UntrustedText.of(raw) ?: return SaveVacancyFromTextOrLinkOutcome.Failed.Empty()
            return keep(account, text.cleaned(), link)
        }

        /**
         * Whether [typed] is one web address and nothing else, so a sentence that merely mentions a link stays text.
         * Whether the address is one the platform reads is decided by the page fetcher, not here.
         */
        private fun isLink(typed: String): Boolean = typed.none { it.isWhitespace() } &&
            (typed.startsWith("http://", ignoreCase = true) || typed.startsWith("https://", ignoreCase = true))

        private suspend fun readPage(link: String): String? = when (val page = pages.fetchText(link)) {
            is VacancyPageOutcome.Read -> page.text
            is VacancyPageOutcome.Unreadable -> null
        }

        private suspend fun keep(account: Uuid, text: String, link: String?): SaveVacancyFromTextOrLinkOutcome =
            transactions.inTransaction<SaveVacancyFromTextOrLinkOutcome> {
                val kept = vacancies.findByFingerprint(account, VacancyTextFingerprint.of(text))
                if (kept != null) {
                    Verdict.Rollback(SaveVacancyFromTextOrLinkOutcome.AlreadySaved(kept.id()))
                } else {
                    val id = ids.next()
                    val now = clock.now()
                    vacancies.save(Vacancy.saved(id, account, text, link, now))
                    events.publish(VacancySavedEvent(account, id, now))
                    Verdict.Commit(SaveVacancyFromTextOrLinkOutcome.Saved(id))
                }
            }

        override fun toString(): String = "SaveVacancyFromTextOrLink"
    }
}
