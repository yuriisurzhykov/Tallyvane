package tallyvane.jobapplications.domain.tracking

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.hours
import kotlin.time.Instant

private val SENT_AT: Instant = Instant.parse("2026-12-01T09:00:00Z")

class SilentEmployerPolicySpec :
    StringSpec(
        {
            "a sent application is not silent one hour before fourteen days have passed" {
                val policy = SilentEmployerPolicy()

                policy.isSilent(JobApplicationStatus.Sent, SENT_AT, SENT_AT + 14.days - 1.hours) shouldBe false
            }

            "a sent application is silent exactly fourteen days after it changed" {
                val policy = SilentEmployerPolicy()

                policy.isSilent(JobApplicationStatus.Sent, SENT_AT, SENT_AT + 14.days) shouldBe true
            }

            "a silent status set by hand is never rolled back to sent" {
                val policy = SilentEmployerPolicy()

                policy.isSilent(JobApplicationStatus.Silent, SENT_AT, SENT_AT + 30.days) shouldBe false
            }

            "other statuses never count as silent by time" {
                val policy = SilentEmployerPolicy()

                policy.isSilent(JobApplicationStatus.NotSent, SENT_AT, SENT_AT + 30.days) shouldBe false
            }
        },
    )
