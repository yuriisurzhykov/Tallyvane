package tallyvane.vacancymatching.domain.coverage

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import java.time.YearMonth

private val NOW: YearMonth = YearMonth.of(2026, 12)

private fun period(start: String?, end: String?): ExperiencePeriod =
    ExperiencePeriod(start?.let { YearMonth.parse(it) }, end?.let { YearMonth.parse(it) })

class YearsOfExperiencePolicySpec :
    StringSpec(
        {
            "counts both ends of a period, so January to January is one month" {
                val policy = YearsOfExperiencePolicy()

                policy.months(listOf(period("2020-01", "2020-01")), NOW) shouldBe 1
            }

            "counts January to March as three months" {
                val policy = YearsOfExperiencePolicy()

                policy.months(listOf(period("2020-01", "2020-03")), NOW) shouldBe 3
            }

            "counts overlapping periods once" {
                val policy = YearsOfExperiencePolicy()

                val months = policy.months(
                    listOf(period("2020-01", "2020-06"), period("2020-04", "2020-12")),
                    NOW,
                )

                months shouldBe 12
            }

            "counts adjacent periods once, as one continuous span" {
                val policy = YearsOfExperiencePolicy()

                val months = policy.months(
                    listOf(period("2020-01", "2020-06"), period("2020-07", "2020-12")),
                    NOW,
                )

                months shouldBe 12
            }

            "skips a period that has no start" {
                val policy = YearsOfExperiencePolicy()

                policy.months(listOf(period(null, "2020-06"), period("2021-01", "2021-02")), NOW) shouldBe 2
            }

            "counts a period with no end until the given month" {
                val policy = YearsOfExperiencePolicy()

                policy.months(listOf(period("2026-10", null)), NOW) shouldBe 3
            }

            "reads the first years figure of a summary in English" {
                val policy = YearsOfExperiencePolicy()

                policy.requiredYears("3+ years of Kotlin and 5 years of Java") shouldBe 3
            }

            "reads a years figure written without the plus sign" {
                val policy = YearsOfExperiencePolicy()

                policy.requiredYears("Needs 5 years in backend work") shouldBe 5
            }

            "reads a years figure in Russian" {
                val policy = YearsOfExperiencePolicy()

                policy.requiredYears("Опыт от 5+ лет в разработке") shouldBe 5
            }

            "gives no required years when the summary names none" {
                val policy = YearsOfExperiencePolicy()

                policy.requiredYears("Knows Kotlin well") shouldBe null
            }

            "reads the first number of a range such as three to five years as three" {
                val policy = YearsOfExperiencePolicy()

                policy.requiredYears("3-5 years of backend") shouldBe 3
                policy.requiredYears("3–5 years of backend") shouldBe 3
            }

            "ignores a number with more than two digits, so it cannot overflow" {
                val policy = YearsOfExperiencePolicy()

                policy.requiredYears("2000000000 years") shouldBe null
                policy.requiredYears("100 years") shouldBe null
            }

            "ignores a decimal number of years" {
                val policy = YearsOfExperiencePolicy()

                policy.requiredYears("2.5 years") shouldBe null
            }

            "gives no required years for zero" {
                val policy = YearsOfExperiencePolicy()

                policy.requiredYears("0 years") shouldBe null
            }

            "is present when the months reach the required years" {
                val policy = YearsOfExperiencePolicy()

                policy.level(months = 36, requiredYears = 3) shouldBe RequirementCoverageLevel.Present
            }

            "is partial when there are some months but fewer than required" {
                val policy = YearsOfExperiencePolicy()

                policy.level(months = 35, requiredYears = 3) shouldBe RequirementCoverageLevel.Partial
            }

            "is missing when there are no months" {
                val policy = YearsOfExperiencePolicy()

                policy.level(months = 0, requiredYears = 3) shouldBe RequirementCoverageLevel.Missing
            }
        },
    )
