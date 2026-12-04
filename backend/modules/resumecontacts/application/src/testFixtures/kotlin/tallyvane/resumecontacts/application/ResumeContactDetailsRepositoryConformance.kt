package tallyvane.resumecontacts.application

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import tallyvane.platform.kernel.TransactionRunner
import tallyvane.platform.kernel.Verdict
import tallyvane.resumecontacts.application.port.storage.ResumeContactDetailsRepository
import tallyvane.resumecontacts.domain.details.ResumeContactDetails
import tallyvane.resumecontacts.domain.details.ResumeContactFields
import kotlin.uuid.Uuid

private val ADA: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000a1")
private val OTHER: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000a2")

/**
 * What every implementation of [ResumeContactDetailsRepository] must do, whether it keeps rows in Postgres or in memory.
 */
abstract class ResumeContactDetailsRepositoryConformance : StringSpec() {
    protected abstract suspend fun fresh(): Subject

    interface Subject {
        val details: ResumeContactDetailsRepository
        val transactions: TransactionRunner
    }

    private suspend fun <T> Subject.inOwn(call: () -> T): T = transactions.inTransaction { Verdict.Commit(call()) }

    private fun fields(name: String? = null, email: String? = null, github: String? = null) =
        ResumeContactFields(name, email, null, null, null, github, null)

    init {
        "gives back what was saved" {
            val subject = fresh()
            val made = ResumeContactDetails.of(ADA, fields(name = "Ada", email = "ada@example.test", github = "ada"))

            subject.inOwn { subject.details.save(made) }

            subject.inOwn { subject.details.find(ADA) } shouldBe made
        }

        "keeps an absent field as absent" {
            val subject = fresh()
            val made = ResumeContactDetails.of(ADA, fields(name = "Ada"))

            subject.inOwn { subject.details.save(made) }

            subject.inOwn { subject.details.find(ADA) } shouldBe made
        }

        "replaces what was saved before for the same account" {
            val subject = fresh()
            val first = ResumeContactDetails.of(ADA, fields(name = "Ada", email = "ada@example.test"))
            val second = ResumeContactDetails.of(ADA, fields(github = "ada"))

            subject.inOwn { subject.details.save(first) }
            subject.inOwn { subject.details.save(second) }

            subject.inOwn { subject.details.find(ADA) } shouldBe second
        }

        "gives back a phone saved in the old form exactly as it was typed" {
            val subject = fresh()
            val oldForm = ResumeContactDetails.restore(
                ADA,
                ResumeContactFields(null, null, "(206) 555-0100", null, null, null, null),
            )

            subject.inOwn { subject.details.save(oldForm) }

            subject.inOwn { subject.details.find(ADA) } shouldBe oldForm
        }

        "finds nothing for an account that saved nothing" {
            val subject = fresh()

            subject.inOwn { subject.details.find(OTHER) } shouldBe null
        }

        "erases only the details of the account it is told" {
            val subject = fresh()
            val ours = ResumeContactDetails.of(ADA, fields(name = "Ada"))
            val theirs = ResumeContactDetails.of(OTHER, fields(name = "Grace"))

            subject.inOwn { subject.details.save(ours) }
            subject.inOwn { subject.details.save(theirs) }
            subject.inOwn { subject.details.eraseOf(ADA) }

            subject.inOwn { subject.details.find(ADA) } shouldBe null
            subject.inOwn { subject.details.find(OTHER) } shouldBe theirs
        }
    }
}
