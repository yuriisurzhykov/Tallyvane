package tallyvane.jobapplications.application.published

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import tallyvane.jobapplications.application.JobApplicationRepositoryFake
import tallyvane.jobapplications.domain.tracking.JobApplication
import tallyvane.jobapplications.domain.tracking.JobApplicationChange
import tallyvane.jobapplications.domain.tracking.JobApplicationIdentity
import tallyvane.jobapplications.domain.tracking.JobApplicationStatus
import tallyvane.jobapplications.domain.tracking.SilentEmployerPolicy
import tallyvane.platform.kernel.ClockFake
import kotlin.time.Instant
import kotlin.uuid.Uuid

private val ADA: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000a1")
private val GRACE: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000a2")
private val VACANCY: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000b1")
private val APPLICATION: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000d1")
private val NOW: Instant = Instant.parse("2026-12-03T09:00:00Z")

private fun adasApplication(): JobApplication = JobApplication.opened(
    JobApplicationIdentity(APPLICATION, ADA, VACANCY),
    JobApplicationChange(NOW, Uuid.parse("00000000-0000-7000-8000-0000000000e1")),
)

private fun query(applications: JobApplicationRepositoryFake) =
    PublishedJobApplicationQuery(applications, ClockFake(NOW), SilentEmployerPolicy())

class PublishedJobApplicationQuerySpec :
    StringSpec(
        {
            "the application of a vacancy is shown to its own account" {
                val applications = JobApplicationRepositoryFake().also { it.save(adasApplication()) }

                val view = query(applications).applicationOfVacancy(ADA, VACANCY)

                view?.id shouldBe APPLICATION
                view?.status shouldBe JobApplicationStatus.NotSent.key
            }

            "another account does not see the application of a vacancy, and the application is not changed" {
                val original = adasApplication()
                val applications = JobApplicationRepositoryFake().also { it.save(original) }

                query(applications).applicationOfVacancy(GRACE, VACANCY) shouldBe null
                applications.find(APPLICATION) shouldBe original
            }

            "an application is found by its id for its own account only" {
                val original = adasApplication()
                val applications = JobApplicationRepositoryFake().also { it.save(original) }

                query(applications).find(ADA, APPLICATION)?.id shouldBe APPLICATION
                query(applications).find(GRACE, APPLICATION) shouldBe null
                applications.find(APPLICATION) shouldBe original
            }

            "the applications of an account are listed, and not those of another account" {
                val applications = JobApplicationRepositoryFake().also { it.save(adasApplication()) }

                query(applications).applicationsOf(ADA).map { it.id } shouldBe listOf(APPLICATION)
                query(applications).applicationsOf(GRACE) shouldBe emptyList()
            }
        },
    )
