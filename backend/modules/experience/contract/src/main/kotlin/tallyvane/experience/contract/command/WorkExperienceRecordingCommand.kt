package tallyvane.experience.contract.command

import tallyvane.experience.contract.model.ExperienceRecordingDraftView
import tallyvane.experience.contract.model.ExperienceRecordingRequestView

/**
 * How a neighbouring module records what a person said about their work, in two steps: the slow reading of the
 * words first, then the keeping of its result inside the neighbour's own transaction.
 */
public interface WorkExperienceRecordingCommand {
    /**
     * Reads the words of [request] and keeps nothing. Call it outside a transaction: it asks the model.
     */
    public suspend fun prepareRecording(request: ExperienceRecordingRequestView): ExperienceRecordingDraftView

    /**
     * Keeps [draft] inside the transaction of the caller.
     */
    public fun keepRecording(draft: ExperienceRecordingDraftView)
}
