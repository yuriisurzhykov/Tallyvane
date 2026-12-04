package tallyvane.jobapplications.application.usecase

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import tallyvane.jobapplications.application.JobApplicationRepositoryFake
import tallyvane.jobapplications.application.usecase.show.ShowJobApplicationDetailsOutcome
import tallyvane.jobapplications.application.usecase.show.ShowJobApplicationDetailsRequest
import tallyvane.jobapplications.application.usecase.show.ShowJobApplicationDetailsUseCase
import tallyvane.jobapplications.domain.history.JobApplicationHistoryKind
import tallyvane.jobapplications.domain.tracking.JobApplication
import tallyvane.jobapplications.domain.tracking.JobApplicationChange
import tallyvane.jobapplications.domain.tracking.JobApplicationIdentity
import tallyvane.jobapplications.domain.tracking.JobApplicationStatus
import tallyvane.jobapplications.domain.tracking.SilentEmployerPolicy
import tallyvane.platform.kernel.ClockFake
import tallyvane.platform.kernel.TransactionRunnerFake
import kotlin.time.Instant
import kotlin.uuid.Uuid

private val APPLICATION: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000d1")
private val ADA: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000a1")
private val GRACE: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000a2")
private val VACANCY: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000b1")
private val AT: Instant = Instant.parse("2026-12-03T09:00:00Z")

private fun useCase(
    applications: JobApplicationRepositoryFake,
    transactions: TransactionRunnerFake,
): ShowJobApplicationDetailsUseCase = ShowJobApplicationDetailsUseCase.ShowJobApplicationDetails(
    applications,
    transactions,
    ClockFake(AT),
    SilentEmployerPolicy(),
)

class ShowJobApplicationDetailsSpec :
    StringSpec(
        {
            "the application is shown with its history, newest line first" {
                val applications = JobApplicationRepositoryFake()
                applications.save(
                    JobApplication.opened(
                        JobApplicationIdentity(APPLICATION, ADA, VACANCY),
                        JobApplicationChange(AT, Uuid.parse("00000000-0000-7000-8000-0000000000e1")),
                    ).movedTo(
                        JobApplicationStatus.Sent,
                        JobApplicationChange(AT, Uuid.parse("00000000-0000-7000-8000-0000000000e2")),
                    ),
                )

                val transactions = TransactionRunnerFake()

                val details = useCase(
                    applications,
                    transactions,
                ).show(ShowJobApplicationDetailsRequest(ADA, APPLICATION))
                    .shouldBeInstanceOf<ShowJobApplicationDetailsOutcome.Shown>().details

                details.summary.status shouldBe JobApplicationStatus.Sent
                details.history.map { it.kind } shouldBe listOf(
                    JobApplicationHistoryKind.StatusChanged,
                    JobApplicationHistoryKind.VacancyAdded,
                )
                transactions.endings.count { it == TransactionRunnerFake.Ending.Committed } shouldBe 0
            }

            "another account's application is refused as unknown, and is not changed" {
                val original = JobApplication.opened(
                    JobApplicationIdentity(APPLICATION, ADA, VACANCY),
                    JobApplicationChange(AT, Uuid.parse("00000000-0000-7000-8000-0000000000e1")),
                )
                val applications = JobApplicationRepositoryFake().also { it.save(original) }
                val transactions = TransactionRunnerFake()

                useCase(applications, transactions).show(ShowJobApplicationDetailsRequest(GRACE, APPLICATION)) shouldBe
                    ShowJobApplicationDetailsOutcome.Failed.UnknownApplication()

                applications.find(APPLICATION) shouldBe original
                transactions.endings.count { it == TransactionRunnerFake.Ending.Committed } shouldBe 0
            }

            "an application that is not kept is refused as unknown" {
                val transactions = TransactionRunnerFake()

                useCase(JobApplicationRepositoryFake(), transactions)
                    .show(ShowJobApplicationDetailsRequest(ADA, APPLICATION)) shouldBe
                    ShowJobApplicationDetailsOutcome.Failed.UnknownApplication()

                transactions.endings.count { it == TransactionRunnerFake.Ending.Committed } shouldBe 0
            }
        },
    )
