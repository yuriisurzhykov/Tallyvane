package tallyvane.resumecontacts.application

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import tallyvane.platform.kernel.TransactionRunnerFake
import tallyvane.resumecontacts.application.PhoneNumberReaderFake
import tallyvane.resumecontacts.application.model.PhoneNumberReading
import tallyvane.resumecontacts.application.usecase.save.SaveResumeContactDetailsOutcome
import tallyvane.resumecontacts.application.usecase.save.SaveResumeContactDetailsRequest
import tallyvane.resumecontacts.application.usecase.save.SaveResumeContactDetailsUseCase
import tallyvane.resumecontacts.domain.details.ResumeContactDetails
import tallyvane.resumecontacts.domain.details.ResumeContactFields
import kotlin.uuid.Uuid

private val ADA: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000a1")
private val OTHER: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000a2")

private val PHONES: Map<String, PhoneNumberReading> = mapOf(
    "(206) 555-0100" to PhoneNumberReading.Read("+12065550100"),
    "+44 20 7946 0958" to PhoneNumberReading.Read("+442079460958"),
)

private fun fields(name: String? = null, email: String? = null, phone: String? = null, address: String? = null) =
    ResumeContactFields(name, email, phone, null, address, null, null)

class SaveResumeContactDetailsSpec :
    StringSpec(
        {
            "keeps the tidied details, answers them, and commits once" {
                val repository = ResumeContactDetailsRepositoryFake()
                val transactions = TransactionRunnerFake()
                val save = SaveResumeContactDetailsUseCase.SaveResumeContactDetails(
                    repository,
                    transactions,
                    PhoneNumberReaderFake(PHONES),
                )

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
                val save = SaveResumeContactDetailsUseCase.SaveResumeContactDetails(
                    repository,
                    transactions,
                    PhoneNumberReaderFake(PHONES),
                )

                val outcome = save.save(SaveResumeContactDetailsRequest(ADA, fields(email = "nope")))

                val refused = outcome.shouldBeInstanceOf<SaveResumeContactDetailsOutcome.Failed.InvalidFields>()
                refused.violations.map { "${it.field}:${it.reason}" } shouldContainExactly listOf("email:not_an_email")
                repository.find(ADA) shouldBe null
                transactions.endings shouldBe emptyList()
            }

            "refuses an address of two hundred and one characters and names it" {
                val repository = ResumeContactDetailsRepositoryFake()
                val transactions = TransactionRunnerFake()
                val save = SaveResumeContactDetailsUseCase.SaveResumeContactDetails(
                    repository,
                    transactions,
                    PhoneNumberReaderFake(PHONES),
                )

                val outcome = save.save(SaveResumeContactDetailsRequest(ADA, fields(address = "x".repeat(201))))

                val refused = outcome.shouldBeInstanceOf<SaveResumeContactDetailsOutcome.Failed.InvalidFields>()
                refused.violations.map { "${it.field}:${it.reason}" } shouldContainExactly listOf("address:too_long")
                repository.find(ADA) shouldBe null
                transactions.endings shouldBe emptyList()
            }

            "neither sees nor changes the details of another account" {
                val repository = ResumeContactDetailsRepositoryFake()
                val transactions = TransactionRunnerFake()
                val save = SaveResumeContactDetailsUseCase.SaveResumeContactDetails(
                    repository,
                    transactions,
                    PhoneNumberReaderFake(PHONES),
                )
                val theirs = ResumeContactDetails.of(OTHER, fields(name = "Grace"))
                save.save(SaveResumeContactDetailsRequest(OTHER, fields(name = "Grace")))

                save.save(SaveResumeContactDetailsRequest(ADA, fields(email = "nope")))

                repository.find(OTHER) shouldBe theirs
                repository.find(ADA) shouldBe null
            }

            "keeps a readable phone number in E.164 and reads it in the default region" {
                val repository = ResumeContactDetailsRepositoryFake()
                val transactions = TransactionRunnerFake()
                val phones = PhoneNumberReaderFake(PHONES)
                val save = SaveResumeContactDetailsUseCase.SaveResumeContactDetails(repository, transactions, phones)

                val outcome = save.save(SaveResumeContactDetailsRequest(ADA, fields(phone = "(206) 555-0100")))

                outcome shouldBe SaveResumeContactDetailsOutcome.Saved(
                    ResumeContactDetails.of(ADA, fields(phone = "+12065550100")),
                )
                repository.find(ADA) shouldBe ResumeContactDetails.of(ADA, fields(phone = "+12065550100"))
                phones.askedWith() shouldContainExactly listOf("(206) 555-0100" to "US")
                transactions.endings.count { it == TransactionRunnerFake.Ending.Committed } shouldBe 1
            }

            "keeps a valid number of another country in its own E.164" {
                val repository = ResumeContactDetailsRepositoryFake()
                val save = SaveResumeContactDetailsUseCase.SaveResumeContactDetails(
                    repository,
                    TransactionRunnerFake(),
                    PhoneNumberReaderFake(PHONES),
                )

                save.save(SaveResumeContactDetailsRequest(ADA, fields(phone = "+44 20 7946 0958")))

                repository.find(ADA) shouldBe ResumeContactDetails.of(ADA, fields(phone = "+442079460958"))
            }

            "refuses an unreadable phone number, names it, and opens no transaction" {
                val repository = ResumeContactDetailsRepositoryFake()
                val transactions = TransactionRunnerFake()
                val save = SaveResumeContactDetailsUseCase.SaveResumeContactDetails(
                    repository,
                    transactions,
                    PhoneNumberReaderFake(),
                )

                val outcome = save.save(SaveResumeContactDetailsRequest(ADA, fields(phone = "not a phone")))

                val refused = outcome.shouldBeInstanceOf<SaveResumeContactDetailsOutcome.Failed.InvalidFields>()
                refused.violations.map { "${it.field}:${it.reason}" } shouldContainExactly
                    listOf("phone:cannot_be_read")
                repository.find(ADA) shouldBe null
                transactions.endings shouldBe emptyList()
            }

            "refuses a phone number with an extension, because it would lose the extension" {
                val repository = ResumeContactDetailsRepositoryFake()
                val transactions = TransactionRunnerFake()
                val save = SaveResumeContactDetailsUseCase.SaveResumeContactDetails(
                    repository,
                    transactions,
                    PhoneNumberReaderFake(),
                )

                val outcome = save.save(SaveResumeContactDetailsRequest(ADA, fields(phone = "206 555 0100 ext. 12")))

                val refused = outcome.shouldBeInstanceOf<SaveResumeContactDetailsOutcome.Failed.InvalidFields>()
                refused.violations.map { "${it.field}:${it.reason}" } shouldContainExactly
                    listOf("phone:cannot_be_read")
                repository.find(ADA) shouldBe null
                transactions.endings shouldBe emptyList()
            }

            "names both the email and the phone when both are wrong, and keeps nothing" {
                val repository = ResumeContactDetailsRepositoryFake()
                val save = SaveResumeContactDetailsUseCase.SaveResumeContactDetails(
                    repository,
                    TransactionRunnerFake(),
                    PhoneNumberReaderFake(),
                )

                val outcome = save.save(SaveResumeContactDetailsRequest(ADA, fields(email = "nope", phone = "x")))

                val refused = outcome.shouldBeInstanceOf<SaveResumeContactDetailsOutcome.Failed.InvalidFields>()
                refused.violations.map { "${it.field}:${it.reason}" } shouldContainExactly
                    listOf("email:not_an_email", "phone:cannot_be_read")
                repository.find(ADA) shouldBe null
            }

            "keeps a blank phone as no phone and does not ask the reader" {
                val repository = ResumeContactDetailsRepositoryFake()
                val phones = PhoneNumberReaderFake()
                val save = SaveResumeContactDetailsUseCase.SaveResumeContactDetails(
                    repository,
                    TransactionRunnerFake(),
                    phones,
                )

                val outcome = save.save(SaveResumeContactDetailsRequest(ADA, fields(name = "Ada", phone = "   ")))

                outcome shouldBe
                    SaveResumeContactDetailsOutcome.Saved(ResumeContactDetails.of(ADA, fields(name = "Ada")))
                phones.askedWith() shouldBe emptyList()
            }
        },
    )
