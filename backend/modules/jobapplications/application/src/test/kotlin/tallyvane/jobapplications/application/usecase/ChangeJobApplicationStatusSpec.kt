package tallyvane.jobapplications.application.usecase

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import tallyvane.jobapplications.application.EventPublisherFake
import tallyvane.jobapplications.application.JobApplicationRepositoryFake
import tallyvane.jobapplications.application.usecase.status.ChangeJobApplicationStatusOutcome
import tallyvane.jobapplications.application.usecase.status.ChangeJobApplicationStatusRequest
import tallyvane.jobapplications.application.usecase.status.ChangeJobApplicationStatusUseCase
import tallyvane.jobapplications.contract.event.JobApplicationReturnedToNotSentEvent
import tallyvane.jobapplications.contract.event.JobApplicationSentEvent
import tallyvane.jobapplications.domain.history.JobApplicationHistoryKind
import tallyvane.jobapplications.domain.tracking.JobApplication
import tallyvane.jobapplications.domain.tracking.JobApplicationChange
import tallyvane.jobapplications.domain.tracking.JobApplicationIdentity
import tallyvane.jobapplications.domain.tracking.JobApplicationStatus
import tallyvane.jobapplications.domain.tracking.SilentEmployerPolicy
import tallyvane.platform.kernel.ClockFake
import tallyvane.platform.kernel.IdGeneratorFake
import tallyvane.platform.kernel.TransactionRunnerFake
import kotlin.time.Duration.Companion.days
import kotlin.time.Instant
import kotlin.uuid.Uuid

private val APPLICATION: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000d1")
private val ADA: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000a1")
private val GRACE: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000a2")
private val VACANCY: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000b1")
private val AT: Instant = Instant.parse("2026-12-01T09:00:00Z")
private val NOW: Instant = Instant.parse("2026-12-03T09:00:00Z")
private val RECORD: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000e1")

private class Harness(now: Instant, stored: JobApplication) {
    val applications = JobApplicationRepositoryFake().also { it.save(stored) }
    val transactions = TransactionRunnerFake()
    val events = EventPublisherFake()
    val useCase: ChangeJobApplicationStatusUseCase = ChangeJobApplicationStatusUseCase.ChangeJobApplicationStatus(
        applications,
        transactions,
        ClockFake(now),
        IdGeneratorFake(),
        events,
        SilentEmployerPolicy(),
    )
}

private fun notSent(): JobApplication =
    JobApplication.opened(JobApplicationIdentity(APPLICATION, ADA, VACANCY), JobApplicationChange(AT, RECORD))

private fun withStatus(status: JobApplicationStatus, at: Instant = AT): JobApplication =
    notSent().movedTo(status, JobApplicationChange(at, RECORD))

private suspend fun Harness.change(account: Uuid, status: String) =
    useCase.change(ChangeJobApplicationStatusRequest(account, APPLICATION, status))

class ChangeJobApplicationStatusSpec :
    StringSpec(
        {
            "moving to sent announces the copy of the résumé to freeze" {
                val harness = Harness(NOW, notSent())

                harness.change(ADA, "sent").shouldBeInstanceOf<ChangeJobApplicationStatusOutcome.Changed>()

                harness.events.events.single() shouldBe JobApplicationSentEvent(ADA, APPLICATION, VACANCY, NOW)
                harness.transactions.endings.count { it == TransactionRunnerFake.Ending.Committed } shouldBe 1
            }

            "moving out of rejected into a sent state announces the copy again" {
                val harness = Harness(NOW, withStatus(JobApplicationStatus.Rejected))

                harness.change(ADA, "interview").shouldBeInstanceOf<ChangeJobApplicationStatusOutcome.Changed>()

                harness.events.events.single() shouldBe JobApplicationSentEvent(ADA, APPLICATION, VACANCY, NOW)
            }

            "moving back to not sent announces that the copy is dropped" {
                val harness = Harness(NOW, withStatus(JobApplicationStatus.Sent))

                harness.change(ADA, "not_sent").shouldBeInstanceOf<ChangeJobApplicationStatusOutcome.Changed>()

                harness.events.events.single() shouldBe
                    JobApplicationReturnedToNotSentEvent(ADA, APPLICATION, VACANCY, NOW)
            }

            "repeating the status it already has writes nothing and announces nothing" {
                val harness = Harness(NOW, withStatus(JobApplicationStatus.Sent))

                harness.change(ADA, "sent").shouldBeInstanceOf<ChangeJobApplicationStatusOutcome.Changed>()

                harness.events.events shouldBe emptyList()
                harness.transactions.endings.single() shouldBe TransactionRunnerFake.Ending.RolledBack
            }

            "sending a silent application again starts its two weeks from now and writes the change" {
                val stored = withStatus(JobApplicationStatus.Sent, AT)
                val harness = Harness(AT + 15.days, stored)

                val outcome = harness.change(ADA, "sent")

                (outcome as ChangeJobApplicationStatusOutcome.Changed).details.summary.changedAt shouldBe AT + 15.days
                harness.events.events shouldBe emptyList()
            }

            "a stored silent status moved to sent takes the status, writes the history line, and announces nothing" {
                val harness = Harness(NOW, withStatus(JobApplicationStatus.Silent))

                val outcome = harness.change(ADA, "sent")

                val details = outcome.shouldBeInstanceOf<ChangeJobApplicationStatusOutcome.Changed>().details
                details.summary.status shouldBe JobApplicationStatus.Sent
                details.history.first().kind shouldBe JobApplicationHistoryKind.StatusChanged
                details.history.first().status shouldBe JobApplicationStatus.Sent
                harness.applications.find(APPLICATION)?.status() shouldBe JobApplicationStatus.Sent
                harness.events.events shouldBe emptyList()
                harness.transactions.endings.single() shouldBe TransactionRunnerFake.Ending.Committed
            }

            "an unknown status is refused and nothing is kept" {
                val harness = Harness(NOW, notSent())

                harness.change(ADA, "hired") shouldBe ChangeJobApplicationStatusOutcome.Failed.UnknownStatus()
                harness.transactions.endings.single() shouldBe TransactionRunnerFake.Ending.RolledBack
            }

            "another account's application is not visible and is not changed" {
                val harness = Harness(NOW, notSent())

                harness.change(GRACE, "sent") shouldBe ChangeJobApplicationStatusOutcome.Failed.UnknownApplication()
                harness.applications.find(APPLICATION)?.status() shouldBe JobApplicationStatus.NotSent
                harness.events.events shouldBe emptyList()
            }
        },
    )
