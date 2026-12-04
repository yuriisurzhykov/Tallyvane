package tallyvane.jobpreferences.application

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import tallyvane.jobpreferences.application.usecase.show.ShowJobSearchPreferencesOutcome
import tallyvane.jobpreferences.application.usecase.show.ShowJobSearchPreferencesRequest
import tallyvane.jobpreferences.application.usecase.show.ShowJobSearchPreferencesUseCase
import tallyvane.jobpreferences.domain.preferences.JobSearchPreferenceLists
import tallyvane.jobpreferences.domain.preferences.JobSearchPreferences
import tallyvane.platform.kernel.TransactionRunnerFake
import kotlin.uuid.Uuid

private val ADA: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000a1")
private val OTHER: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000a2")
private const val SALARY = 16_000_000L

class ShowJobSearchPreferencesSpec :
    StringSpec(
        {
            "shows empty preferences to an account that saved nothing, and commits nothing" {
                val repository = JobSearchPreferencesRepositoryFake()
                val transactions = TransactionRunnerFake()
                val show = ShowJobSearchPreferencesUseCase.ShowJobSearchPreferences(repository, transactions)

                val outcome = show.show(ShowJobSearchPreferencesRequest(ADA))

                outcome shouldBe ShowJobSearchPreferencesOutcome.Shown(
                    JobSearchPreferences.of(ADA, null, JobSearchPreferenceLists(emptyList(), emptyList())),
                )
                transactions.endings.count { it == TransactionRunnerFake.Ending.Committed } shouldBe 0
            }

            "shows what the account saved, in the order it was saved" {
                val repository = JobSearchPreferencesRepositoryFake()
                val transactions = TransactionRunnerFake()
                val saved = JobSearchPreferences.of(
                    ADA,
                    SALARY,
                    JobSearchPreferenceLists(
                        regions = listOf("Lisbon", "Berlin"),
                        positions = listOf("Android engineer"),
                    ),
                )
                repository.save(saved)
                val show = ShowJobSearchPreferencesUseCase.ShowJobSearchPreferences(repository, transactions)

                val outcome = show.show(ShowJobSearchPreferencesRequest(ADA))

                outcome shouldBe ShowJobSearchPreferencesOutcome.Shown(saved)
                transactions.endings.count { it == TransactionRunnerFake.Ending.Committed } shouldBe 0
            }

            "does not show the preferences of another account" {
                val repository = JobSearchPreferencesRepositoryFake()
                repository.save(
                    JobSearchPreferences.of(
                        OTHER,
                        SALARY,
                        JobSearchPreferenceLists(listOf("Lisbon"), emptyList()),
                    ),
                )
                val show = ShowJobSearchPreferencesUseCase.ShowJobSearchPreferences(
                    repository,
                    TransactionRunnerFake(),
                )

                val outcome = show.show(ShowJobSearchPreferencesRequest(ADA))

                outcome shouldBe ShowJobSearchPreferencesOutcome.Shown(
                    JobSearchPreferences.of(ADA, null, JobSearchPreferenceLists(emptyList(), emptyList())),
                )
            }
        },
    )
