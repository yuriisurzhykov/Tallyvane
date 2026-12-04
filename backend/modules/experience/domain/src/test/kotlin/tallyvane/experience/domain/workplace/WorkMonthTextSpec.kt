package tallyvane.experience.domain.workplace

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe

private val MARCH_2020 = WorkMonth.ofMonth(2020, 3)
private val YEAR_2020 = WorkMonth.ofYear(2020)

class WorkMonthTextSpec :
    StringSpec({
        "reads a month written as YYYY-MM" {
            WorkMonthText().read("2020-03") shouldBe MARCH_2020
        }

        "reads a bare year written as YYYY" {
            WorkMonthText().read("2020") shouldBe YEAR_2020
            WorkMonthText().read("1900") shouldBe WorkMonth.ofYear(1900)
            WorkMonthText().read("2099") shouldBe WorkMonth.ofYear(2099)
        }

        "takes a bare year outside 1900 to 2099 as no date" {
            WorkMonthText().read("1899") shouldBe null
            WorkMonthText().read("2100") shouldBe null
            WorkMonthText().read("0000") shouldBe null
        }

        "takes a day, a loose month or any other text as no date" {
            WorkMonthText().read("2020-03-15") shouldBe null
            WorkMonthText().read("2020-3") shouldBe null
            WorkMonthText().read("2020-13") shouldBe null
            WorkMonthText().read("2020-00") shouldBe null
            WorkMonthText().read("202003") shouldBe null
            WorkMonthText().read(" 2020") shouldBe null
            WorkMonthText().read("2020 ") shouldBe null
            WorkMonthText().read("March 2020") shouldBe null
            WorkMonthText().read("") shouldBe null
            WorkMonthText().read(null) shouldBe null
        }

        "takes digits that are not ASCII as no date" {
            WorkMonthText().read("٢٠٢٠") shouldBe null
        }

        "takes a text far longer than any date as no date" {
            WorkMonthText().read("2020-03".repeat(1000)) shouldBe null
        }

        "writes a month as YYYY-MM and a bare year as YYYY, and reads back what it wrote" {
            WorkMonthText().write(MARCH_2020) shouldBe "2020-03"
            WorkMonthText().write(YEAR_2020) shouldBe "2020"
            WorkMonthText().read(WorkMonthText().write(YEAR_2020)) shouldBe YEAR_2020
            WorkMonthText().read(WorkMonthText().write(MARCH_2020)) shouldBe MARCH_2020
        }
    })
