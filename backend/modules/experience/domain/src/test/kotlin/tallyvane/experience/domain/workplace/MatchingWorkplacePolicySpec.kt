package tallyvane.experience.domain.workplace

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import kotlin.uuid.Uuid

private val ADA = Uuid.parse("00000000-0000-7000-8000-0000000000a1")
private val FIRST = Uuid.parse("00000000-0000-7000-8000-0000000000b1")
private val SECOND = Uuid.parse("00000000-0000-7000-8000-0000000000b2")
private val THIRD = Uuid.parse("00000000-0000-7000-8000-0000000000b3")

class MatchingWorkplacePolicySpec : StringSpec() {
    private val policy = MatchingWorkplacePolicy()
    private val unknown = Workplace.restore(FIRST, ADA, "Acme", "Intern", WorkPeriod(null, null))
    private val older =
        Workplace.restore(SECOND, ADA, "Acme", "Developer", WorkPeriod(WorkMonth.ofMonth(2018, 1), null))
    private val newer = Workplace.restore(THIRD, ADA, "Acme", "Lead", WorkPeriod(WorkMonth.ofMonth(2022, 4), null))

    init {
        "counts a start known only by its year from January of that year" {
            val yearOnly = Workplace.restore(FIRST, ADA, "Acme", "Team Lead", WorkPeriod(WorkMonth.ofYear(2022), null))

            policy.latestMatch(listOf(yearOnly, newer), "Acme", null) shouldBe newer
            policy.latestMatch(listOf(yearOnly, older), "Acme", null) shouldBe yearOnly
        }

        "takes the workplace that started last, an unknown start coming after the others" {
            policy.latestMatch(listOf(unknown, older, newer), "Acme", null) shouldBe newer
            policy.latestMatch(listOf(unknown, older), "Acme", null) shouldBe older
        }

        "takes a workplace with no known start when it is the only one that matches" {
            policy.latestMatch(listOf(unknown, newer), "Acme", "Intern") shouldBe unknown
        }

        "finds nothing where no workplace matches" {
            policy.latestMatch(listOf(unknown, older), "Globex", null) shouldBe null
        }
    }
}
