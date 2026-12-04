package tallyvane.jobapplications.application.usecase

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import tallyvane.jobapplications.application.JobApplicationRepositoryFake
import tallyvane.jobapplications.application.usecase.schedule.ScheduleJobInterviewOutcome
import tallyvane.jobapplications.application.usecase.schedule.ScheduleJobInterviewRequest
import tallyvane.jobapplications.application.usecase.schedule.ScheduleJobInterviewUseCase
import tallyvane.jobapplications.domain.tracking.JobApplication
import tallyvane.jobapplications.domain.tracking.JobApplicationChange
import tallyvane.jobapplications.domain.tracking.JobApplicationIdentity
import tallyvane.jobapplications.domain.tracking.JobApplicationStatus
import tallyvane.jobapplications.domain.tracking.SilentEmployerPolicy
import tallyvane.platform.kernel.ClockFake
import tallyvane.platform.kernel.IdGeneratorFake
import tallyvane.platform.kernel.TransactionRunnerFake
import kotlin.time.Instant
import kotlin.uuid.Uuid

private val APPLICATION: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000d1")
private val ADA: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000a1")
private val GRACE: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000a2")
private val VACANCY: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000b1")
private val NOW: Instant = Instant.parse("2026-12-03T09:00:00Z")
private const val AT_TEXT = "2026-12-04T15:00:00+02:00"

private fun stored(): JobApplication = JobApplication.opened(
    JobApplicationIdentity(APPLICATION, ADA, VACANCY),
    JobApplicationChange(NOW, Uuid.parse("00000000-0000-7000-8000-0000000000e1")),
)

private fun useCase(applications: JobApplicationRepositoryFake, transactions: TransactionRunnerFake) =
    ScheduleJobInterviewUseCase.ScheduleJobInterview(
        applications,
        transactions,
        ClockFake(NOW),
        IdGeneratorFake(),
        SilentEmployerPolicy(),
    )

class ScheduleJobInterviewSpec :
    StringSpec(
        {
            "an interview is kept with its zone and leaves the status as it was" {
                val applications = JobApplicationRepositoryFake().also { it.save(stored()) }
                val transactions = TransactionRunnerFake()

                val outcome = useCase(applications, transactions).schedule(
                    ScheduleJobInterviewRequest(ADA, APPLICATION, AT_TEXT, "Europe/Kyiv"),
                )

                val details = outcome.shouldBeInstanceOf<ScheduleJobInterviewOutcome.Scheduled>().details
                details.summary.interviewZone shouldBe "Europe/Kyiv"
                details.summary.status shouldBe JobApplicationStatus.NotSent
                details.history.first().interviewAt shouldBe Instant.parse("2026-12-04T13:00:00Z")
                transactions.endings.single() shouldBe TransactionRunnerFake.Ending.Committed
            }

            "the same interview again writes nothing" {
                val applications = JobApplicationRepositoryFake().also { it.save(stored()) }
                val transactions = TransactionRunnerFake()
                val scheduling = useCase(applications, transactions)
                val request = ScheduleJobInterviewRequest(ADA, APPLICATION, AT_TEXT, "Europe/Kyiv")
                scheduling.schedule(request)

                scheduling.schedule(request).shouldBeInstanceOf<ScheduleJobInterviewOutcome.Scheduled>()

                transactions.endings.last() shouldBe TransactionRunnerFake.Ending.RolledBack
            }

            "a zone the platform does not know is refused" {
                val applications = JobApplicationRepositoryFake().also { it.save(stored()) }

                useCase(applications, TransactionRunnerFake())
                    .schedule(ScheduleJobInterviewRequest(ADA, APPLICATION, AT_TEXT, "Mars/Base")) shouldBe
                    ScheduleJobInterviewOutcome.Failed.UnknownTimeZone()
            }

            "a time that cannot be read is refused" {
                val applications = JobApplicationRepositoryFake().also { it.save(stored()) }

                useCase(applications, TransactionRunnerFake())
                    .schedule(ScheduleJobInterviewRequest(ADA, APPLICATION, "tomorrow", "UTC")) shouldBe
                    ScheduleJobInterviewOutcome.Failed.UnreadableTime()
            }

            "another account's application is not visible" {
                val applications = JobApplicationRepositoryFake().also { it.save(stored()) }

                useCase(applications, TransactionRunnerFake())
                    .schedule(ScheduleJobInterviewRequest(GRACE, APPLICATION, AT_TEXT, "UTC")) shouldBe
                    ScheduleJobInterviewOutcome.Failed.UnknownApplication()
            }
        },
    )
