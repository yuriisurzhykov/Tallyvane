package tallyvane.resume.application.subscriber

import tallyvane.jobapplications.contract.event.JobApplicationSentEvent
import tallyvane.platform.events.EventSubscriber
import tallyvane.resume.application.flow.ResumeHeaderContactsFlow
import tallyvane.resume.application.port.storage.FrozenResumeSnapshotRepository
import tallyvane.resume.application.port.storage.ResumeRepository
import tallyvane.resume.domain.snapshot.FrozenResumeSnapshot
import tallyvane.resumecontacts.contract.query.ResumeContactDetailsQuery
import kotlin.reflect.KClass
import kotlin.time.Instant
import kotlin.uuid.Uuid

/**
 * Answers an application being sent by freezing the resume built for its vacancy, if there is one.
 *
 * The copy keeps the text, the contact details and the template as they are at the sending. A copy that already exists
 * is kept as it is, so a second sending after a return to "rejected" never replaces the first copy.
 *
 * Runs in the transaction that sends the application, so the freeze and the copy commit together with it.
 */
public class FreezeResumeOnJobApplicationSentSubscriber(
    private val resumes: ResumeRepository,
    private val snapshots: FrozenResumeSnapshotRepository,
    private val contacts: ResumeContactDetailsQuery,
) : EventSubscriber<JobApplicationSentEvent> {
    override val eventType: KClass<JobApplicationSentEvent> = JobApplicationSentEvent::class

    private val headers = ResumeHeaderContactsFlow()

    override fun on(event: JobApplicationSentEvent) {
        event.reportTo { account: Uuid, _: Uuid, vacancyId: Uuid -> freeze(account, vacancyId, event.occurredAt) }
    }

    private fun freeze(account: Uuid, vacancyId: Uuid, at: Instant) {
        val resume = resumes.find(account, vacancyId) ?: return
        if (snapshots.find(account, vacancyId) != null) return
        val header = headers.headerOf(contacts.contactDetailsOf(account))
        snapshots.save(FrozenResumeSnapshot.made(account, vacancyId, resume.documentWith(header), at))
        resumes.save(resume.frozen(at))
    }

    override fun toString(): String = "FreezeResumeOnJobApplicationSentSubscriber"
}
