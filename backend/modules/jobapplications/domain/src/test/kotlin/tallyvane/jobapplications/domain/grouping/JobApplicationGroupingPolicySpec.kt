package tallyvane.jobapplications.domain.grouping

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import tallyvane.jobapplications.domain.tracking.JobApplication
import tallyvane.jobapplications.domain.tracking.JobApplicationChange
import tallyvane.jobapplications.domain.tracking.JobApplicationIdentity
import tallyvane.jobapplications.domain.tracking.JobApplicationStatus
import kotlin.time.Instant
import kotlin.uuid.Uuid

private val ADA: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000a1")
private val VACANCY: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000b1")
private val EARLY: Instant = Instant.parse("2026-12-01T09:00:00Z")
private val LATE: Instant = Instant.parse("2026-12-02T09:00:00Z")

private fun applicationAt(number: Int, at: Instant): JobApplication = JobApplication.opened(
    JobApplicationIdentity(Uuid.parse("00000000-0000-7000-8000-00000000000$number"), ADA, VACANCY),
    JobApplicationChange(at, Uuid.parse("00000000-0000-7000-8000-00000000010$number")),
)

class JobApplicationGroupingPolicySpec :
    StringSpec(
        {
            "a sent application waits for a reply, a rejected one is closed, and the rest need action" {
                val policy = JobApplicationGroupingPolicy()

                policy.groupOf(JobApplicationStatus.Sent) shouldBe JobApplicationActionGroup.AwaitingReply
                policy.groupOf(JobApplicationStatus.Rejected) shouldBe JobApplicationActionGroup.Closed
                policy.groupOf(JobApplicationStatus.NotSent) shouldBe JobApplicationActionGroup.NeedsAction
                policy.groupOf(JobApplicationStatus.Silent) shouldBe JobApplicationActionGroup.NeedsAction
            }

            "inside needs action an interview comes first, then an offer, then silence, then not sent" {
                val policy = JobApplicationGroupingPolicy()
                val notSent = applicationAt(1, LATE)
                val silent = applicationAt(2, EARLY)
                val offer = applicationAt(3, EARLY)
                val interview = applicationAt(4, EARLY)

                val ordered = policy.ordered(
                    listOf(
                        ShownJobApplication(notSent, JobApplicationStatus.NotSent),
                        ShownJobApplication(silent, JobApplicationStatus.Silent),
                        ShownJobApplication(offer, JobApplicationStatus.Offer),
                        ShownJobApplication(interview, JobApplicationStatus.Interview),
                    ),
                )

                ordered.map { it.application } shouldBe listOf(interview, offer, silent, notSent)
            }

            "inside another group the most recent change comes first" {
                val policy = JobApplicationGroupingPolicy()
                val older = applicationAt(5, EARLY)
                val newer = applicationAt(6, LATE)

                val ordered = policy.ordered(
                    listOf(
                        ShownJobApplication(older, JobApplicationStatus.Rejected),
                        ShownJobApplication(newer, JobApplicationStatus.Rejected),
                    ),
                )

                ordered.map { it.application } shouldBe listOf(newer, older)
            }
        },
    )
