package tallyvane.jobpreferences.application

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import tallyvane.jobpreferences.application.port.storage.JobSearchPreferencesRepository
import tallyvane.jobpreferences.domain.preferences.JobSearchPreferenceLists
import tallyvane.jobpreferences.domain.preferences.JobSearchPreferences
import tallyvane.platform.kernel.TransactionRunner
import tallyvane.platform.kernel.Verdict
import kotlin.uuid.Uuid

private val ADA: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000a1")
private val OTHER: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000a2")
private const val SALARY = 16_000_000L

/**
 * What every implementation of [JobSearchPreferencesRepository] must do,
 * whether it keeps rows in Postgres or in memory.
 */
abstract class JobSearchPreferencesRepositoryConformance : StringSpec() {
    protected abstract suspend fun fresh(): Subject

    interface Subject {
        val preferences: JobSearchPreferencesRepository
        val transactions: TransactionRunner
    }

    private suspend fun <T> Subject.inOwn(call: () -> T): T = transactions.inTransaction { Verdict.Commit(call()) }

    private fun lists(regions: List<String> = emptyList(), positions: List<String> = emptyList()) =
        JobSearchPreferenceLists(regions, positions)

    init {
        "gives back what was saved, with its salary" {
            val subject = fresh()
            val made = JobSearchPreferences.of(
                ADA,
                SALARY,
                lists(regions = listOf("Berlin"), positions = listOf("Android engineer")),
            )

            subject.inOwn { subject.preferences.save(made) }

            subject.inOwn { subject.preferences.find(ADA) } shouldBe made
        }

        "keeps the order of the regions and of the positions" {
            val subject = fresh()
            val made = JobSearchPreferences.of(
                ADA,
                SALARY,
                lists(
                    regions = listOf("Lisbon", "Berlin", "Austin"),
                    positions = listOf("Staff engineer", "Android engineer"),
                ),
            )

            subject.inOwn { subject.preferences.save(made) }

            subject.inOwn { subject.preferences.find(ADA) } shouldBe made
        }

        "keeps empty lists as empty and an absent salary as absent" {
            val subject = fresh()
            val made = JobSearchPreferences.of(ADA, null, lists())

            subject.inOwn { subject.preferences.save(made) }

            subject.inOwn { subject.preferences.find(ADA) } shouldBe made
        }

        "replaces what was saved before for the same account" {
            val subject = fresh()
            val first = JobSearchPreferences.of(ADA, SALARY, lists(regions = listOf("Berlin")))
            val second = JobSearchPreferences.of(ADA, null, lists(positions = listOf("Staff engineer")))

            subject.inOwn { subject.preferences.save(first) }
            subject.inOwn { subject.preferences.save(second) }

            subject.inOwn { subject.preferences.find(ADA) } shouldBe second
        }

        "finds nothing for an account that saved nothing" {
            val subject = fresh()

            subject.inOwn { subject.preferences.find(OTHER) } shouldBe null
        }

        "erases only the preferences of the account it is told" {
            val subject = fresh()
            val ours = JobSearchPreferences.of(ADA, SALARY, lists(regions = listOf("Berlin")))
            val theirs = JobSearchPreferences.of(OTHER, SALARY, lists(regions = listOf("Lisbon")))

            subject.inOwn { subject.preferences.save(ours) }
            subject.inOwn { subject.preferences.save(theirs) }
            subject.inOwn { subject.preferences.eraseOf(ADA) }

            subject.inOwn { subject.preferences.find(ADA) } shouldBe null
            subject.inOwn { subject.preferences.find(OTHER) } shouldBe theirs
        }
    }
}
