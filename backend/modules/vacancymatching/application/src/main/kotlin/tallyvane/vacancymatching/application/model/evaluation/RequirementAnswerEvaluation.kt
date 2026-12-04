package tallyvane.vacancymatching.application.model.evaluation

import tallyvane.experience.contract.model.ExperienceRecordingDraftView
import tallyvane.vacancymatching.domain.reevaluation.RequirementReevaluationSelection

/**
 * What an answer to a requirement question is made from before it is written: the recording read from the words, the
 * requirements the model was asked about with the facts it could use, and the model's outcome. A null [outcome] means
 * the words held no fact, so the model was not asked.
 */
public class RequirementAnswerEvaluation(
    public val draft: ExperienceRecordingDraftView,
    public val selection: RequirementReevaluationSelection,
    public val outcome: CoverageEvaluationOutcome?,
) {
    override fun toString(): String = "RequirementAnswerEvaluation(${draft.entryId})"
}
