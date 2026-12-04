package tallyvane.vacancymatching.application.command

import tallyvane.experience.contract.command.WorkExperienceRecordingCommand
import tallyvane.experience.contract.model.ExperienceRecordingDraftView
import tallyvane.experience.contract.model.ExperienceRecordingRequestView
import tallyvane.experience.contract.model.WorkExperienceView
import tallyvane.vacancymatching.application.port.storage.VacancyExperienceComparisonRepositoryFake
import tallyvane.vacancymatching.application.query.WorkExperienceQueryFake

/**
 * A [WorkExperienceRecordingCommand] that reads every request as the given [draft]. Keeping a draft adds its facts and
 * workplaces to the experience of its account and marks the comparisons of that account outdated, as the event of the
 * real command does inside the same transaction.
 */
class WorkExperienceRecordingCommandFake(
    private val draft: ExperienceRecordingDraftView,
    private val experiences: WorkExperienceQueryFake,
    private val comparisons: VacancyExperienceComparisonRepositoryFake,
) : WorkExperienceRecordingCommand {
    private val asked = mutableListOf<ExperienceRecordingRequestView>()
    private val kept = mutableListOf<ExperienceRecordingDraftView>()

    /**
     * The requests the command was asked to read, in order.
     */
    val requests: List<ExperienceRecordingRequestView> get() = asked.toList()

    /**
     * The drafts that were kept, in order.
     */
    val keptDrafts: List<ExperienceRecordingDraftView> get() = kept.toList()

    override suspend fun prepareRecording(request: ExperienceRecordingRequestView): ExperienceRecordingDraftView {
        asked += request
        return draft
    }

    override fun keepRecording(draft: ExperienceRecordingDraftView) {
        kept += draft
        val account = draft.request.account
        val current = experiences.experienceOf(account)
        val revision = current.revision + 1
        experiences.keep(
            account,
            WorkExperienceView(
                current.workplaces + draft.workplaces,
                current.facts + draft.facts,
                current.missingTopics,
                revision,
            ),
        )
        comparisons.markOutdatedOf(account, revision)
    }

    override fun toString(): String = "WorkExperienceRecordingCommandFake(${kept.size})"
}
