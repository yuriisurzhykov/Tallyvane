package tallyvane.resume.application.usecase.rewrite

import tallyvane.catalog.contract.SkillCatalog
import tallyvane.experience.contract.query.WorkExperienceQuery
import tallyvane.platform.kernel.TransactionRunner
import tallyvane.platform.kernel.UntrustedText
import tallyvane.platform.kernel.UseCase
import tallyvane.platform.kernel.Verdict
import tallyvane.resume.application.flow.ResumeFactReading
import tallyvane.resume.application.flow.ResumeLineChangeFlow
import tallyvane.resume.application.flow.ResumeScreenFlow
import tallyvane.resume.application.flow.ResumeTextLimits
import tallyvane.resume.application.model.change.ResumeLineChangeCheck
import tallyvane.resume.application.model.writing.ResumeRewritingRequest
import tallyvane.resume.application.model.writing.ResumeWritingOutcome
import tallyvane.resume.application.port.model.ResumeLineWriter
import tallyvane.resume.application.port.storage.ResumeRepository
import tallyvane.resume.application.usecase.rewrite.RewriteResumeLineByInstructionOutcome.Failed
import tallyvane.resume.application.usecase.rewrite.RewriteResumeLineByInstructionOutcome.NeedsConfirmation
import tallyvane.resume.application.usecase.rewrite.RewriteResumeLineByInstructionOutcome.Saved
import tallyvane.resume.domain.line.ResumeLine
import tallyvane.resume.domain.line.ResumeLineWritingStyle

/**
 * Rewrites a resume line by the person's instruction. The model writes the new line; it is kept only when every number
 * and known name in it is backed by a fact of the person, and the model is never asked about a line that is not there.
 */
public interface RewriteResumeLineByInstructionUseCase : UseCase {
    /**
     * Asks the model for the rewritten line and saves it when the facts back it. Otherwise saves nothing.
     */
    public suspend fun rewrite(request: RewriteResumeLineByInstructionRequest): RewriteResumeLineByInstructionOutcome

    /**
     * Checks the instruction, reads the line in a transaction, asks the model outside any transaction, then reads the
     * resume again in one transaction. A resume gone, frozen or refused by the model ends that transaction without a
     * write; a rewritten line that the facts back is saved as written by the model.
     */
    public class RewriteResumeLineByInstruction(
        private val resumes: ResumeRepository,
        private val experience: WorkExperienceQuery,
        private val writer: ResumeLineWriter,
        skills: SkillCatalog,
        private val transactions: TransactionRunner,
    ) : RewriteResumeLineByInstructionUseCase {
        private val change = ResumeLineChangeFlow(skills)
        private val facts = ResumeFactReading()
        private val screen = ResumeScreenFlow()

        override suspend fun rewrite(
            request: RewriteResumeLineByInstructionRequest,
        ): RewriteResumeLineByInstructionOutcome {
            val instruction = UntrustedText.of(request.instruction)
            return when {
                request.instruction.length > ResumeTextLimits.INSTRUCTION -> Failed.TooLongText()
                instruction == null -> Failed.EmptyText()
                else -> rewrittenOf(request, instruction.cleaned())
            }
        }

        // The line is read before the model is asked, so nothing is asked about a line that is not there.
        private suspend fun rewrittenOf(
            request: RewriteResumeLineByInstructionRequest,
            instruction: String,
        ): RewriteResumeLineByInstructionOutcome {
            val resume = transactions.inTransaction {
                Verdict.Rollback(resumes.findByLine(request.account, request.lineId))
            }
            val line = resume?.lineOf(request.lineId)
            return when {
                resume == null || line == null -> Failed.UnknownLine()
                resume.isFrozen() -> Failed.Frozen()
                else -> answeredAndSaved(request, line, instruction)
            }
        }

        private suspend fun answeredAndSaved(
            request: RewriteResumeLineByInstructionRequest,
            line: ResumeLine,
            instruction: String,
        ): RewriteResumeLineByInstructionOutcome {
            val cited = facts.factsOf(experience.experienceOf(request.account)).filter { it.id in line.factIds }
            val written = writer.rewriteLine(ResumeRewritingRequest(request.account, line.text, instruction, cited))
            return transactions.inTransaction {
                val current = resumes.findByLine(request.account, request.lineId)
                val currentLine = current?.lineOf(request.lineId)
                val held = experience.experienceOf(request.account)
                val text = rewrittenTextOf(written)
                when {
                    current == null || currentLine == null -> Verdict.Rollback(Failed.UnknownLine())
                    current.isFrozen() -> Verdict.Rollback(Failed.Frozen())
                    written is ResumeWritingOutcome.OverBudget -> Verdict.Rollback(Failed.BudgetSpent())
                    text == null -> Verdict.Rollback(Failed.ModelUnavailable())
                    else -> when (val check = change.check(currentLine, text, held)) {
                        is ResumeLineChangeCheck.NeedsConfirmation ->
                            Verdict.Rollback(NeedsConfirmation(check.unconfirmed))
                        is ResumeLineChangeCheck.Accepted -> {
                            val rewritten = ResumeLine(
                                currentLine.id,
                                text,
                                check.factIds,
                                ResumeLineWritingStyle.RewrittenByModel,
                            )
                            val updated = current.lineEdited(rewritten)
                            if (updated == null) {
                                Verdict.Rollback(Failed.UnknownLine())
                            } else {
                                resumes.save(updated)
                                Verdict.Commit(Saved(screen.lineViewOf(rewritten, held)))
                            }
                        }
                    }
                }
            }
        }

        // The model must write exactly one line, not blank and no longer than a resume line; anything else is refused.
        private fun rewrittenTextOf(written: ResumeWritingOutcome): String? {
            val single = (written as? ResumeWritingOutcome.Written)?.lines?.singleOrNull()
            return single?.text?.trim()?.takeIf { it.isNotEmpty() && it.length <= ResumeTextLimits.LINE }
        }

        override fun toString(): String = "RewriteResumeLineByInstruction"
    }
}
