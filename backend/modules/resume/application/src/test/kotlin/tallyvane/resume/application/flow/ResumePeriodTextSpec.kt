package tallyvane.resume.application.flow

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import java.time.YearMonth

class ResumePeriodTextSpec :
    StringSpec({
        "writes both months as a month and a year with a dash between them" {
            ResumePeriodText().of("2021-03", "2023-06") shouldBe "Mar 2021 \u2013 Jun 2023"
        }

        "writes a bare year as the year alone" {
            ResumePeriodText().of("2020", "2022") shouldBe "2020 \u2013 2022"
        }

        "leaves out an unknown end and never writes Present" {
            ResumePeriodText().of("2021-03", null) shouldBe "Mar 2021"
        }

        "writes nothing for a period nobody dated" {
            ResumePeriodText().of(null, null) shouldBe ""
        }

        "leaves out a part it cannot read" {
            ResumePeriodText().of("March 2021", "2023-06") shouldBe "Jun 2023"
        }

        "orders a start by its first month, a bare year from January" {
            ResumePeriodText().startOf("2020") shouldBe YearMonth.of(2020, 1)
            ResumePeriodText().startOf("2021-03") shouldBe YearMonth.of(2021, 3)
            ResumePeriodText().startOf(null) shouldBe null
        }
    })
