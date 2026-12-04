package tallyvane.experience.domain.workplace

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldNotContain
import java.time.YearMonth
import kotlin.uuid.Uuid

private val ADA = Uuid.parse("00000000-0000-7000-8000-0000000000a1")
private val BOB = Uuid.parse("00000000-0000-7000-8000-0000000000a2")
private val FIRST = Uuid.parse("00000000-0000-7000-8000-0000000000b1")
private val SECOND = Uuid.parse("00000000-0000-7000-8000-0000000000b2")
private val MARCH = YearMonth.of(2020, 3)
private val MAY = YearMonth.of(2021, 5)
private val UNKNOWN = WorkPeriod(null, null)

class WorkplaceSpec : StringSpec() {
    private val acme = Workplace.restore(FIRST, ADA, "Acme Pay", "Backend Developer", UNKNOWN)
    private val nameless = Workplace.restore(FIRST, ADA, null, "Backend Developer", UNKNOWN)

    init {
        "matches the same company and position, case and extra spaces aside" {
            acme.matches("  acme   PAY ", "backend developer") shouldBe true
        }

        "matches the same company when no position is named" {
            acme.matches("Acme Pay", null) shouldBe true
            acme.matches("Acme Pay", "  ") shouldBe true
        }

        "does not match another company or another position" {
            acme.matches("Globex", "Backend Developer") shouldBe false
            acme.matches("Acme Pay", "Team Lead") shouldBe false
            acme.matches(null, "Backend Developer") shouldBe false
        }

        "does not match words that name neither a company nor a position" {
            acme.matches(null, null) shouldBe false
            Workplace.restore(FIRST, ADA, null, null, UNKNOWN).matches(" ", "") shouldBe false
        }

        "matches by position where neither side names a company" {
            nameless.matches(null, "backend developer") shouldBe true
        }

        "matches a position named later at a company kept without one" {
            val unfilled = Workplace.restore(FIRST, ADA, "Acme Pay", null, UNKNOWN)

            unfilled.matches("Acme Pay", "Team Lead") shouldBe true
            unfilled.matches("Globex", "Team Lead") shouldBe false
        }

        "does not match a position alone against a company kept without one" {
            Workplace.restore(FIRST, ADA, "Acme Pay", null, UNKNOWN).matches(null, "Team Lead") shouldBe false
        }

        "takes its unknown parts from another and stays itself" {
            val known = Workplace.restore(FIRST, ADA, "Acme Pay", null, WorkPeriod(MARCH, null))
            val heard = Workplace.restore(SECOND, ADA, "Globex", "Team Lead", WorkPeriod(MAY, MAY))

            known.filledFrom(heard) shouldBe
                Workplace.restore(FIRST, ADA, "Acme Pay", "Team Lead", WorkPeriod(MARCH, MAY))
        }

        "belongs to its account and to no other" {
            acme.id() shouldBe FIRST
            acme.isOf(ADA) shouldBe true
            acme.isOf(BOB) shouldBe false
        }

        "never shows the company or the position in its own text" {
            acme.toString() shouldNotContain "Acme"
            acme.toString() shouldNotContain "Developer"
        }
    }
}
