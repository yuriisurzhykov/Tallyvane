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

class ExperienceEntrySpec : StringSpec() {
    private val entry = ExperienceEntry.restore(ENTRY, ADA, TOLD, ExperienceEntryInputChannel.Typed, AT)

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
