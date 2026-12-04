package tallyvane.vacancies.infrastructure

import io.kotest.matchers.shouldBe
import tallyvane.platform.kernel.TransactionRunner
import tallyvane.platform.kernel.Verdict
import tallyvane.platform.persistence.PostgresFixture
import tallyvane.platform.persistence.PostgresPersistence
import tallyvane.vacancies.application.VacancyRepositoryConformance
import tallyvane.vacancies.application.port.storage.VacancyRepository
import tallyvane.vacancies.domain.requirement.VacancyRequirement
import tallyvane.vacancies.domain.requirement.VacancyRequirementPriority
import tallyvane.vacancies.domain.vacancy.Vacancy
import tallyvane.vacancies.domain.vacancy.VacancyEmployer
import tallyvane.vacancies.infrastructure.factory.VacanciesInfrastructureFactory
import kotlin.time.Instant
import kotlin.uuid.Uuid

private val ADA: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000a1")
private val VACANCY: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000b1")
private val AT: Instant = Instant.parse("2026-12-03T09:00:00Z")
private const val TEXT = "Backend engineer. We use Kotlin daily."

/**
 * The adapter over Postgres, judged by the suite the fake already passes, and by what only a row can do.
 */
class PostgresVacancyRepositoryIntegrationSpec : VacancyRepositoryConformance() {
    private val opened = mutableListOf<PostgresPersistence>()

    init {
        afterTest {
            opened.forEach { it.close() }
            opened.clear()
        }

        "keeps the employer and a requirement's skills when the row is read back" {
            val subject = fresh()
            val requirement = VacancyRequirement(
                id = Uuid.parse("00000000-0000-7000-8000-0000000000c1"),
                phrase = "Kotlin daily",
                start = TEXT.indexOf("Kotlin daily"),
                end = TEXT.indexOf("Kotlin daily") + "Kotlin daily".length,
                summary = "Writes Kotlin.",
                priority = VacancyRequirementPriority.NiceToHave,
                skills = listOf("kotlin", "architecture"),
            )
            val made = Vacancy.saved(VACANCY, ADA, TEXT, null, AT)
                .withRequirements(VacancyEmployer("Acme", null), listOf(requirement))
            subject.transactions.inTransaction {
                subject.vacancies.save(made)
                Verdict.Commit(Unit)
            }

            val read = subject.transactions.inTransaction { Verdict.Rollback(subject.vacancies.find(VACANCY)) }

            read shouldBe made
        }
    }

    override suspend fun fresh(): Subject {
        val persistence = PostgresPersistence(PostgresFixture.migrated()).also { opened += it }
        return object : Subject {
            override val vacancies: VacancyRepository = VacanciesInfrastructureFactory().vacancies()
            override val transactions: TransactionRunner = persistence.transactions
        }
    }
}
