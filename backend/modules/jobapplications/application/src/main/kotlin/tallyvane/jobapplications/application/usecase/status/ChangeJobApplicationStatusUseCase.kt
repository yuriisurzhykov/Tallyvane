package tallyvane.jobapplications.application.usecase.status

import tallyvane.jobapplications.application.model.JobApplicationDetailsView
import tallyvane.jobapplications.application.port.storage.JobApplicationRepository
import tallyvane.jobapplications.contract.event.JobApplicationReturnedToNotSentEvent
import tallyvane.jobapplications.contract.event.JobApplicationSentEvent
import tallyvane.jobapplications.domain.tracking.JobApplication
import tallyvane.jobapplications.domain.tracking.JobApplicationChange
import tallyvane.jobapplications.domain.tracking.JobApplicationStatus
import tallyvane.jobapplications.domain.tracking.SilentEmployerPolicy
import tallyvane.platform.events.EventPublisher
import tallyvane.platform.kernel.Clock
import tallyvane.platform.kernel.IdGenerator
import tallyvane.platform.kernel.TransactionRunner
import tallyvane.platform.kernel.UseCase
import tallyvane.platform.kernel.Verdict
import kotlin.time.Instant
import kotlin.uuid.Uuid

/**
 * Moves an application to the status a person chose. Announces the moment a résumé is frozen (a sent state
 * entered from "not sent" or "rejected") and the moment it is dropped (back to "not sent").
 */
public interface ChangeJobApplicationStatusUseCase : UseCase {
    /**
     * Changes the status of the account's application, or refuses it with its reason.
     */
    public suspend fun change(request: ChangeJobApplicationStatusRequest): ChangeJobApplicationStatusOutcome

    /**
     * Makes the change in one transaction, and announces it in that same commit. A sent application that the employer
     * has left silent starts its two weeks again when a person marks it sent once more; any other repeat of a status
     * writes nothing and announces nothing.
     */
    @Suppress("LongParameterList") // The use case needs each of these collaborators, and none can be grouped.
    public class ChangeJobApplicationStatus(
        private val applications: JobApplicationRepository,
        private val transactions: TransactionRunner,
        private val clock: Clock,
        private val ids: IdGenerator,
        private val events: EventPublisher,
        private val policy: SilentEmployerPolicy,
    ) : ChangeJobApplicationStatusUseCase {
        override suspend fun change(request: ChangeJobApplicationStatusRequest): ChangeJobApplicationStatusOutcome =
            transactions.inTransaction<ChangeJobApplicationStatusOutcome> {
                val current = applications.find(request.applicationId)?.takeIf { it.isOf(request.account) }
                val target = JobApplicationStatus.keyed(request.status)
                when {
                    current == null -> Verdict.Rollback(ChangeJobApplicationStatusOutcome.Failed.UnknownApplication())
                    target == null -> Verdict.Rollback(ChangeJobApplicationStatusOutcome.Failed.UnknownStatus())
                    else -> {
                        val now = clock.now()
                        val change = JobApplicationChange(now, ids.next())
                        val waitingAgain = current.status() == JobApplicationStatus.Sent &&
                            target == JobApplicationStatus.Sent &&
                            current.shownStatus(now, policy) == JobApplicationStatus.Silent
                        val next = if (waitingAgain) {
                            current.waitingRestarted(change)
                        } else {
                            current.movedTo(target, change)
                        }
                        val answer = ChangeJobApplicationStatusOutcome.Changed(
                            JobApplicationDetailsView.of(next, next.shownStatus(now, policy)),
                        )
                        if (next == current) {
                            Verdict.Rollback(answer)
                        } else {
                            applications.save(next)
                            announce(request.account, current, next, now)
                            Verdict.Commit(answer)
                        }
                    }
                }
            }

        private fun announce(account: Uuid, previous: JobApplication, next: JobApplication, now: Instant) {
            if (next.leftNotSentBy(previous.status())) {
                events.publish(JobApplicationSentEvent(account, next.id(), next.vacancyId(), now))
            }
            if (next.returnedToNotSentFrom(previous.status())) {
                events.publish(JobApplicationReturnedToNotSentEvent(account, next.id(), next.vacancyId(), now))
            }
        }

        override fun toString(): String = "ChangeJobApplicationStatus"
    }
}
