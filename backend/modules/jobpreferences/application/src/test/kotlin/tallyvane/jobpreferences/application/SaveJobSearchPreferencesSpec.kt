package tallyvane.jobpreferences.application

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import tallyvane.jobpreferences.application.usecase.save.SaveJobSearchPreferencesOutcome
import tallyvane.jobpreferences.application.usecase.save.SaveJobSearchPreferencesRequest
import tallyvane.jobpreferences.application.usecase.save.SaveJobSearchPreferencesUseCase
import tallyvane.jobpreferences.domain.preferences.JobSearchPreferenceLists
import tallyvane.jobpreferences.domain.preferences.JobSearchPreferences
import tallyvane.platform.kernel.TransactionRunnerFake
import kotlin.uuid.Uuid

private val ADA: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000a1")
private val OTHER: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000a2")
private const val SALARY = 16_000_000L
private const val MAX_SALARY = 1_000_000_000L
private const val ABOVE_MAX_SALARY = 1_000_000_001L
private const val TOO_LONG_LENGTH = 101
private const val LONGEST_LENGTH = 100

class SaveJobSearchPreferencesSpec :
    StringSpec(
        {
            // Runs a save that must be refused, checks that nothing was kept and the transaction rolled back, and
            // answers the violated fields as `field:reason`.
            val refusedWith: suspend (Long?, JobSearchPreferenceLists) -> List<String> = { salary, lists ->
                val repository = JobSearchPreferencesRepositoryFake()
                val transactions = TransactionRunnerFake()
                val save = SaveJobSearchPreferencesUseCase.SaveJobSearchPreferences(repository, transactions)

                val outcome = save.save(SaveJobSearchPreferencesRequest(ADA, salary, lists))

                val refused = outcome.shouldBeInstanceOf<SaveJobSearchPreferencesOutcome.Failed.InvalidFields>()
                repository.find(ADA) shouldBe null
                transactions.endings shouldBe listOf(TransactionRunnerFake.Ending.RolledBack)
                refused.violations.map { "${it.field}:${it.reason}" }
            }

            "keeps the tidied preferences, answers them, and commits once" {
                val repository = JobSearchPreferencesRepositoryFake()
                val transactions = TransactionRunnerFake()
                val save = SaveJobSearchPreferencesUseCase.SaveJobSearchPreferences(repository, transactions)

                val outcome = save.save(
                    SaveJobSearchPreferencesRequest(
                        ADA,
                        SALARY,
                        JobSearchPreferenceLists(
                            regions = listOf("  Berlin ", "", "berlin", "Lisbon"),
                            positions = listOf("Android engineer"),
                        ),
                    ),
                )

                val expected = JobSearchPreferences.of(
                    ADA,
                    SALARY,
                    JobSearchPreferenceLists(listOf("Berlin", "Lisbon"), listOf("Android engineer")),
                )
                outcome shouldBe SaveJobSearchPreferencesOutcome.Saved(expected)
                repository.find(ADA) shouldBe expected
                transactions.endings.count { it == TransactionRunnerFake.Ending.Committed } shouldBe 1
            }

            "accepts the largest salary and an absent one" {
                val save = SaveJobSearchPreferencesUseCase.SaveJobSearchPreferences(
                    JobSearchPreferencesRepositoryFake(),
                    TransactionRunnerFake(),
                )
                val empty = JobSearchPreferenceLists(emptyList(), emptyList())

                save.save(SaveJobSearchPreferencesRequest(ADA, MAX_SALARY, empty)) shouldBe
                    SaveJobSearchPreferencesOutcome.Saved(JobSearchPreferences.of(ADA, MAX_SALARY, empty))
                save.save(SaveJobSearchPreferencesRequest(ADA, null, empty)) shouldBe
                    SaveJobSearchPreferencesOutcome.Saved(JobSearchPreferences.of(ADA, null, empty))
            }

            "accepts a position of one hundred characters" {
                val save = SaveJobSearchPreferencesUseCase.SaveJobSearchPreferences(
                    JobSearchPreferencesRepositoryFake(),
                    TransactionRunnerFake(),
                )
                val longest = JobSearchPreferenceLists(emptyList(), listOf("x".repeat(LONGEST_LENGTH)))

                val outcome = save.save(SaveJobSearchPreferencesRequest(ADA, SALARY, longest))

                outcome.shouldBeInstanceOf<SaveJobSearchPreferencesOutcome.Saved>()
            }

            "refuses a salary of zero and names it" {
                refusedWith(0L, JobSearchPreferenceLists(emptyList(), emptyList())) shouldContainExactly
                    listOf("salary_from_cents:out_of_range")
            }

            "refuses a salary above the largest one and names it" {
                refusedWith(ABOVE_MAX_SALARY, JobSearchPreferenceLists(emptyList(), emptyList())) shouldContainExactly
                    listOf("salary_from_cents:out_of_range")
            }

            "refuses twenty-one regions and names the field" {
                refusedWith(
                    SALARY,
                    JobSearchPreferenceLists((1..21).map { "region $it" }, emptyList()),
                ) shouldContainExactly listOf("regions:too_many")
            }

            "refuses a region of one hundred and one characters and names the field" {
                refusedWith(
                    SALARY,
                    JobSearchPreferenceLists(listOf("x".repeat(TOO_LONG_LENGTH)), emptyList()),
                ) shouldContainExactly listOf("regions:too_long")
            }

            "refuses a position of one hundred and one characters and names the field" {
                refusedWith(
                    SALARY,
                    JobSearchPreferenceLists(emptyList(), listOf("x".repeat(TOO_LONG_LENGTH))),
                ) shouldContainExactly listOf("positions:too_long")
            }

            "keeps the earlier preferences when a later save is refused" {
                val repository = JobSearchPreferencesRepositoryFake()
                val transactions = TransactionRunnerFake()
                val save = SaveJobSearchPreferencesUseCase.SaveJobSearchPreferences(repository, transactions)
                val earlier = JobSearchPreferences.of(
                    ADA,
                    SALARY,
                    JobSearchPreferenceLists(listOf("Berlin"), emptyList()),
                )
                save.save(
                    SaveJobSearchPreferencesRequest(
                        ADA,
                        SALARY,
                        JobSearchPreferenceLists(listOf("Berlin"), emptyList()),
                    ),
                )

                save.save(
                    SaveJobSearchPreferencesRequest(ADA, 0L, JobSearchPreferenceLists(listOf("Lisbon"), emptyList())),
                )

                repository.find(ADA) shouldBe earlier
                transactions.endings.last() shouldBe TransactionRunnerFake.Ending.RolledBack
            }

            "neither sees nor changes the preferences of another account" {
                val repository = JobSearchPreferencesRepositoryFake()
                val transactions = TransactionRunnerFake()
                val save = SaveJobSearchPreferencesUseCase.SaveJobSearchPreferences(repository, transactions)
                val theirs = JobSearchPreferences.of(
                    OTHER,
                    SALARY,
                    JobSearchPreferenceLists(listOf("Lisbon"), emptyList()),
                )
                val ours = JobSearchPreferences.of(ADA, SALARY, JobSearchPreferenceLists(listOf("Berlin"), emptyList()))
                save.save(
                    SaveJobSearchPreferencesRequest(
                        OTHER,
                        SALARY,
                        JobSearchPreferenceLists(listOf("Lisbon"), emptyList()),
                    ),
                )

                save.save(SaveJobSearchPreferencesRequest(ADA, 0L, JobSearchPreferenceLists(emptyList(), emptyList())))
                repository.find(OTHER) shouldBe theirs
                repository.find(ADA) shouldBe null

                save.save(
                    SaveJobSearchPreferencesRequest(
                        ADA,
                        SALARY,
                        JobSearchPreferenceLists(listOf("Berlin"), emptyList()),
                    ),
                )
                repository.find(OTHER) shouldBe theirs
                repository.find(ADA) shouldBe ours
            }
        },
    )
