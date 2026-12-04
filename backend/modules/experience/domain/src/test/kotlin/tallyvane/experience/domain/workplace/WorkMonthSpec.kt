package tallyvane.experience.domain.workplace

import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import java.time.YearMonth

private val MARCH_2020 = WorkMonth.ofMonth(2020, 3)
private val MARCH_2021 = WorkMonth.ofMonth(2021, 3)

class WorkMonthSpec :
    StringSpec({
        "refines a bare year with a month of the same year" {
            WorkMonth.ofYear(2020).refinedBy(MARCH_2020) shouldBe MARCH_2020
        }

        "keeps a known month when a bare year of the same year comes after it" {
            MARCH_2020.refinedBy(WorkMonth.ofYear(2020)) shouldBe MARCH_2020
        }

        "keeps a bare year when the other date is of another year, or is missing" {
            WorkMonth.ofYear(2020).refinedBy(MARCH_2021) shouldBe WorkMonth.ofYear(2020)
            WorkMonth.ofYear(2020).refinedBy(null) shouldBe WorkMonth.ofYear(2020)
        }

        "keeps a known month when another month is given" {
            MARCH_2020.refinedBy(WorkMonth.ofMonth(2020, 7)) shouldBe MARCH_2020
        }

        "counts a bare year from its January" {
            WorkMonth.ofYear(2020).firstMonth() shouldBe YearMonth.of(2020, 1)
            MARCH_2020.firstMonth() shouldBe YearMonth.of(2020, 3)
        }

        "refuses a month outside 1 to 12" {
            shouldThrow<IllegalArgumentException> { WorkMonth.ofMonth(2020, 13) }
            shouldThrow<IllegalArgumentException> { WorkMonth.ofMonth(2020, 0) }
        }

        "does not take a bare year for January of that year" {
            WorkMonth.ofYear(2020) shouldNotBe WorkMonth.ofMonth(2020, 1)
        }
    })
