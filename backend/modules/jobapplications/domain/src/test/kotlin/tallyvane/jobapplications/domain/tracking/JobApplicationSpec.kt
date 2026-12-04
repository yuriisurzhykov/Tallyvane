package tallyvane.jobapplications.domain.tracking

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.booleans.shouldBeFalse
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.shouldBe
import tallyvane.jobapplications.domain.history.JobApplicationHistoryKind
import tallyvane.jobapplications.domain.history.JobApplicationHistoryRecord
import java.time.ZoneId
import kotlin.time.Instant
import kotlin.uuid.Uuid

private val APPLICATION: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000d1")
private val ADA: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000a1")
private val VACANCY: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000b1")
private val AT: Instant = Instant.parse("2026-12-03T09:00:00Z")
private val LATER: Instant = Instant.parse("2026-12-05T09:00:00Z")
private val IDENTITY = JobApplicationIdentity(APPLICATION, ADA, VACANCY)
private val UTC_APPOINTMENT = JobInterviewAppointment(LATER, ZoneId.of("UTC"))

private fun change(at: Instant, recordHex: String): JobApplicationChange =
    JobApplicationChange(at, Uuid.parse("00000000-0000-7000-8000-00000000000$recordHex"))

private fun opened(): JobApplication = JobApplication.opened(IDENTITY, change(AT, "1"))

/**
 * What the record of an application shows, for the assertions below.
 */
private class Shown : JobApplication.Record {
    var status: JobApplicationStatus? = null
    var interview: JobInterviewAppointment? = null
    val history = mutableListOf<JobApplicationHistoryRecord>()

    override fun application(
        identity: JobApplicationIdentity,
        company: String?,
        position: String?,
        enteredCompany: String?,
        status: JobApplicationStatus,
        statusChangedAt: Instant,
        interview: JobInterviewAppointment?,
        hasResume: Boolean,
    ) {
        this.status = status
        this.interview = interview
    }

    override fun history(record: JobApplicationHistoryRecord) {
        history += record
    }
}

private fun JobApplication.shown(): Shown = Shown().also { writeTo(it) }

class JobApplicationSpec :
    StringSpec(
        {
            "a saved vacancy is not sent and has one history line that it was added" {
                val shown = opened().shown()

                shown.status shouldBe JobApplicationStatus.NotSent
                shown.history.map { it.kind } shouldBe listOf(JobApplicationHistoryKind.VacancyAdded)
            }

            "the same status returns the application unchanged" {
                val application = opened()

                application.movedTo(JobApplicationStatus.NotSent, change(LATER, "2")) shouldBe application
            }

            "a move into a sent state leaves not sent, and so does a move out of rejected" {
                val sent = opened().movedTo(JobApplicationStatus.Sent, change(LATER, "2"))
                val rejected = sent.movedTo(JobApplicationStatus.Rejected, change(LATER, "3"))

                sent.leftNotSentBy(JobApplicationStatus.NotSent).shouldBeTrue()
                rejected.leftNotSentBy(JobApplicationStatus.Sent).shouldBeFalse()
                rejected.movedTo(JobApplicationStatus.Sent, change(LATER, "4"))
                    .leftNotSentBy(JobApplicationStatus.Rejected).shouldBeTrue()
            }

            "going back to not sent from any other status counts as returned" {
                val sent = opened().movedTo(JobApplicationStatus.Sent, change(LATER, "2"))

                sent.movedTo(JobApplicationStatus.NotSent, change(LATER, "3"))
                    .returnedToNotSentFrom(JobApplicationStatus.Sent).shouldBeTrue()
                opened().returnedToNotSentFrom(JobApplicationStatus.NotSent).shouldBeFalse()
            }

            "rejection takes the interview away" {
                val scheduled = opened().interviewScheduled(UTC_APPOINTMENT, change(LATER, "2"))

                val rejected = scheduled.movedTo(JobApplicationStatus.Rejected, change(LATER, "3"))

                rejected.shown().interview shouldBe null
            }

            "the same interview again writes nothing" {
                val scheduled = opened().interviewScheduled(UTC_APPOINTMENT, change(LATER, "2"))

                scheduled.interviewScheduled(UTC_APPOINTMENT, change(LATER, "3")) shouldBe scheduled
            }

            "scheduling an interview keeps the status" {
                val scheduled = opened().interviewScheduled(UTC_APPOINTMENT, change(LATER, "2"))

                scheduled.shown().status shouldBe JobApplicationStatus.NotSent
            }

            "sending again restarts the two weeks from the new change" {
                val sent = opened().movedTo(JobApplicationStatus.Sent, change(AT, "2"))

                val restarted = sent.waitingRestarted(change(LATER, "3"))

                restarted.changedAt() shouldBe LATER
                restarted.shown().history.last().kind shouldBe JobApplicationHistoryKind.StatusChanged
            }

            "a résumé built again keeps the flag and adds a history line each time" {
                val built = opened().resumeBuilt(change(LATER, "2")).resumeBuilt(change(LATER, "3"))

                built.shown().history.map { it.kind } shouldBe listOf(
                    JobApplicationHistoryKind.VacancyAdded,
                    JobApplicationHistoryKind.ResumeBuilt,
                    JobApplicationHistoryKind.ResumeBuilt,
                )
            }
        },
    )
