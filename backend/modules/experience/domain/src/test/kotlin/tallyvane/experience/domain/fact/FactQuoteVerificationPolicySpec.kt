package tallyvane.experience.domain.fact

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import tallyvane.experience.domain.entry.ExperienceEntry
import tallyvane.experience.domain.entry.ExperienceEntryInputChannel
import tallyvane.experience.domain.entry.ExperienceEntryProcessingState
import tallyvane.experience.domain.entry.TextFragmentPosition
import kotlin.time.Instant
import kotlin.uuid.Uuid

private val ADA = Uuid.parse("00000000-0000-7000-8000-0000000000a1")
private val ENTRY = Uuid.parse("00000000-0000-7000-8000-0000000000b1")
private val FACT = Uuid.parse("00000000-0000-7000-8000-0000000000c1")
private val WORKPLACE = Uuid.parse("00000000-0000-7000-8000-0000000000d1")
private val AT = Instant.parse("2026-03-01T10:00:00Z")
private val SKILLS = setOf("architecture", "kotlin")
private const val QUEUE = "I built the queue"
private const val TOLD =
    "$QUEUE. Up to 300 payments a second for 2 000 000 clients, 2 миллиона рублей, 1,5 TB, " +
        "$2,500,000 saved. In 2023 400 users came. Three teams joined."

class FactQuoteVerificationPolicySpec : StringSpec() {
    private val entry = said(TOLD)
    private val context = FactContext(FACT, WORKPLACE, SKILLS)

    init {
        "accepts a proposal quoted from the entry as a fact of its account" {
            val proposed = proposal(listOf(QUEUE), skills = listOf("kotlin"))

            accept(proposed) shouldBe ExperienceFact.restore(
                FACT,
                ADA,
                WORKPLACE,
                ExperienceFactCategory.Project,
                "Built a queue",
                emptyList(),
                listOf("Kafka"),
                listOf("kotlin"),
                listOf(ExperienceFactQuote(ENTRY, QUEUE, TextFragmentPosition(0, QUEUE.length))),
                null,
            )
        }

        "refuses a proposal whose only quote is invented" {
            accept(proposal(listOf("I led the whole company"))) shouldBe null
            accept(proposal(emptyList())) shouldBe null
        }

        "drops an invented quote and keeps the real one" {
            accept(proposal(listOf(QUEUE, "I led the whole company"))) shouldBe accept(proposal(listOf(QUEUE)))
        }

        "refuses a figure that no kept quote writes" {
            accept(proposal(listOf(QUEUE), figures = listOf(300.0))) shouldBe null
            accept(proposal(listOf("300 payments"), figures = listOf(300.0, 400.0))) shouldBe null
        }

        "refuses a figure written only in a quote it had to drop" {
            accept(proposal(listOf(QUEUE, "I handled 999 payments"), figures = listOf(999.0))) shouldBe null
        }

        "accepts figures spread over several quotes" {
            val proposed = proposal(listOf("300 payments", "400 users"), figures = listOf(300.0, 400.0))

            accept(proposed).shouldNotBeNull()
        }

        "reads grouped thousands and a decimal comma as the numbers they write" {
            accept(proposal(listOf("2 000 000 clients"), figures = listOf(2_000_000.0))).shouldNotBeNull()
            accept(proposal(listOf("$2,500,000 saved"), figures = listOf(2_500_000.0))).shouldNotBeNull()
            accept(proposal(listOf("1,5 TB"), figures = listOf(1.5))).shouldNotBeNull()
        }

        "does not join a year with the number after it" {
            accept(proposal(listOf("In 2023 400 users"), figures = listOf(2023.0, 400.0))).shouldNotBeNull()
        }

        "takes from a number with a word only its digits" {
            accept(proposal(listOf("2 миллиона рублей"), figures = listOf(2.0))).shouldNotBeNull()
            accept(proposal(listOf("2 миллиона рублей"), figures = listOf(2_000_000.0))) shouldBe null
        }

        "refuses a quote cut out of a number" {
            accept(proposal(listOf("00 payments"), figures = listOf(0.0))) shouldBe null
            accept(proposal(listOf("000 000 clients"), figures = listOf(0.0))) shouldBe null
            accept(proposal(listOf("5 TB"), figures = listOf(5.0))) shouldBe null
        }

        "takes no figure from digits that follow a letter, and does from digits before a unit" {
            val named = said("We moved B2B uploads to S3 in 300ms.")
            val quoted = listOf("B2B uploads to S3 in 300ms")

            FactQuoteVerificationPolicy().accept(proposal(quoted, figures = listOf(2.0)), named, context) shouldBe null
            FactQuoteVerificationPolicy().accept(proposal(quoted, figures = listOf(3.0)), named, context) shouldBe null
            FactQuoteVerificationPolicy().accept(proposal(quoted, figures = listOf(300.0)), named, context)
                .shouldNotBeNull()
        }

        "refuses a number written in words" {
            accept(proposal(listOf("Three teams joined"), figures = listOf(3.0))) shouldBe null
        }

        "drops a skill the product does not know" {
            val withUnknown = proposal(listOf(QUEUE), skills = listOf("juggling", "kotlin"))

            accept(withUnknown) shouldBe accept(proposal(listOf(QUEUE), skills = listOf("kotlin")))
        }

        "refuses a proposal with no text" {
            accept(proposal(listOf(QUEUE), text = "")) shouldBe null
            accept(proposal(listOf(QUEUE), text = "   ")) shouldBe null
        }

        "refuses a text longer than 400 characters" {
            accept(proposal(listOf(QUEUE), text = "a".repeat(400))).shouldNotBeNull()
            accept(proposal(listOf(QUEUE), text = "a".repeat(401))) shouldBe null
        }
    }

    private fun accept(proposed: ProposedExperienceFact): ExperienceFact? =
        FactQuoteVerificationPolicy().accept(proposed, entry, context)

    private fun said(words: String): ExperienceEntry = ExperienceEntry.restore(
        ENTRY,
        ADA,
        words,
        ExperienceEntryInputChannel.Typed,
        AT,
        ExperienceEntryProcessingState.Processed,
    )

    @Suppress("LongParameterList") // The parts of a proposal a case varies.
    private fun proposal(
        quotes: List<String>,
        text: String = "Built a queue",
        figures: List<Double> = emptyList(),
        skills: List<String> = emptyList(),
    ): ProposedExperienceFact =
        ProposedExperienceFact(ExperienceFactCategory.Project, text, quotes, figures, listOf("Kafka"), skills)
}
