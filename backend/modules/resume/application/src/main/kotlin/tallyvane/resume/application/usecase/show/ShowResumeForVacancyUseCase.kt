package tallyvane.resume.application.usecase.show

import tallyvane.platform.kernel.TransactionRunner
import tallyvane.platform.kernel.UseCase
import tallyvane.platform.kernel.Verdict
import tallyvane.resume.application.flow.ResumeScreenFlow
import tallyvane.resume.application.flow.ResumeSources
import tallyvane.resume.application.port.storage.ResumeRepository

/**
 * Shows a person the resume of a vacancy.
 */
public interface ShowResumeForVacancyUseCase : UseCase {
    /**
     * The resume of the vacancy as it stands, or the reason there is none. Nothing is written and no model is asked.
     */
    public suspend fun show(request: ShowResumeForVacancyRequest): ShowResumeForVacancyOutcome

    /**
     * Reads the resume and the experience in one read-only transaction and assembles the screen from them. A resume of
     * another account is unknown.
     */
    public class ShowResumeForVacancy(
        private val sources: ResumeSources,
        private val resumes: ResumeRepository,
        private val transactions: TransactionRunner,
    ) : ShowResumeForVacancyUseCase {
        private val screen = ResumeScreenFlow()

        override suspend fun show(request: ShowResumeForVacancyRequest): ShowResumeForVacancyOutcome =
            transactions.inTransaction { Verdict.Rollback(outcomeOf(request)) }

        private fun outcomeOf(request: ShowResumeForVacancyRequest): ShowResumeForVacancyOutcome {
            val resume = resumes.find(request.account, request.vacancyId)
            return if (resume == null) {
                ShowResumeForVacancyOutcome.Failed.NotBuiltYet()
            } else {
                ShowResumeForVacancyOutcome.Shown(
                    screen.assemble(resume, sources.experience.experienceOf(request.account)),
                )
            }
        }

        override fun toString(): String = "ShowResumeForVacancy"
    }
}
