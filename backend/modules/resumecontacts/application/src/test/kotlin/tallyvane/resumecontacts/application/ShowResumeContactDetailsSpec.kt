package tallyvane.resumecontacts.application

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import tallyvane.platform.kernel.TransactionRunnerFake
import tallyvane.resumecontacts.application.usecase.show.ShowResumeContactDetailsOutcome
import tallyvane.resumecontacts.application.usecase.show.ShowResumeContactDetailsRequest
import tallyvane.resumecontacts.application.usecase.show.ShowResumeContactDetailsUseCase
import tallyvane.resumecontacts.domain.details.ResumeContactDetails
import tallyvane.resumecontacts.domain.details.ResumeContactFields
import kotlin.uuid.Uuid

private val ADA: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000a1")
private val OTHER: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000a2")

private fun empty(account: Uuid) =
    ResumeContactDetails.of(account, ResumeContactFields(null, null, null, null, null, null, null))

class ShowResumeContactDetailsSpec :
    StringSpec(
        {
            "shows empty details to an account that saved nothing, and commits once" {
                val transactions = TransactionRunnerFake()
                val show = ShowResumeContactDetailsUseCase.ShowResumeContactDetails(
                    ResumeContactDetailsRepositoryFake(),
                    transactions,
                )

                val outcome = show.show(ShowResumeContactDetailsRequest(ADA))

                outcome shouldBe ShowResumeContactDetailsOutcome.Shown(empty(ADA))
                transactions.endings.count { it == TransactionRunnerFake.Ending.Committed } shouldBe 1
            }

            "shows what the account saved" {
                val repository = ResumeContactDetailsRepositoryFake()
                val saved = ResumeContactDetails.of(
                    ADA,
                    ResumeContactFields("Ada", "ada@example.test", null, "Berlin", null, "ada", null),
                )
                repository.save(saved)
                val show = ShowResumeContactDetailsUseCase.ShowResumeContactDetails(repository, TransactionRunnerFake())

                show.show(ShowResumeContactDetailsRequest(ADA)) shouldBe ShowResumeContactDetailsOutcome.Shown(saved)
            }

            "does not show the details of another account" {
                val repository = ResumeContactDetailsRepositoryFake()
                repository.save(
                    ResumeContactDetails.of(OTHER, ResumeContactFields("Grace", null, null, null, null, null, null)),
                )
                val show = ShowResumeContactDetailsUseCase.ShowResumeContactDetails(repository, TransactionRunnerFake())

                show.show(ShowResumeContactDetailsRequest(ADA)) shouldBe
                    ShowResumeContactDetailsOutcome.Shown(empty(ADA))
            }

            "shows a phone saved before the reader existed exactly as it was typed" {
                val repository = ResumeContactDetailsRepositoryFake()
                val oldForm = ResumeContactDetails.restore(
                    ADA,
                    ResumeContactFields(null, null, "(206) 555-0100", null, null, null, null),
                )
                repository.save(oldForm)
                val show = ShowResumeContactDetailsUseCase.ShowResumeContactDetails(repository, TransactionRunnerFake())

                show.show(ShowResumeContactDetailsRequest(ADA)) shouldBe ShowResumeContactDetailsOutcome.Shown(oldForm)
            }
        },
    )
