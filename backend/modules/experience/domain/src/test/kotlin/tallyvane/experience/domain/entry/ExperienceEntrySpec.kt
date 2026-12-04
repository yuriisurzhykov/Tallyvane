package tallyvane.experience.domain.entry

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldNotContain
import tallyvane.platform.kernel.UntrustedText
import kotlin.time.Instant
import kotlin.uuid.Uuid

private val ADA = Uuid.parse("00000000-0000-7000-8000-0000000000a1")
private val BOB = Uuid.parse("00000000-0000-7000-8000-0000000000a2")
private val ENTRY = Uuid.parse("00000000-0000-7000-8000-0000000000b1")
private val AT = Instant.parse("2026-03-01T10:00:00Z")
private const val TOLD = "I built the queue. I built the dashboard."
private const val FIGURES = "Cut 300 payments to 1.5 of 2 000 000, then 00 payments."

class ExperienceEntrySpec : StringSpec() {
    private val entry = said(TOLD)

    private fun said(words: String): ExperienceEntry = ExperienceEntry.restore(
        ENTRY,
        ADA,
        words,
        ExperienceEntryInputChannel.Typed,
        AT,
        ExperienceEntryProcessingState.Processed,
    )

    init {
        "finds where a fragment first stands in the words" {
            entry.positionOf("I built") shouldBe TextFragmentPosition(0, 7)
            entry.positionOf("the dashboard") shouldBe TextFragmentPosition(27, 40)
        }

        "finds nothing for a fragment the words do not contain letter for letter" {
            entry.positionOf("I built the pipeline") shouldBe null
            entry.positionOf("i built the queue") shouldBe null
        }

        "finds nothing for a blank fragment" {
            entry.positionOf("") shouldBe null
            entry.positionOf(" ") shouldBe null
        }

        "finds a fragment only where it starts and ends on whole words" {
            entry.positionOf("uilt the queue") shouldBe null
            entry.positionOf("I built the dash") shouldBe null
            said(FIGURES).positionOf("00 payments") shouldBe TextFragmentPosition(43, 54)
        }

        "finds no fragment whose edge goes through a decimal or a grouped number" {
            val figures = said(FIGURES)

            figures.positionOf("5 of") shouldBe null
            figures.positionOf("to 1") shouldBe null
            figures.positionOf("000 000") shouldBe null
            figures.positionOf("of 2") shouldBe null
            figures.positionOf("1.5 of 2 000 000") shouldBe TextFragmentPosition(20, 36)
        }

        "is read by the model until it is marked as not read" {
            entry.notProcessed() shouldBe ExperienceEntry.restore(
                ENTRY,
                ADA,
                TOLD,
                ExperienceEntryInputChannel.Typed,
                AT,
                ExperienceEntryProcessingState.NotProcessed,
            )
        }

        "belongs to the account that said it and to no other" {
            entry.isOf(ADA) shouldBe true
            entry.isOf(BOB) shouldBe false
        }

        "keeps the words as they were cleaned when recorded" {
            val words = checkNotNull(UntrustedText.of("  $TOLD  "))

            ExperienceEntry.recorded(ENTRY, ADA, words, ExperienceEntryInputChannel.Typed, AT) shouldBe entry
        }

        "never shows the words in its own text" {
            entry.toString() shouldNotContain "queue"
        }
    }
}
