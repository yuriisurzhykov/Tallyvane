package tallyvane.jobapplications.application.published

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import tallyvane.jobapplications.application.JobApplicationRepositoryFake
import tallyvane.jobapplications.application.model.JobApplicationReading
import tallyvane.jobapplications.domain.tracking.JobApplication
import tallyvane.jobapplications.domain.tracking.JobApplicationChange
import tallyvane.jobapplications.domain.tracking.JobApplicationIdentity
import tallyvane.jobapplications.domain.tracking.JobApplicationStatus
import tallyvane.platform.kernel.IdGeneratorFake
import kotlin.time.Instant
import kotlin.uuid.Uuid

private val ADA: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000a1")
private val GRACE: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000a2")
private val VACANCY: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000b1")
private val APPLICATION: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000d1")
private val GRACE_APPLICATION: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000d2")
private val NOW: Instant = Instant.parse("2026-12-03T09:00:00Z")
private val LATER: Instant = Instant.parse("2026-12-04T09:00:00Z")

private fun opened(id: Uuid, account: Uuid): JobApplication = JobApplication.opened(
    JobApplicationIdentity(id, account, VACANCY),
    JobApplicationChange(NOW, Uuid.parse("00000000-0000-7000-8000-0000000000e1")),
)

private fun hasResume(applications: JobApplicationRepositoryFake, id: Uuid): Boolean {
    val application = applications.find(id) ?: error("the application is not kept")
    return JobApplicationReading.of(application).summary(application.status()).hasResume
}

class PublishedResumeBuiltHistoryCommandSpec :
    StringSpec(
        {
            "a built résumé is written into the application of the vacancy of its own account" {
                val applications = JobApplicationRepositoryFake().also { it.save(opened(APPLICATION, ADA)) }

                PublishedResumeBuiltHistoryCommand(applications, IdGeneratorFake())
                    .recordResumeBuilt(ADA, VACANCY, LATER)

                hasResume(applications, APPLICATION) shouldBe true
                applications.find(APPLICATION)?.status() shouldBe JobApplicationStatus.NotSent
            }

            "a vacancy the account has no application for changes nothing" {
                val applications = JobApplicationRepositoryFake()

                PublishedResumeBuiltHistoryCommand(applications, IdGeneratorFake())
                    .recordResumeBuilt(ADA, VACANCY, LATER)

                applications.ofAccount(ADA, null) shouldBe emptyList()
            }

            "another account's application of the same vacancy is not visible and not changed" {
                val original = opened(GRACE_APPLICATION, GRACE)
                val applications = JobApplicationRepositoryFake().also { it.save(original) }

                PublishedResumeBuiltHistoryCommand(applications, IdGeneratorFake())
                    .recordResumeBuilt(ADA, VACANCY, LATER)

                applications.find(GRACE_APPLICATION) shouldBe original
                hasResume(applications, GRACE_APPLICATION) shouldBe false
            }
        },
    )
