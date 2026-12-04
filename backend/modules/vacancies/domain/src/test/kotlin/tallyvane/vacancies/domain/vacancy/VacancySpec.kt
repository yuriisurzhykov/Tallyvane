package tallyvane.vacancies.domain.vacancy

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldNotContain
import tallyvane.vacancies.domain.requirement.VacancyRequirement
import tallyvane.vacancies.domain.requirement.VacancyRequirementPriority
import kotlin.time.Instant
import kotlin.uuid.Uuid

private val VACANCY: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000b1")
private val ADA: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000a1")
private val REQUIREMENT: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000c1")
private val AT: Instant = Instant.parse("2026-12-03T09:00:00Z")
private const val TEXT = "Backend engineer, we need Kotlin and Postgres."

class VacancySpec :
    StringSpec(
        {
            "a saved vacancy has no employer and no requirements yet" {
                val saved = Vacancy.saved(VACANCY, ADA, TEXT, null, AT)

                saved.hasRequirements() shouldBe false
            }

            "keeps the requirements the first time and returns itself for a second set" {
                val first = Vacancy.saved(VACANCY, ADA, TEXT, null, AT)
                val kept = listOf(requirement("Kotlin"))
                val again = listOf(requirement("Postgres"))

                val withOne = first.withRequirements(VacancyEmployer("Acme", null), kept)
                val withTwo = withOne.withRequirements(VacancyEmployer("Other", null), again)

                withTwo shouldBe withOne
                withTwo.hasRequirements() shouldBe true
            }

            "belongs only to the account that saved it" {
                Vacancy.saved(VACANCY, ADA, TEXT, null, AT).isOf(ADA) shouldBe true
                Vacancy.saved(VACANCY, ADA, TEXT, null, AT).isOf(OTHER) shouldBe false
            }

            "tells its record every fact, then each requirement in order" {
                val told = mutableListOf<String>()
                val vacancy = Vacancy.saved(VACANCY, ADA, TEXT, "https://example.test/job", AT)
                    .withRequirements(VacancyEmployer("Acme", "Engineer"), listOf(requirement("Kotlin")))

                vacancy.writeTo(
                    object : Vacancy.Record {
                        override fun vacancy(
                            id: Uuid,
                            account: Uuid,
                            text: String,
                            link: String?,
                            employer: VacancyEmployer,
                            addedAt: Instant,
                        ) {
                            told += "vacancy:${employer.company}:$link"
                        }

                        override fun requirement(vacancy: Uuid, requirement: VacancyRequirement) {
                            told += "requirement:${requirement.phrase}"
                        }
                    },
                )

                told shouldBe listOf("vacancy:Acme:https://example.test/job", "requirement:Kotlin")
            }

            "says only its type and identifier, never the text" {
                Vacancy.saved(VACANCY, ADA, TEXT, null, AT).toString() shouldNotContain "Kotlin"
            }
        },
    ) {
    private companion object {
        val OTHER: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000a2")

        fun requirement(phrase: String): VacancyRequirement = VacancyRequirement(
            id = REQUIREMENT,
            phrase = phrase,
            start = 0,
            end = phrase.length,
            summary = "summary",
            priority = VacancyRequirementPriority.Required,
            skills = listOf("kotlin"),
        )
    }
}
