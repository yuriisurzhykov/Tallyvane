package tallyvane.jobapplications.application.usecase

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import tallyvane.jobapplications.application.JobApplicationRepositoryFake
import tallyvane.jobapplications.application.usecase.company.ChangeJobApplicationCompanyOutcome
import tallyvane.jobapplications.application.usecase.company.ChangeJobApplicationCompanyRequest
import tallyvane.jobapplications.application.usecase.company.ChangeJobApplicationCompanyUseCase
import tallyvane.jobapplications.domain.tracking.JobApplication
import tallyvane.jobapplications.domain.tracking.JobApplicationChange
import tallyvane.jobapplications.domain.tracking.JobApplicationIdentity
import tallyvane.jobapplications.domain.tracking.SilentEmployerPolicy
import tallyvane.platform.kernel.ClockFake
import tallyvane.platform.kernel.TransactionRunnerFake
import kotlin.time.Instant
import kotlin.uuid.Uuid

private val APPLICATION: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000d1")
private val OTHER_APPLICATION: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000d3")
private val ADA: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000a1")
private val GRACE: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000a2")
private val VACANCY: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000b1")
private val NOW: Instant = Instant.parse("2026-12-03T09:00:00Z")

private fun stored(): JobApplication = JobApplication.opened(
    JobApplicationIdentity(APPLICATION, ADA, VACANCY),
    JobApplicationChange(NOW, Uuid.parse("00000000-0000-7000-8000-0000000000e1")),
)

private fun useCase(
    applications: JobApplicationRepositoryFake,
    transactions: TransactionRunnerFake,
): ChangeJobApplicationCompanyUseCase = ChangeJobApplicationCompanyUseCase.ChangeJobApplicationCompany(
    applications,
    transactions,
    ClockFake(NOW),
    SilentEmployerPolicy(),
)

private fun TransactionRunnerFake.commits(): Int = endings.count { it == TransactionRunnerFake.Ending.Committed }

class ChangeJobApplicationCompanySpec :
    StringSpec(
        {
            "the typed company is trimmed and shown, the vacancy's company is not overwritten, and one commit is made" {
                val original = stored().employerKnown("Acme", null)
                val applications = JobApplicationRepositoryFake().also { it.save(original) }
                val transactions = TransactionRunnerFake()

                val outcome = useCase(applications, transactions)
                    .change(ChangeJobApplicationCompanyRequest(ADA, APPLICATION, "  Beta  "))

                outcome.shouldBeInstanceOf<ChangeJobApplicationCompanyOutcome.Changed>()
                    .details.summary.company shouldBe "Beta"
                applications.find(APPLICATION) shouldBe original.companyEntered("Beta")
                transactions.commits() shouldBe 1
            }

            "a blank company removes the typed one, and the vacancy's company shows again" {
                val applications = JobApplicationRepositoryFake().also { it.save(stored().employerKnown("Acme", null)) }
                useCase(applications, TransactionRunnerFake())
                    .change(ChangeJobApplicationCompanyRequest(ADA, APPLICATION, "Beta"))

                val outcome = useCase(applications, TransactionRunnerFake())
                    .change(ChangeJobApplicationCompanyRequest(ADA, APPLICATION, "   "))

                outcome.shouldBeInstanceOf<ChangeJobApplicationCompanyOutcome.Changed>()
                    .details.summary.company shouldBe "Acme"
            }

            "a company longer than two hundred characters is refused, nothing is committed, and nothing changes" {
                val original = stored()
                val applications = JobApplicationRepositoryFake().also { it.save(original) }
                val transactions = TransactionRunnerFake()

                useCase(applications, transactions)
                    .change(ChangeJobApplicationCompanyRequest(ADA, APPLICATION, "x".repeat(201))) shouldBe
                    ChangeJobApplicationCompanyOutcome.Failed.TooLongCompanyName()

                transactions.commits() shouldBe 0
                applications.find(APPLICATION) shouldBe original
            }

            "another account's application is not visible, nothing is committed, and nothing changes" {
                val original = stored()
                val applications = JobApplicationRepositoryFake().also { it.save(original) }
                val transactions = TransactionRunnerFake()

                useCase(applications, transactions)
                    .change(ChangeJobApplicationCompanyRequest(GRACE, APPLICATION, "Beta")) shouldBe
                    ChangeJobApplicationCompanyOutcome.Failed.UnknownApplication()

                transactions.commits() shouldBe 0
                applications.find(APPLICATION) shouldBe original
            }

            "an application that is not kept is refused as unknown, and nothing is committed" {
                val applications = JobApplicationRepositoryFake().also { it.save(stored()) }
                val transactions = TransactionRunnerFake()

                useCase(applications, transactions)
                    .change(ChangeJobApplicationCompanyRequest(ADA, OTHER_APPLICATION, "Beta")) shouldBe
                    ChangeJobApplicationCompanyOutcome.Failed.UnknownApplication()

                transactions.commits() shouldBe 0
            }
        },
    )
