package tallyvane.resume.application.usecase.edit

import tallyvane.catalog.contract.SkillCatalog
import tallyvane.experience.contract.query.WorkExperienceQuery
import tallyvane.platform.kernel.TransactionRunner
import tallyvane.platform.kernel.UntrustedText
import tallyvane.platform.kernel.UseCase
import tallyvane.platform.kernel.Verdict
import tallyvane.resume.application.flow.ResumeLineChangeFlow
import tallyvane.resume.application.flow.ResumeScreenFlow
import tallyvane.resume.application.flow.ResumeTextLimits
import tallyvane.resume.application.model.change.ResumeLineChangeCheck
import tallyvane.resume.application.port.storage.ResumeRepository
import tallyvane.resume.application.usecase.edit.EditResumeLineTextOutcome.Failed
import tallyvane.resume.application.usecase.edit.EditResumeLineTextOutcome.NeedsConfirmation
import tallyvane.resume.application.usecase.edit.EditResumeLineTextOutcome.Saved
import tallyvane.resume.domain.line.ResumeLine
import tallyvane.resume.domain.line.ResumeLineWritingStyle

/**
 * Changes the text of a resume line the person typed. No model is asked: the text is kept only when every number and
 * known name in it is backed by a fact of the person.
 */
public interface EditResumeLineTextUseCase : UseCase {
    /**
     * Saves the text of the line when the facts back it. Otherwise saves nothing and names what to confirm first.
     */
    public suspend fun edit(request: EditResumeLineTextRequest): EditResumeLineTextOutcome

    /**
     * Checks the length and the blankness of the text, then in one transaction reads the line again, checks the text
     * against the experience and saves the line. A frozen resume, a missing line and a text to confirm all end the
     * transaction without a write.
     */
    public class EditResumeLineText(
        private val resumes: ResumeRepository,
        private val experience: WorkExperienceQuery,
        skills: SkillCatalog,
        private val transactions: TransactionRunner,
    ) : EditResumeLineTextUseCase {
        private val change = ResumeLineChangeFlow(skills)
        private val screen = ResumeScreenFlow()

        override suspend fun edit(request: EditResumeLineTextRequest): EditResumeLineTextOutcome {
            val words = UntrustedText.of(request.text)
            return when {
                request.text.length > ResumeTextLimits.LINE -> Failed.TooLongText()
                words == null -> Failed.EmptyText()
                else -> editedOf(request, words.cleaned())
            }
        }

        private suspend fun editedOf(request: EditResumeLineTextRequest, text: String): EditResumeLineTextOutcome =
            transactions.inTransaction {
                val resume = resumes.findByLine(request.account, request.lineId)
                val line = resume?.lineOf(request.lineId)
                val held = experience.experienceOf(request.account)
                when {
                    resume == null || line == null -> Verdict.Rollback(Failed.UnknownLine())
                    resume.isFrozen() -> Verdict.Rollback(Failed.Frozen())
                    else -> when (val check = change.check(line, text, held)) {
                        is ResumeLineChangeCheck.NeedsConfirmation ->
                            Verdict.Rollback(NeedsConfirmation(check.unconfirmed))
                        is ResumeLineChangeCheck.Accepted -> {
                            val edited = ResumeLine(line.id, text, check.factIds, ResumeLineWritingStyle.EditedByPerson)
                            val updated = resume.lineEdited(edited)
                            if (updated == null) {
                                Verdict.Rollback(Failed.UnknownLine())
                            } else {
                                resumes.save(updated)
                                Verdict.Commit(Saved(screen.lineViewOf(edited, held)))
                            }
                        }
                    }
                }
            }

        override fun toString(): String = "EditResumeLineText"
    }
}
