package tallyvane.resume.application.usecase.confirm

import tallyvane.experience.contract.command.WorkExperienceRecordingCommand
import tallyvane.experience.contract.model.ExperienceRecordingDraftView
import tallyvane.experience.contract.query.WorkExperienceQuery
import tallyvane.platform.kernel.TransactionRunner
import tallyvane.platform.kernel.UntrustedText
import tallyvane.platform.kernel.UseCase
import tallyvane.platform.kernel.Verdict
import tallyvane.resume.application.flow.ResumeLineExperienceFlow
import tallyvane.resume.application.flow.ResumeScreenFlow
import tallyvane.resume.application.flow.ResumeTextLimits
import tallyvane.resume.application.port.storage.ResumeRepository
import tallyvane.resume.application.usecase.confirm.ConfirmResumeLineAsNewExperienceOutcome.Failed
import tallyvane.resume.application.usecase.confirm.ConfirmResumeLineAsNewExperienceOutcome.Saved
import tallyvane.resume.domain.resume.Resume

/**
 * Confirms the new text of a resume line as new experience: the words are kept as experience, and the line says them.
 */
public interface ConfirmResumeLineAsNewExperienceUseCase : UseCase {
    /**
     * Keeps the words of the person as experience and saves the line with the new text. Words are kept even when the
     * model cannot read them, as not yet read, and then the line stays as it was.
     */
    public suspend fun confirm(
        request: ConfirmResumeLineAsNewExperienceRequest,
    ): ConfirmResumeLineAsNewExperienceOutcome

    /**
     * Checks the text, reads the line in a transaction, and asks the experience to read the words outside any
     * transaction. Then one transaction reads the resume again: a resume gone or frozen by then writes nothing, and
     * otherwise the words are kept and the line is saved. The facts the line gains are those the experience holds.
     */
    public class ConfirmResumeLineAsNewExperience(
        private val resumes: ResumeRepository,
        private val experience: WorkExperienceQuery,
        private val recording: WorkExperienceRecordingCommand,
        private val transactions: TransactionRunner,
    ) : ConfirmResumeLineAsNewExperienceUseCase {
        private val flow = ResumeLineExperienceFlow()
        private val screen = ResumeScreenFlow()

        override suspend fun confirm(
            request: ConfirmResumeLineAsNewExperienceRequest,
        ): ConfirmResumeLineAsNewExperienceOutcome = when {
            request.text.length > ResumeTextLimits.LINE -> Failed.TooLongText()
            else -> confirmOf(request)
        }

        private suspend fun confirmOf(
            request: ConfirmResumeLineAsNewExperienceRequest,
        ): ConfirmResumeLineAsNewExperienceOutcome {
            val words = UntrustedText.of(request.text)
            return if (words == null) Failed.EmptyText() else askedAndWritten(request, words)
        }

        // The resume is read before the model is asked, so nothing is asked about a line that is not there.
        private suspend fun askedAndWritten(
            request: ConfirmResumeLineAsNewExperienceRequest,
            words: UntrustedText,
        ): ConfirmResumeLineAsNewExperienceOutcome {
            val resume = transactions.inTransaction {
                Verdict.Rollback(resumes.findByLine(request.account, request.lineId))
            }
            return when {
                resume == null -> Failed.UnknownLine()
                resume.isFrozen() -> Failed.Frozen()
                else -> answeredWith(request, resume, words)
            }
        }

        private suspend fun answeredWith(
            request: ConfirmResumeLineAsNewExperienceRequest,
            resume: Resume,
            words: UntrustedText,
        ): ConfirmResumeLineAsNewExperienceOutcome {
            val workplace = flow.workplaceOf(resume, request.lineId)
            val draft = recording.prepareRecording(flow.recordingOf(request.account, words, workplace))
            val refusal = refusalOf(draft)
            return when {
                refusal != null -> keptRefusal(request, draft, refusal)
                draft.facts.isEmpty() -> Failed.NothingToRecord()
                else -> keptAndEdited(request, draft, words)
            }
        }

        private fun refusalOf(draft: ExperienceRecordingDraftView): Failed? = when (draft.modelStatus) {
            UNAVAILABLE -> Failed.ModelUnavailable()
            OVER_BUDGET -> Failed.BudgetSpent()
            else -> null
        }

        // The words are kept as not yet read, so nothing the person said is lost; the line itself does not change.
        private suspend fun keptRefusal(
            request: ConfirmResumeLineAsNewExperienceRequest,
            draft: ExperienceRecordingDraftView,
            refusal: Failed,
        ): ConfirmResumeLineAsNewExperienceOutcome = transactions.inTransaction {
            val resume = resumes.findByLine(request.account, request.lineId)
            when {
                resume == null -> Verdict.Rollback(Failed.UnknownLine())
                resume.isFrozen() -> Verdict.Rollback(Failed.Frozen())
                else -> {
                    recording.keepRecording(draft)
                    Verdict.Commit(refusal)
                }
            }
        }

        private suspend fun keptAndEdited(
            request: ConfirmResumeLineAsNewExperienceRequest,
            draft: ExperienceRecordingDraftView,
            words: UntrustedText,
        ): ConfirmResumeLineAsNewExperienceOutcome = transactions.inTransaction {
            // Everything is read again here, since the resume may have changed while the model was asked.
            val resume = resumes.findByLine(request.account, request.lineId)
            val line = resume?.lineOf(request.lineId)
            when {
                resume == null || line == null -> Verdict.Rollback(Failed.UnknownLine())
                resume.isFrozen() -> Verdict.Rollback(Failed.Frozen())
                else -> {
                    recording.keepRecording(draft)
                    val held = experience.experienceOf(request.account)
                    val edited = flow.editedLine(line, words.cleaned(), flow.newFactIds(draft, held))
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

        override fun toString(): String = "ConfirmResumeLineAsNewExperience"

        private companion object {
            const val UNAVAILABLE = "unavailable"
            const val OVER_BUDGET = "over_budget"
        }
    }
}
