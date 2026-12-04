package tallyvane.resume.application.command

import tallyvane.experience.contract.command.WorkExperienceRecordingCommand
import tallyvane.experience.contract.model.ExperienceFactView
import tallyvane.experience.contract.model.ExperienceRecordingDraftView
import tallyvane.experience.contract.model.ExperienceRecordingRequestView
import tallyvane.experience.contract.model.WorkExperienceView
import tallyvane.resume.application.query.WorkExperienceQueryFake
import kotlin.uuid.Uuid

/**
 * A [WorkExperienceRecordingCommand] that reads every words as the same draft: the facts and the model status it was
 * given. Keeping a draft adds its facts to the experience fake, as the experience module adds them to the experience.
 * [beforePrepare] runs before each reading, so a test can change the resume while the model is asked.
 */
class WorkExperienceRecordingCommandFake(
    private val experience: WorkExperienceQueryFake,
    private val facts: List<ExperienceFactView>,
    private val modelStatus: String,
    private val beforePrepare: () -> Unit = {},
) : WorkExperienceRecordingCommand {
    private val asked = mutableListOf<ExperienceRecordingRequestView>()
    private val kept = mutableListOf<ExperienceRecordingDraftView>()

    /**
     * How many readings were asked for so far.
     */
    val askedCount: Int get() = asked.size

    /**
     * How many drafts were kept so far.
     */
    val keptCount: Int get() = kept.size

    override suspend fun prepareRecording(request: ExperienceRecordingRequestView): ExperienceRecordingDraftView {
        beforePrepare()
        asked += request
        return ExperienceRecordingDraftView(request, ENTRY, facts, emptyList(), modelStatus)
    }

    override fun keepRecording(draft: ExperienceRecordingDraftView) {
        kept += draft
        val account = draft.request.account
        val current = experience.experienceOf(account)
        val grown = current.facts + draft.facts
        val revision = current.revision + 1
        experience.keep(account, WorkExperienceView(current.workplaces, grown, current.missingTopics, revision))
    }

    override fun toString(): String = "WorkExperienceRecordingCommandFake(${asked.size}, ${kept.size})"

    companion object {
        val ENTRY: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000c9")
    }
}
