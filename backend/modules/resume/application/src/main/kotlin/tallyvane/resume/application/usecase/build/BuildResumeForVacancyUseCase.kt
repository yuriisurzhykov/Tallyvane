package tallyvane.resume.application.usecase.build

import tallyvane.experience.contract.model.WorkExperienceView
import tallyvane.platform.kernel.TransactionRunner
import tallyvane.platform.kernel.UseCase
import tallyvane.platform.kernel.Verdict
import tallyvane.resume.application.flow.ResumeBuildBasis
import tallyvane.resume.application.flow.ResumeBuildFlow
import tallyvane.resume.application.flow.ResumeScreenFlow
import tallyvane.resume.application.flow.ResumeSources
import tallyvane.resume.application.flow.ResumeStateReader
import tallyvane.resume.application.flow.ResumeStorage
import tallyvane.resume.application.model.writing.ResumeWritingOutcome
import tallyvane.resume.application.model.writing.ResumeWritingRequest
import tallyvane.resume.application.port.model.ResumeLineWriter
import tallyvane.resume.domain.resume.Resume
import tallyvane.resume.domain.resume.ResumeContent

/**
 * Builds the resume of a vacancy from the facts of the person, and keeps it.
 */
public interface BuildResumeForVacancyUseCase : UseCase {
    /**
     * Builds the resume of the vacancy, or rebuilds it, and says how it went. The model is asked outside any
     * transaction; nothing is written unless the resume is kept with its application's history.
     */
    public suspend fun build(request: BuildResumeForVacancyRequest): BuildResumeForVacancyOutcome

    /**
     * Reads the vacancy, the comparison, the experience and the resume in a read-only transaction and selects the
     * facts. Then asks the model for lines outside any transaction. The lines the model wrote are kept only where their
     * facts hold them; the other facts get templated lines. The result is written in one transaction that reads the
     * vacancy, the resume and the experience again: a vacancy that is gone or a resume that became frozen refuses it, a
     * line whose facts are gone is dropped, and nothing is kept when no line is left.
     */
    public class BuildResumeForVacancy(
        private val sources: ResumeSources,
        private val writer: ResumeLineWriter,
        private val storage: ResumeStorage,
        private val transactions: TransactionRunner,
        private val flow: ResumeBuildFlow,
    ) : BuildResumeForVacancyUseCase {
        private val screen = ResumeScreenFlow()

        override suspend fun build(request: BuildResumeForVacancyRequest): BuildResumeForVacancyOutcome =
            when (val reading = transactions.inTransaction { Verdict.Rollback(readingOf(request)) }) {
                is Reading.Refused -> reading.failure
                is Reading.Ready -> writtenOf(request, reading.basis)
            }

        private fun readingOf(request: BuildResumeForVacancyRequest): Reading {
            val vacancy = sources.vacancies.vacancyOf(request.account, request.vacancyId)
            val frozen = storage.resumes.find(request.account, request.vacancyId)?.isFrozen() ?: false
            val comparison = sources.comparisons.comparisonOf(request.account, request.vacancyId)
            val experience = sources.experience.experienceOf(request.account)
            val selected = comparison?.let { flow.selectedOf(it, experience) }.orEmpty()
            val open = comparison?.openQuestions ?: 0
            return when {
                vacancy == null -> Reading.Refused(BuildResumeForVacancyOutcome.Failed.UnknownVacancy())
                frozen -> Reading.Refused(BuildResumeForVacancyOutcome.Failed.Frozen())
                comparison == null || comparison.outdated ->
                    Reading.Refused(BuildResumeForVacancyOutcome.Failed.NotCompared())

                open > 0 -> Reading.Refused(BuildResumeForVacancyOutcome.Failed.OpenQuestionsRemain(open))
                selected.isEmpty() -> Reading.Refused(BuildResumeForVacancyOutcome.Failed.NothingToShow())
                else -> Reading.Ready(ResumeBuildBasis(vacancy, experience, selected))
            }
        }

        private suspend fun writtenOf(
            request: BuildResumeForVacancyRequest,
            basis: ResumeBuildBasis,
        ): BuildResumeForVacancyOutcome =
            when (val answer = writer.writeLines(ResumeWritingRequest(request.account, basis.selected))) {
                is ResumeWritingOutcome.Written -> keptOf(request, flow.contentOf(basis, answer.lines))
                is ResumeWritingOutcome.Unavailable -> BuildResumeForVacancyOutcome.Failed.ModelUnavailable()
                is ResumeWritingOutcome.OverBudget -> BuildResumeForVacancyOutcome.Failed.BudgetSpent()
            }

        private suspend fun keptOf(
            request: BuildResumeForVacancyRequest,
            content: ResumeContent,
        ): BuildResumeForVacancyOutcome = transactions.inTransaction<BuildResumeForVacancyOutcome> {
            val outcome = savedOf(request, content)
            if (outcome is BuildResumeForVacancyOutcome.Built) Verdict.Commit(outcome) else Verdict.Rollback(outcome)
        }

        private fun savedOf(
            request: BuildResumeForVacancyRequest,
            content: ResumeContent,
        ): BuildResumeForVacancyOutcome {
            val vacancy = sources.vacancies.vacancyOf(request.account, request.vacancyId)
            val experience = sources.experience.experienceOf(request.account)
            val held = flow.stillHeldBy(content, experience)
            val existing = storage.resumes.find(request.account, request.vacancyId)
            val resume = if (vacancy == null) {
                null
            } else {
                flow.resumeOf(existing, flow.keyOf(request.account, request.vacancyId), held)
            }
            return when {
                vacancy == null -> BuildResumeForVacancyOutcome.Failed.UnknownVacancy()
                resume == null -> BuildResumeForVacancyOutcome.Failed.Frozen()
                held.sections.all { it.lines.isEmpty() } -> BuildResumeForVacancyOutcome.Failed.NothingToShow()
                else -> recordedOf(request, experience, resume)
            }
        }

        private fun recordedOf(
            request: BuildResumeForVacancyRequest,
            experience: WorkExperienceView,
            resume: Resume,
        ): BuildResumeForVacancyOutcome {
            storage.resumes.save(resume)
            val builtAt = ResumeStateReader().stateOf(resume).builtAt
            storage.builtHistory.recordResumeBuilt(request.account, request.vacancyId, builtAt)
            return BuildResumeForVacancyOutcome.Built(screen.assemble(resume, experience))
        }

        override fun toString(): String = "BuildResumeForVacancy"

        private sealed interface Reading {
            class Ready(val basis: ResumeBuildBasis) : Reading

            class Refused(val failure: BuildResumeForVacancyOutcome.Failed) : Reading
        }
    }
}
