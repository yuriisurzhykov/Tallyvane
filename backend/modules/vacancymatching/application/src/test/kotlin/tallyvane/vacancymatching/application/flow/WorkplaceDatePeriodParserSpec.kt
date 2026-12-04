package tallyvane.vacancymatching.application.flow

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import tallyvane.vacancymatching.domain.coverage.ExperiencePeriod
import java.time.YearMonth

private fun month(text: String): YearMonth = YearMonth.parse(text)

class WorkplaceDatePeriodParserSpec :
    StringSpec({
        "a start year counts from December of that year" {
            WorkplaceDatePeriodParser().periodOf("2020", null) shouldBe
                ExperiencePeriod(month("2020-12"), null)
        }

        "an end year counts to January of that year" {
            WorkplaceDatePeriodParser().periodOf("2019-03", "2023") shouldBe
                ExperiencePeriod(month("2019-03"), month("2023-01"))
        }

        "a bare year end before a bare year start counts one month, the start month" {
            WorkplaceDatePeriodParser().periodOf("2024", "2024") shouldBe
                ExperiencePeriod(month("2024-12"), month("2024-12"))
        }

        "a bare year end before a whole month start counts only the start month" {
            WorkplaceDatePeriodParser().periodOf("2023-06", "2020") shouldBe
                ExperiencePeriod(month("2023-06"), month("2023-06"))
        }

        "a bare year start and a whole month end count from December to the month" {
            WorkplaceDatePeriodParser().periodOf("2020", "2023-06") shouldBe
                ExperiencePeriod(month("2020-12"), month("2023-06"))
        }

        "two whole months in reverse order are kept as they are, for the policy to skip" {
            WorkplaceDatePeriodParser().periodOf("2023-06", "2020-01") shouldBe
                ExperiencePeriod(month("2023-06"), month("2020-01"))
        }

        "a bare year outside 1900 to 2099 is ignored like a missing date" {
            WorkplaceDatePeriodParser().periodOf("1899", "2024") shouldBe
                ExperiencePeriod(null, month("2024-01"))
        }

        "any other text is ignored like a missing date" {
            WorkplaceDatePeriodParser().periodOf("soon", "2023-13") shouldBe ExperiencePeriod(null, null)
        }

        "a missing end is left open, to be counted until the present month" {
            WorkplaceDatePeriodParser().periodOf("2021-01", null) shouldBe
                ExperiencePeriod(month("2021-01"), null)
        }
    })
