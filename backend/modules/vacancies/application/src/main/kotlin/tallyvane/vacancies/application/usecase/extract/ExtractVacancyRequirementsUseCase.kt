package tallyvane.vacancies.application.usecase.extract

import tallyvane.catalog.contract.SkillCatalog
import tallyvane.platform.events.EventPublisher
import tallyvane.platform.kernel.Clock
import tallyvane.platform.kernel.IdGenerator
import tallyvane.platform.kernel.TransactionRunner
import tallyvane.platform.kernel.UntrustedText
import tallyvane.platform.kernel.UseCase
import tallyvane.platform.kernel.Verdict
import tallyvane.vacancies.application.model.VacancyExtractionOutcome
import tallyvane.vacancies.application.model.VacancyWithRequirementsView
import tallyvane.vacancies.application.port.model.VacancyRequirementExtractor
import tallyvane.vacancies.application.port.storage.VacancyRepository
import tallyvane.vacancies.contract.event.VacancyRequirementsExtractedEvent
import tallyvane.vacancies.contract.model.VacancyEmployerView
import tallyvane.vacancies.domain.requirement.RequirementContext
import tallyvane.vacancies.domain.requirement.RequirementQuoteVerificationPolicy
import kotlin.time.Instant

/**
 * Reads the employer and the requirements of a saved vacancy, once.
 */
public interface ExtractVacancyRequirementsUseCase : UseCase {
    /**
     * Returns the vacancy with its requirements, reading them from the model first when none were read yet.
     */
    public suspend fun extract(request: ExtractVacancyRequirementsRequest): ExtractVacancyRequirementsOutcome

    /**
     * Reads the vacancy and, when it has no requirements yet, asks the model outside any transaction. What the model
     * proposes is checked against the text, and only the checked requirements are kept, in the same commit as the
     * announcement that they were read. A vacancy that already has requirements is answered without the model.
     */
    @Suppress("LongParameterList") // The use case needs each of these collaborators, and none can be grouped.
    public class ExtractVacancyRequirements(
        private val vacancies: VacancyRepository,
        private val extractor: VacancyRequirementExtractor,
        private val catalog: SkillCatalog,
        private val transactions: TransactionRunner,
        private val ids: IdGenerator,
        private val clock: Clock,
        private val events: EventPublisher,
    ) : ExtractVacancyRequirementsUseCase {
        private val policy = RequirementQuoteVerificationPolicy()

        override suspend fun extract(request: ExtractVacancyRequirementsRequest): ExtractVacancyRequirementsOutcome {
            val kept = transactions.inTransaction {
                Verdict.Rollback(vacancies.find(request.vacancyId)?.takeIf { it.isOf(request.account) })
            }
            return when {
                kept == null -> ExtractVacancyRequirementsOutcome.Failed.UnknownVacancy()
                kept.hasRequirements() ->
                    ExtractVacancyRequirementsOutcome.Extracted(VacancyWithRequirementsView.of(kept))
                else -> readRequirements(request, VacancyWithRequirementsView.of(kept))
            }
        }

        private suspend fun readRequirements(
            request: ExtractVacancyRequirementsRequest,
            view: VacancyWithRequirementsView,
        ): ExtractVacancyRequirementsOutcome {
            val text = checkNotNull(UntrustedText.of(view.text)) {
                "A kept vacancy text is always one the person could send"
            }
            return when (val extraction = extractor.extract(text, request.account)) {
                is VacancyExtractionOutcome.Unavailable -> ExtractVacancyRequirementsOutcome.Failed.ModelUnavailable()
                is VacancyExtractionOutcome.OverBudget -> ExtractVacancyRequirementsOutcome.Failed.BudgetSpent()
                is VacancyExtractionOutcome.Extracted -> keep(request, view.text, extraction)
            }
        }

        private suspend fun keep(
            request: ExtractVacancyRequirementsRequest,
            text: String,
            extraction: VacancyExtractionOutcome.Extracted,
        ): ExtractVacancyRequirementsOutcome {
            val knownSkills = catalog.skills().map { it.slug }.toSet()
            val accepted = policy.accept(text, extraction.requirements, RequirementContext(knownSkills, ids))
            if (accepted.isEmpty()) return ExtractVacancyRequirementsOutcome.Failed.NoRequirementsFound()
            return transactions.inTransaction<ExtractVacancyRequirementsOutcome> {
                val stored = vacancies.find(request.vacancyId)?.takeIf { it.isOf(request.account) }
                when {
                    stored == null -> Verdict.Rollback(ExtractVacancyRequirementsOutcome.Failed.UnknownVacancy())
                    stored.hasRequirements() -> Verdict.Rollback(
                        ExtractVacancyRequirementsOutcome.Extracted(VacancyWithRequirementsView.of(stored)),
                    )
                    else -> {
                        val updated = stored.withRequirements(extraction.employer, accepted)
                        vacancies.save(updated)
                        events.publish(announcement(request, extraction, clock.now()))
                        Verdict.Commit(
                            ExtractVacancyRequirementsOutcome.Extracted(VacancyWithRequirementsView.of(updated)),
                        )
                    }
                }
            }
        }

        private fun announcement(
            request: ExtractVacancyRequirementsRequest,
            extraction: VacancyExtractionOutcome.Extracted,
            now: Instant,
        ): VacancyRequirementsExtractedEvent = VacancyRequirementsExtractedEvent(
            vacancyId = request.vacancyId,
            account = request.account,
            employer = VacancyEmployerView(extraction.employer.company, extraction.employer.position),
            occurredAt = now,
        )

        override fun toString(): String = "ExtractVacancyRequirements"
    }
}
