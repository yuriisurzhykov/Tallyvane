package tallyvane.resume.application.subscriber

import tallyvane.jobapplications.contract.event.JobApplicationReturnedToNotSentEvent
import tallyvane.platform.events.EventSubscriber
import tallyvane.resume.application.port.storage.FrozenResumeSnapshotRepository
import tallyvane.resume.application.port.storage.ResumeRepository
import kotlin.reflect.KClass
import kotlin.uuid.Uuid

/**
 * Answers an application going back to "not sent" by deleting the copy of its resume and lifting the freeze, so that
 * the resume can be edited and sent again.
 *
 * Runs in the transaction that makes the change, so the copy goes in the same commit.
 */
public class UnfreezeResumeOnJobApplicationReturnedToNotSentSubscriber(
    private val resumes: ResumeRepository,
    private val snapshots: FrozenResumeSnapshotRepository,
) : EventSubscriber<JobApplicationReturnedToNotSentEvent> {
    override val eventType: KClass<JobApplicationReturnedToNotSentEvent> = JobApplicationReturnedToNotSentEvent::class

    override fun on(event: JobApplicationReturnedToNotSentEvent) {
        event.reportTo { account: Uuid, _: Uuid, vacancyId: Uuid -> unfreeze(account, vacancyId) }
    }

    private fun unfreeze(account: Uuid, vacancyId: Uuid) {
        snapshots.remove(account, vacancyId)
        resumes.find(account, vacancyId)?.let { resumes.save(it.unfrozen()) }
    }

    override fun toString(): String = "UnfreezeResumeOnJobApplicationReturnedToNotSentSubscriber"
}
