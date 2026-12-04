package tallyvane.jobapplications.application.usecase.schedule

import tallyvane.jobapplications.application.model.JobApplicationDetailsView
import tallyvane.jobapplications.application.port.storage.JobApplicationRepository
import tallyvane.jobapplications.domain.tracking.JobApplicationChange
import tallyvane.jobapplications.domain.tracking.JobInterviewAppointment
import tallyvane.jobapplications.domain.tracking.SilentEmployerPolicy
import tallyvane.platform.kernel.Clock
import tallyvane.platform.kernel.IdGenerator
import tallyvane.platform.kernel.TransactionRunner
import tallyvane.platform.kernel.UseCase
import tallyvane.platform.kernel.Verdict
import java.time.ZoneId
import kotlin.time.Instant

/**
 * Sets the interview of an application. The status does not change, and the interview is kept with the zone the
 * person named, so its day is read in that zone.
 */
public interface ScheduleJobInterviewUseCase : UseCase {
    /**
     * Sets the interview of the account's application, or refuses it with its reason.
     */
    public suspend fun schedule(request: ScheduleJobInterviewRequest): ScheduleJobInterviewOutcome

    /**
     * Makes the change in one transaction. The same interview as the one already set writes nothing.
     */
    public class ScheduleJobInterview(
        private val applications: JobApplicationRepository,
        private val transactions: TransactionRunner,
        private val clock: Clock,
        private val ids: IdGenerator,
        private val policy: SilentEmployerPolicy,
    ) : ScheduleJobInterviewUseCase {
        override suspend fun schedule(request: ScheduleJobInterviewRequest): ScheduleJobInterviewOutcome =
            transactions.inTransaction<ScheduleJobInterviewOutcome> {
                val current = applications.find(request.applicationId)?.takeIf { it.isOf(request.account) }
                val moment = readMoment(request.at)
                when {
                    current == null -> Verdict.Rollback(ScheduleJobInterviewOutcome.Failed.UnknownApplication())
                    !knownZone(request.zone) -> Verdict.Rollback(ScheduleJobInterviewOutcome.Failed.UnknownTimeZone())
                    moment == null -> Verdict.Rollback(ScheduleJobInterviewOutcome.Failed.UnreadableTime())
                    else -> {
                        val now = clock.now()
                        val appointment = JobInterviewAppointment(moment, ZoneId.of(request.zone))
                        val next = current.interviewScheduled(appointment, JobApplicationChange(now, ids.next()))
                        val answer = ScheduleJobInterviewOutcome.Scheduled(
                            JobApplicationDetailsView.of(next, next.shownStatus(now, policy)),
                        )
                        if (next == current) {
                            Verdict.Rollback(answer)
                        } else {
                            applications.save(next)
                            Verdict.Commit(answer)
                        }
                    }
                }
            }

        private fun knownZone(zone: String): Boolean = ZoneId.getAvailableZoneIds().contains(zone)

        // The parser reports a malformed moment only by throwing; the refusal it leads to is the answer.
        @Suppress("SwallowedException")
        private fun readMoment(text: String): Instant? = try {
            Instant.parse(text)
        } catch (failure: IllegalArgumentException) {
            null
        }

        override fun toString(): String = "ScheduleJobInterview"
    }
}
