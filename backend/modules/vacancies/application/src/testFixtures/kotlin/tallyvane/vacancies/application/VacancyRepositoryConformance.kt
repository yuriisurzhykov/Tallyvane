package tallyvane.vacancies.application

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import tallyvane.platform.kernel.TransactionRunner
import tallyvane.platform.kernel.Verdict
import tallyvane.vacancies.application.port.storage.VacancyRepository
import tallyvane.vacancies.domain.requirement.VacancyRequirement
import tallyvane.vacancies.domain.requirement.VacancyRequirementPriority
import tallyvane.vacancies.domain.vacancy.Vacancy
import tallyvane.vacancies.domain.vacancy.VacancyEmployer
import tallyvane.vacancies.domain.vacancy.VacancyTextFingerprint
import kotlin.time.Instant
import kotlin.uuid.Uuid

private val VACANCY: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000b1")
private val OTHER_VACANCY: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000b2")
private val ADA: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000a1")
private val GRACE: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000a2")
private val REQUIREMENT: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000c1")
private val OTHER_REQUIREMENT: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000c2")
private val AT: Instant = Instant.parse("2026-12-03T09:00:00Z")
private const val TEXT = "Backend engineer. We use Kotlin daily and Postgres."
private const val LINK = "https://example.test/jobs/1"

/**
 * The behaviour every [VacancyRepository] must show. Each adapter and each fake runs this same suite.
 */
abstract class VacancyRepositoryConformance : StringSpec() {
    protected abstract suspend fun fresh(): Subject

    interface Subject {
        val vacancies: VacancyRepository
        val transactions: TransactionRunner
    }

    private suspend fun <T> Subject.inOwn(call: () -> T): T = transactions.inTransaction { Verdict.Commit(call()) }

    init {
        "gives back the vacancy that was saved, with its text and link" {
            val subject = fresh()
            subject.inOwn { subject.vacancies.save(Vacancy.saved(VACANCY, ADA, TEXT, LINK, AT)) }

            subject.inOwn { subject.vacancies.find(VACANCY) } shouldBe Vacancy.saved(VACANCY, ADA, TEXT, LINK, AT)
        }

        "finds a kept vacancy by the fingerprint of its text, for its own account only" {
            val subject = fresh()
            subject.inOwn { subject.vacancies.save(Vacancy.saved(VACANCY, ADA, TEXT, null, AT)) }
            val fingerprint = VacancyTextFingerprint.of(TEXT)

            subject.inOwn { subject.vacancies.findByFingerprint(ADA, fingerprint)?.id() } shouldBe VACANCY
            subject.inOwn { subject.vacancies.findByFingerprint(GRACE, fingerprint) } shouldBe null
        }

        "keeps the requirements added later, in their order, with the employer read" {
            val subject = fresh()
            val saved = Vacancy.saved(VACANCY, ADA, TEXT, null, AT)
            subject.inOwn { subject.vacancies.save(saved) }
            val extracted = saved.withRequirements(
                VacancyEmployer("Acme", "Engineer"),
                listOf(requirement(REQUIREMENT, "Kotlin daily"), requirement(OTHER_REQUIREMENT, "Postgres")),
            )

            subject.inOwn { subject.vacancies.save(extracted) }

            subject.inOwn { subject.vacancies.find(VACANCY) } shouldBe extracted
        }

        "erases the vacancies of one account and leaves the others" {
            val subject = fresh()
            subject.inOwn {
                subject.vacancies.save(Vacancy.saved(VACANCY, ADA, TEXT, null, AT))
                subject.vacancies.save(Vacancy.saved(OTHER_VACANCY, GRACE, TEXT, null, AT))
            }

            subject.inOwn { subject.vacancies.eraseOf(ADA) }

            subject.inOwn { subject.vacancies.find(VACANCY) } shouldBe null
            subject.inOwn { subject.vacancies.ofAccount(GRACE).map { it.id() } } shouldBe listOf(OTHER_VACANCY)
        }

        "answers nothing for an identifier it never kept" {
            val subject = fresh()

            subject.inOwn { subject.vacancies.find(VACANCY) } shouldBe null
        }
    }

    private companion object {
        fun requirement(id: Uuid, phrase: String): VacancyRequirement = VacancyRequirement(
            id = id,
            phrase = phrase,
            start = TEXT.indexOf(phrase),
            end = TEXT.indexOf(phrase) + phrase.length,
            summary = "Works with $phrase.",
            priority = VacancyRequirementPriority.Required,
            skills = listOf("kotlin"),
        )
    }
}
