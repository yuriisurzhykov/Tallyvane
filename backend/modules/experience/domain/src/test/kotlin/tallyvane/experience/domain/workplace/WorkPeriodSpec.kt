package tallyvane.experience.domain.workplace

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import java.time.YearMonth

private val MARCH = WorkMonth.ofMonth(2020, 3)
private val MAY = WorkMonth.ofMonth(2021, 5)
private val JUNE = WorkMonth.ofMonth(2022, 6)
private val JANUARY = WorkMonth.ofMonth(2020, 1)
private val NOW = YearMonth.of(2022, 6)
private val MARCH_2021 = YearMonth.of(2021, 3)

class WorkPeriodSpec :
    StringSpec({
        "takes its unknown ends from another period" {
            WorkPeriod(MARCH, null).filledFrom(WorkPeriod(MAY, JUNE)) shouldBe WorkPeriod(MARCH, JUNE)
            WorkPeriod(null, null).filledFrom(WorkPeriod(MAY, JUNE)) shouldBe WorkPeriod(MAY, JUNE)
        }

        "never overwrites an end it already knows" {
            WorkPeriod(MARCH, MAY).filledFrom(WorkPeriod(JUNE, JUNE)) shouldBe WorkPeriod(MARCH, MAY)
        }

        "replaces a bare year with a month of that same year" {
            WorkPeriod(WorkMonth.ofYear(2020), null).filledFrom(WorkPeriod(MARCH, null)) shouldBe
                WorkPeriod(MARCH, null)
            WorkPeriod(null, WorkMonth.ofYear(2022)).filledFrom(WorkPeriod(null, JUNE)) shouldBe WorkPeriod(null, JUNE)
        }

        "never replaces a known month with a bare year of the same year" {
            WorkPeriod(MARCH, null).filledFrom(WorkPeriod(WorkMonth.ofYear(2020), null)) shouldBe
                WorkPeriod(MARCH, null)
        }

        "keeps a bare year when the other period gives another year" {
            WorkPeriod(WorkMonth.ofYear(2020), null).filledFrom(WorkPeriod(MAY, null)) shouldBe
                WorkPeriod(WorkMonth.ofYear(2020), null)
        }

        "counts both its first and its last month" {
            WorkPeriod(JANUARY, JANUARY).monthsUntil(NOW) shouldBe 1
            WorkPeriod(JANUARY, MARCH).monthsUntil(NOW) shouldBe 3
            WorkPeriod(MARCH, MAY).monthsUntil(NOW) shouldBe 15
        }

        "counts a start known only by its year from its December, so the time is not overstated" {
            WorkPeriod(WorkMonth.ofYear(2020), null).monthsUntil(MARCH_2021) shouldBe 4
            WorkPeriod(WorkMonth.ofYear(2020), WorkMonth.ofMonth(2021, 3)).monthsUntil(NOW) shouldBe 4
        }

        "counts an end known only by its year to its January" {
            WorkPeriod(MARCH, WorkMonth.ofYear(2021)).monthsUntil(NOW) shouldBe 11
            WorkPeriod(WorkMonth.ofYear(2020), WorkMonth.ofYear(2021)).monthsUntil(NOW) shouldBe 2
        }

        "counts one month when a bare year makes the end fall before the start" {
            WorkPeriod(MARCH, WorkMonth.ofYear(2020)).monthsUntil(NOW) shouldBe 1
            WorkPeriod(WorkMonth.ofYear(2020), WorkMonth.ofMonth(2020, 6)).monthsUntil(NOW) shouldBe 1
            WorkPeriod(WorkMonth.ofYear(2020), WorkMonth.ofYear(2020)).monthsUntil(NOW) shouldBe 1
        }

        "counts nothing when the end falls before a start that is a known month" {
            WorkPeriod(MARCH, WorkMonth.ofMonth(2020, 1)).monthsUntil(NOW) shouldBe 0
        }

        "never counts a start known only by its year below zero while it runs to now" {
            WorkPeriod(WorkMonth.ofYear(2026), null).monthsUntil(YearMonth.of(2026, 6)) shouldBe 0
        }

        "runs to the given month while it has no end" {
            WorkPeriod(MARCH, null).monthsUntil(YearMonth.of(2020, 3)) shouldBe 1
            WorkPeriod(MARCH, null).monthsUntil(YearMonth.of(2021, 5)) shouldBe 15
        }

        "cannot be counted without a start" {
            WorkPeriod(null, MAY).monthsUntil(NOW) shouldBe null
            WorkPeriod(null, null).monthsUntil(NOW) shouldBe null
        }

        "never counts below zero" {
            WorkPeriod(MAY, MARCH).monthsUntil(NOW) shouldBe 0
            WorkPeriod(JUNE, null).monthsUntil(YearMonth.of(2020, 3)) shouldBe 0
        }

        "sorts a start known only by its year as January of that year" {
            WorkPeriod(WorkMonth.ofYear(2020), null).startSortKey() shouldBe YearMonth.of(2020, 1)
            WorkPeriod(MARCH, null).startSortKey() shouldBe YearMonth.of(2020, 3)
            WorkPeriod(null, MARCH).startSortKey() shouldBe null
        }
    })
