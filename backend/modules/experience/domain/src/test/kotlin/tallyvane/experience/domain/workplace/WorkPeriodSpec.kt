package tallyvane.experience.domain.workplace

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import java.time.YearMonth

private val MARCH = YearMonth.of(2020, 3)
private val MAY = YearMonth.of(2021, 5)
private val JUNE = YearMonth.of(2022, 6)

class WorkPeriodSpec :
    StringSpec({
        "takes its unknown ends from another period" {
            WorkPeriod(MARCH, null).filledFrom(WorkPeriod(MAY, JUNE)) shouldBe WorkPeriod(MARCH, JUNE)
            WorkPeriod(null, null).filledFrom(WorkPeriod(MAY, JUNE)) shouldBe WorkPeriod(MAY, JUNE)
        }

        "never overwrites an end it already knows" {
            WorkPeriod(MARCH, MAY).filledFrom(WorkPeriod(JUNE, JUNE)) shouldBe WorkPeriod(MARCH, MAY)
        }

        "counts both its first and its last month" {
            val january = YearMonth.of(2020, 1)

            WorkPeriod(january, january).monthsUntil(JUNE) shouldBe 1
            WorkPeriod(january, MARCH).monthsUntil(JUNE) shouldBe 3
            WorkPeriod(MARCH, MAY).monthsUntil(JUNE) shouldBe 15
        }

        "runs to the given month while it has no end" {
            WorkPeriod(MARCH, null).monthsUntil(MARCH) shouldBe 1
            WorkPeriod(MARCH, null).monthsUntil(MAY) shouldBe 15
        }

        "cannot be counted without a start" {
            WorkPeriod(null, MAY).monthsUntil(JUNE) shouldBe null
            WorkPeriod(null, null).monthsUntil(JUNE) shouldBe null
        }

        "never counts below zero" {
            WorkPeriod(MAY, MARCH).monthsUntil(JUNE) shouldBe 0
            WorkPeriod(JUNE, null).monthsUntil(MARCH) shouldBe 0
        }
    })
