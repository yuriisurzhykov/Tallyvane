package tallyvane.vacancymatching.application.usecase.decline

import tallyvane.platform.kernel.Clock
import tallyvane.platform.kernel.TransactionRunner
import tallyvane.platform.kernel.UseCase
import tallyvane.platform.kernel.Verdict
import tallyvane.vacancymatching.application.flow.ComparisonExperienceCommands
import tallyvane.vacancymatching.application.flow.ComparisonScreenFlow
import tallyvane.vacancymatching.application.flow.ComparisonSources
import tallyvane.vacancymatching.application.flow.RequirementTargetFlow
import tallyvane.vacancymatching.application.model.reading.RequirementTargetReading
import tallyvane.vacancymatching.application.usecase.decline.DeclineUncoveredRequirementQuestionOutcome.Declined
import tallyvane.vacancymatching.application.usecase.decline.DeclineUncoveredRequirementQuestionOutcome.Failed
import tallyvane.vacancymatching.domain.comparison.ComparisonStamp

/**
 * Declines the question about a requirement: the person has no experience of it, so it is never asked about again.
 */
public interface DeclineUncoveredRequirementQuestionUseCase : UseCase {
    /**
     * Declares the requirement never had and returns the screen. A requirement that is closed already is left as it is.
     */
    public suspend fun decline(
        request: DeclineUncoveredRequirementQuestionRequest,
    ): DeclineUncoveredRequirementQuestionOutcome

    /**
     * Declares the topic of the requirement missing and marks the requirement declined in the stored comparison, in one
     * transaction. The comparison is read before the declaration is made, as it is for an answer, and it is saved with
     * the stamp of the experience after the declaration. No model is asked.
     */
    public class DeclineUncoveredRequirementQuestion(
        private val sources: ComparisonSources,
        private val commands: ComparisonExperienceCommands,
        private val transactions: TransactionRunner,
        private val clock: Clock,
    ) : DeclineUncoveredRequirementQuestionUseCase {
        private val targets = RequirementTargetFlow(sources, clock)
        private val screen = ComparisonScreenFlow()

        // A closed requirement is shown as it is and nothing is written, so its transaction rolls back.
        override suspend fun decline(
            request: DeclineUncoveredRequirementQuestionRequest,
        ): DeclineUncoveredRequirementQuestionOutcome = transactions.inTransaction {
            val reading = targets.readingOf(request.account, request.target)
            when {
                reading == null -> Verdict.Rollback(Failed.UnknownRequirement())
                reading.coverage.isClosed() -> Verdict.Rollback(
                    Declined(screen.assemble(reading.vacancy, reading.comparison, reading.experience)),
                )
                else -> when (val outcome = declaredAndSaved(request, reading)) {
                    is Declined -> Verdict.Commit(outcome)
                    else -> Verdict.Rollback(outcome)
                }
            }
        }

        private fun declaredAndSaved(
            request: DeclineUncoveredRequirementQuestionRequest,
            reading: RequirementTargetReading,
        ): DeclineUncoveredRequirementQuestionOutcome {
            commands.declarations.declareMissing(request.account, targets.topicOf(reading.requirement))
            val experience = sources.experience.experienceOf(request.account)
            val stamp = ComparisonStamp(
                experience.revision,
                clock.now(),
                experience.facts.map { it.id }.toSet(),
            )
            val declining = reading.comparison.declining(reading.requirement.id, stamp)
            return declining?.let {
                sources.comparisons.save(it)
                Declined(screen.assemble(reading.vacancy, it, experience))
            } ?: Failed.UnknownRequirement()
        }

        override fun toString(): String = "DeclineUncoveredRequirementQuestion"
    }
}
