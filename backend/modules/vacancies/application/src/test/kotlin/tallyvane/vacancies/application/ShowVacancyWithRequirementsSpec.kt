package tallyvane.vacancies.application

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import tallyvane.platform.kernel.TransactionRunnerFake
import tallyvane.vacancies.application.usecase.show.ShowVacancyWithRequirementsOutcome
import tallyvane.vacancies.application.usecase.show.ShowVacancyWithRequirementsRequest
import tallyvane.vacancies.application.usecase.show.ShowVacancyWithRequirementsUseCase
import tallyvane.vacancies.domain.vacancy.Vacancy
import kotlin.time.Instant
import kotlin.uuid.Uuid

private val VACANCY: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000b1")
private val ADA: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000a1")
private val GRACE: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000a2")
private val AT: Instant = Instant.parse("2026-12-03T09:00:00Z")
private const val TEXT = "Backend engineer. We use Kotlin daily."

class ShowVacancyWithRequirementsSpec :
    StringSpec(
        {
            "shows a saved vacancy of the account, and writes nothing" {
                val vacancies = VacancyRepositoryFake()
                vacancies.save(Vacancy.saved(VACANCY, ADA, TEXT, null, AT))
                val transactions = TransactionRunnerFake()

                val shown = ShowVacancyWithRequirementsUseCase.ShowVacancyWithRequirements(vacancies, transactions)
                    .show(ShowVacancyWithRequirementsRequest(ADA, VACANCY))

                shown.shouldBeInstanceOf<ShowVacancyWithRequirementsOutcome.Shown>().vacancy.text shouldBe TEXT
                transactions.endings.count { it == TransactionRunnerFake.Ending.Committed } shouldBe 0
            }

            "refuses a vacancy of another account as unknown, and shows nothing of it" {
                val vacancies = VacancyRepositoryFake()
                vacancies.save(Vacancy.saved(VACANCY, ADA, TEXT, null, AT))

                val outcome = ShowVacancyWithRequirementsUseCase.ShowVacancyWithRequirements(
                    vacancies,
                    TransactionRunnerFake(),
                ).show(ShowVacancyWithRequirementsRequest(GRACE, VACANCY))

                outcome shouldBe ShowVacancyWithRequirementsOutcome.Failed.UnknownVacancy()
            }

            "refuses a missing vacancy as unknown" {
                val outcome = ShowVacancyWithRequirementsUseCase.ShowVacancyWithRequirements(
                    VacancyRepositoryFake(),
                    TransactionRunnerFake(),
                ).show(ShowVacancyWithRequirementsRequest(ADA, VACANCY))

                outcome shouldBe ShowVacancyWithRequirementsOutcome.Failed.UnknownVacancy()
            }
        },
    )
