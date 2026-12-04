package tallyvane.vacancymatching.application.usecase.compare

import tallyvane.experience.contract.model.WorkExperienceView
import tallyvane.platform.kernel.Clock
import tallyvane.platform.kernel.TransactionRunner
import tallyvane.platform.kernel.UseCase
import tallyvane.platform.kernel.Verdict
import tallyvane.vacancymatching.application.flow.ComparisonEvaluationFlow
import tallyvane.vacancymatching.application.flow.ComparisonScreenFlow
import tallyvane.vacancymatching.application.flow.ComparisonSources
import tallyvane.vacancymatching.application.model.evaluation.ComparisonDraft
import tallyvane.vacancymatching.application.model.evaluation.CoverageEvaluationOutcome
import tallyvane.vacancymatching.application.model.reading.ComparisonBasis
import tallyvane.vacancymatching.application.model.reading.VacancyExperienceComparisonReading
import tallyvane.vacancymatching.application.port.evaluation.RequirementCoverageEvaluator
import tallyvane.vacancymatching.domain.comparison.ComparisonKey
import tallyvane.vacancymatching.domain.comparison.ComparisonStamp
import tallyvane.vacancymatching.domain.comparison.VacancyExperienceComparison
import tallyvane.vacancymatching.domain.reevaluation.RequirementReevaluationSelection

/**
 * Compares a vacancy with the work experience of a person and stores the result.
 */
public interface CompareVacancyWithExperienceUseCase : UseCase {
    /**
     * Compares the vacancy with the experience, or returns the comparison already made when nothing has changed since.
     */
    public suspend fun compare(request: CompareVacancyWithExperienceRequest): CompareVacancyWithExperienceOutcome

    /**
     * Reads the vacancy, the experience and the stored comparison in one read-only transaction. When the stored
     * comparison is fresh it is returned as it is, with no model call and no write. Otherwise the model is asked only
     * about what changed, outside any transaction. The answer is written in one transaction that reads the vacancy, the
     * experience and the stored comparison again: a vacancy or experience that is gone by then refuses the write, and a
     * requirement the model was not asked about keeps the coverage it has at that moment, with its years counted again
     * by code. When the experience changed during the call, the saved comparison is marked outdated. A refused model
     * call writes nothing.
     */
    public class CompareVacancyWithExperience(
        private val sources: ComparisonSources,
        private val evaluator: RequirementCoverageEvaluator,
        private val transactions: TransactionRunner,
        private val clock: Clock,
    ) : CompareVacancyWithExperienceUseCase {
        private val plan = ComparisonEvaluationFlow(clock)
        private val screen = ComparisonScreenFlow()

        override suspend fun compare(
            request: CompareVacancyWithExperienceRequest,
        ): CompareVacancyWithExperienceOutcome {
            val key = ComparisonKey(request.account, request.vacancyId)
            val basis = transactions.inTransaction { Verdict.Rollback(basisOf(key)) }
                ?: return CompareVacancyWithExperienceOutcome.Failed.UnknownVacancy()
            return refusalOf(basis) ?: comparedWith(request, basis)
        }

        private fun basisOf(key: ComparisonKey): ComparisonBasis? =
            sources.vacancies.vacancyOf(key.account, key.vacancyId)?.let { vacancy ->
                ComparisonBasis(
                    vacancy,
                    sources.experience.experienceOf(key.account),
                    sources.comparisons.find(key.account, key.vacancyId),
                )
            }

        private fun refusalOf(basis: ComparisonBasis): CompareVacancyWithExperienceOutcome.Failed? = when {
            basis.vacancy.requirements.isEmpty() -> CompareVacancyWithExperienceOutcome.Failed.NoRequirements()
            basis.experience.facts.isEmpty() -> CompareVacancyWithExperienceOutcome.Failed.NoExperience()
            else -> null
        }

        private suspend fun comparedWith(
            request: CompareVacancyWithExperienceRequest,
            basis: ComparisonBasis,
        ): CompareVacancyWithExperienceOutcome {
            val previous = basis.previous
            return if (previous != null && isFresh(previous, basis.experience)) {
                countedBy(basis, previous)
            } else {
                evaluated(request, basis)
            }
        }

        // A stored comparison is fresh when nothing changed the experience since it was made.
        private fun isFresh(comparison: VacancyExperienceComparison, experience: WorkExperienceView): Boolean =
            !comparison.isOutdated() &&
                VacancyExperienceComparisonReading.of(comparison).stamp.experienceRevision == experience.revision

        private fun countedBy(
            basis: ComparisonBasis,
            comparison: VacancyExperienceComparison,
        ): CompareVacancyWithExperienceOutcome = CompareVacancyWithExperienceOutcome.Compared(
            screen.assemble(basis.vacancy, comparison, basis.experience).count,
        )

        private suspend fun evaluated(
            request: CompareVacancyWithExperienceRequest,
            basis: ComparisonBasis,
        ): CompareVacancyWithExperienceOutcome {
            val selection = plan.selectionOf(basis)
            return when (val outcome = answerOf(request, basis, selection)) {
                is CoverageEvaluationOutcome.Evaluated -> {
                    val seen = basis.experience.facts.map { it.id }.toSet()
                    val draft = ComparisonDraft(
                        ComparisonKey(request.account, request.vacancyId),
                        plan.askedCoveragesOf(basis, selection, outcome.proposed),
                        ComparisonStamp(basis.experience.revision, clock.now(), seen),
                    )
                    transactions.inTransaction {
                        when (val written = writtenOf(draft)) {
                            is CompareVacancyWithExperienceOutcome.Compared -> Verdict.Commit(written)
                            else -> Verdict.Rollback(written)
                        }
                    }
                }

                is CoverageEvaluationOutcome.Unavailable ->
                    CompareVacancyWithExperienceOutcome.Failed.ModelUnavailable()

                is CoverageEvaluationOutcome.OverBudget ->
                    CompareVacancyWithExperienceOutcome.Failed.BudgetSpent()
            }
        }

        // An empty selection is answered here without calling the model.
        private suspend fun answerOf(
            request: CompareVacancyWithExperienceRequest,
            basis: ComparisonBasis,
            selection: RequirementReevaluationSelection,
        ): CoverageEvaluationOutcome = if (selection.isEmpty()) {
            CoverageEvaluationOutcome.Evaluated(emptyList())
        } else {
            evaluator.evaluate(plan.requestOf(request.account, basis, selection))
        }

        // Everything is read again inside the write. A vacancy or an experience that is gone refuses it and nothing is
        // saved. The requirements the model was not asked about take their coverage from the comparison read now.
        private fun writtenOf(draft: ComparisonDraft): CompareVacancyWithExperienceOutcome {
            val missing = CompareVacancyWithExperienceOutcome.Failed.UnknownVacancy()
            val now = basisOf(draft.key) ?: return missing
            return refusalOf(now) ?: committed(draft, now)
        }

        // The model's answer is merged into the comparison read now; if the experience changed meanwhile, the result is
        // saved as outdated.
        private fun committed(draft: ComparisonDraft, now: ComparisonBasis): CompareVacancyWithExperienceOutcome {
            val coverages = draft.asked + plan.keptCoveragesOf(now, draft.asked)
            val merged = now.previous?.recomparedWith(coverages, draft.stamp)
                ?: VacancyExperienceComparison.compared(draft.key, coverages, draft.stamp)
            val revised = now.experience.revision == draft.stamp.experienceRevision
            val next = if (revised) merged else merged.markedOutdated()
            sources.comparisons.save(next)
            val count = screen.assemble(now.vacancy, next, now.experience).count
            return CompareVacancyWithExperienceOutcome.Compared(count)
        }

        override fun toString(): String = "CompareVacancyWithExperience"
    }
}
