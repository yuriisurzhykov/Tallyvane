package tallyvane.resumecontacts.application

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import tallyvane.platform.kernel.TransactionRunnerFake
import tallyvane.resumecontacts.application.usecase.save.SaveResumeContactDetailsOutcome
import tallyvane.resumecontacts.application.usecase.save.SaveResumeContactDetailsRequest
import tallyvane.resumecontacts.application.usecase.save.SaveResumeContactDetailsUseCase
import tallyvane.resumecontacts.domain.details.ResumeContactDetails
import tallyvane.resumecontacts.domain.details.ResumeContactFields
import kotlin.uuid.Uuid

private val ADA: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000a1")
private val OTHER: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000a2")

private fun fields(name: String? = null, email: String? = null, address: String? = null) =
    ResumeContactFields(name, email, null, null, address, null, null)

class SaveResumeContactDetailsSpec :
    StringSpec(
        {
            "keeps the tidied details, answers them, and commits once" {
                val repository = ResumeContactDetailsRepositoryFake()
                val transactions = TransactionRunnerFake()
                val save = SaveResumeContactDetailsUseCase.SaveResumeContactDetails(repository, transactions)

                val outcome = save.save(
                    SaveResumeContactDetailsRequest(ADA, fields(name = "  Ada ", email = "ada@example.test")),
                )

                val expected = ResumeContactDetails.of(ADA, fields(name = "Ada", email = "ada@example.test"))
                outcome shouldBe SaveResumeContactDetailsOutcome.Saved(expected)
                repository.find(ADA) shouldBe expected
                transactions.endings.count { it == TransactionRunnerFake.Ending.Committed } shouldBe 1
            }

            "refuses an email without an at sign, names it, and opens no transaction" {
                val repository = ResumeContactDetailsRepositoryFake()
                val transactions = TransactionRunnerFake()
                val save = SaveResumeContactDetailsUseCase.SaveResumeContactDetails(repository, transactions)

                val outcome = save.save(SaveResumeContactDetailsRequest(ADA, fields(email = "nope")))

                val refused = outcome.shouldBeInstanceOf<SaveResumeContactDetailsOutcome.Failed.InvalidFields>()
                refused.violations.map { "${it.field}:${it.reason}" } shouldContainExactly listOf("email:not_an_email")
                repository.find(ADA) shouldBe null
                transactions.endings shouldBe emptyList()
            }

            "refuses an address of two hundred and one characters and names it" {
                val repository = ResumeContactDetailsRepositoryFake()
                val transactions = TransactionRunnerFake()
                val save = SaveResumeContactDetailsUseCase.SaveResumeContactDetails(repository, transactions)

                val outcome = save.save(SaveResumeContactDetailsRequest(ADA, fields(address = "x".repeat(201))))

                val refused = outcome.shouldBeInstanceOf<SaveResumeContactDetailsOutcome.Failed.InvalidFields>()
                refused.violations.map { "${it.field}:${it.reason}" } shouldContainExactly listOf("address:too_long")
                repository.find(ADA) shouldBe null
                transactions.endings shouldBe emptyList()
            }

            "neither sees nor changes the details of another account" {
                val repository = ResumeContactDetailsRepositoryFake()
                val transactions = TransactionRunnerFake()
                val save = SaveResumeContactDetailsUseCase.SaveResumeContactDetails(repository, transactions)
                val theirs = ResumeContactDetails.of(OTHER, fields(name = "Grace"))
                save.save(SaveResumeContactDetailsRequest(OTHER, fields(name = "Grace")))

                save.save(SaveResumeContactDetailsRequest(ADA, fields(email = "nope")))

                repository.find(OTHER) shouldBe theirs
                repository.find(ADA) shouldBe null
            }
        },
    )
