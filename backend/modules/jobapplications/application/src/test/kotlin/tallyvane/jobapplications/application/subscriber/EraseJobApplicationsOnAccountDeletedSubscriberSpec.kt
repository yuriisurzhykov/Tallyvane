package tallyvane.jobapplications.application.subscriber

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.collections.shouldBeEmpty
import tallyvane.identity.contract.AccountDeleted
import tallyvane.identity.contract.AccountId
import tallyvane.jobapplications.application.JobApplicationRepositoryFake
import tallyvane.jobapplications.domain.tracking.JobApplication
import tallyvane.jobapplications.domain.tracking.JobApplicationChange
import tallyvane.jobapplications.domain.tracking.JobApplicationIdentity
import kotlin.time.Instant
import kotlin.uuid.Uuid

private val APPLICATION: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000d1")
private val ADA: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000a1")
private val VACANCY: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000b1")
private val AT: Instant = Instant.parse("2026-12-03T09:00:00Z")

class EraseJobApplicationsOnAccountDeletedSubscriberSpec :
    StringSpec(
        {
            "forgets the applications of the deleted account" {
                val applications = JobApplicationRepositoryFake()
                applications.save(
                    JobApplication.opened(
                        JobApplicationIdentity(APPLICATION, ADA, VACANCY),
                        JobApplicationChange(AT, Uuid.parse("00000000-0000-7000-8000-0000000000e1")),
                    ),
                )

                EraseJobApplicationsOnAccountDeletedSubscriber(applications).on(AccountDeleted(AccountId(ADA), AT))

                applications.ofAccount(ADA, null).shouldBeEmpty()
            }
        },
    )
