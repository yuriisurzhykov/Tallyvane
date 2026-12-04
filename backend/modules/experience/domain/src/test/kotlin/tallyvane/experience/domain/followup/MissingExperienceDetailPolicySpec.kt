package tallyvane.experience.domain.followup

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import tallyvane.experience.domain.entry.TextFragmentPosition
import tallyvane.experience.domain.fact.ExperienceFact
import tallyvane.experience.domain.fact.ExperienceFactCategory
import tallyvane.experience.domain.fact.ExperienceFactQuote
import tallyvane.experience.domain.workplace.WorkMonth
import tallyvane.experience.domain.workplace.WorkPeriod
import tallyvane.experience.domain.workplace.Workplace
import kotlin.uuid.Uuid

private val ADA = Uuid.parse("00000000-0000-7000-8000-0000000000a1")
private val ENTRY = Uuid.parse("00000000-0000-7000-8000-0000000000b1")
private val FACT = Uuid.parse("00000000-0000-7000-8000-0000000000c1")
private val WORKPLACE = Uuid.parse("00000000-0000-7000-8000-0000000000d1")
private val STARTED = WorkPeriod(WorkMonth.ofMonth(2020, 3), null)
private val NOTHING_ASKED = emptySet<MissingExperienceDetailKind>()

class MissingExperienceDetailPolicySpec : StringSpec() {
    private val complete = Workplace.restore(WORKPLACE, ADA, "Acme Pay", null, STARTED)

    init {
        "asks nothing when nothing was added" {
            firstMissing(emptyList(), null) shouldBe null
        }

        "asks for the company first" {
            val facts = listOf(fact(ExperienceFactCategory.Workplace))
            val nameless = Workplace.restore(WORKPLACE, ADA, null, null, STARTED)

            firstMissing(facts, null) shouldBe MissingExperienceDetailKind.Company
            firstMissing(facts, nameless) shouldBe MissingExperienceDetailKind.Company
        }

        "asks for the period when its start is unknown" {
            val facts = listOf(fact(ExperienceFactCategory.Project))
            val undated = Workplace.restore(WORKPLACE, ADA, "Acme Pay", null, WorkPeriod(null, null))

            firstMissing(facts, undated) shouldBe MissingExperienceDetailKind.Period
        }

        "asks for the period when its start is known only by the year" {
            val facts = listOf(fact(ExperienceFactCategory.Project))
            val yearOnly = Workplace.restore(WORKPLACE, ADA, "Acme Pay", null, WorkPeriod(WorkMonth.ofYear(2020), null))

            firstMissing(facts, yearOnly) shouldBe MissingExperienceDetailKind.Period
        }

        "asks for the period once only, when the person did not remember the month" {
            val facts = listOf(fact(ExperienceFactCategory.Workplace))
            val undated = Workplace.restore(WORKPLACE, ADA, "Acme Pay", null, WorkPeriod(null, null))
            val asked = setOf(MissingExperienceDetailKind.Period)

            MissingExperienceDetailPolicy().firstMissing(facts, undated, asked) shouldBe
                MissingExperienceDetailKind.PersonalContribution
        }

        "asks for the person's own part when every fact is about the workplace" {
            val facts = listOf(fact(ExperienceFactCategory.Workplace))

            firstMissing(facts, complete) shouldBe MissingExperienceDetailKind.PersonalContribution
        }

        "asks for a measurable outcome when no fact has a figure or a result" {
            val facts = listOf(fact(ExperienceFactCategory.Workplace), fact(ExperienceFactCategory.Project))

            firstMissing(facts, complete) shouldBe MissingExperienceDetailKind.MeasurableOutcome
        }

        "asks nothing when a fact has a figure or is a result" {
            val counted = listOf(fact(ExperienceFactCategory.Project, listOf(300.0)))
            val result = listOf(fact(ExperienceFactCategory.Result))

            firstMissing(counted, complete) shouldBe null
            firstMissing(result, complete) shouldBe null
        }

        "does not ask again what was already asked" {
            val facts = listOf(fact(ExperienceFactCategory.Workplace))
            val asked = setOf(MissingExperienceDetailKind.Company, MissingExperienceDetailKind.Period)

            MissingExperienceDetailPolicy().firstMissing(facts, null, asked) shouldBe
                MissingExperienceDetailKind.PersonalContribution
            MissingExperienceDetailPolicy()
                .firstMissing(facts, null, MissingExperienceDetailKind.entries.toSet()) shouldBe null
        }
    }

    private fun firstMissing(added: List<ExperienceFact>, workplace: Workplace?): MissingExperienceDetailKind? =
        MissingExperienceDetailPolicy().firstMissing(added, workplace, NOTHING_ASKED)

    private fun fact(category: ExperienceFactCategory, figures: List<Double> = emptyList()): ExperienceFact =
        ExperienceFact.restore(
            FACT,
            ADA,
            WORKPLACE,
            category,
            "Did something",
            figures,
            emptyList(),
            emptyList(),
            listOf(ExperienceFactQuote(ENTRY, "did something", TextFragmentPosition(0, 13))),
            null,
        )
}
