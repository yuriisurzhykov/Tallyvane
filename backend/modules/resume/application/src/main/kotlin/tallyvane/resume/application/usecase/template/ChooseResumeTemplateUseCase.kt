package tallyvane.resume.application.usecase.template

import tallyvane.platform.kernel.TransactionRunner
import tallyvane.platform.kernel.UseCase
import tallyvane.platform.kernel.Verdict
import tallyvane.resume.application.port.storage.ResumeRepository
import tallyvane.resume.application.usecase.template.ChooseResumeTemplateOutcome.Chosen
import tallyvane.resume.application.usecase.template.ChooseResumeTemplateOutcome.Failed
import tallyvane.resume.domain.resume.ResumeTemplate

/**
 * Lets a person choose the template their resume for a vacancy is written in.
 */
public interface ChooseResumeTemplateUseCase : UseCase {
    /**
     * Saves the template the request names for the resume of the vacancy, or says why it was not saved.
     */
    public suspend fun choose(request: ChooseResumeTemplateRequest): ChooseResumeTemplateOutcome

    /**
     * Checks the spelling of the template without a transaction, then reads and saves the resume in one transaction.
     * A frozen resume keeps its template, and another account's resume is not found.
     */
    public class ChooseResumeTemplate(
        private val resumes: ResumeRepository,
        private val transactions: TransactionRunner,
    ) : ChooseResumeTemplateUseCase {
        override suspend fun choose(request: ChooseResumeTemplateRequest): ChooseResumeTemplateOutcome {
            val template = ResumeTemplate.keyed(request.template)
            return if (template == null) {
                Failed.UnknownTemplate()
            } else {
                transactions.inTransaction<ChooseResumeTemplateOutcome> {
                    val resume = resumes.find(request.account, request.vacancyId)
                    val changed = resume?.templateChosen(template)
                    when {
                        resume == null -> Verdict.Rollback(Failed.NotBuiltYet())
                        changed == null -> Verdict.Rollback(Failed.Frozen())
                        else -> {
                            resumes.save(changed)
                            Verdict.Commit(Chosen(template))
                        }
                    }
                }
            }
        }

        override fun toString(): String = "ChooseResumeTemplate"
    }
}
