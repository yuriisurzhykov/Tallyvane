package tallyvane.experience.domain.fact

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.string.shouldNotContain
import tallyvane.experience.domain.entry.TextFragmentPosition
import kotlin.uuid.Uuid

private val ADA = Uuid.parse("00000000-0000-7000-8000-0000000000a1")
private val BOB = Uuid.parse("00000000-0000-7000-8000-0000000000a2")
private val ENTRY = Uuid.parse("00000000-0000-7000-8000-0000000000b1")
private val FACT = Uuid.parse("00000000-0000-7000-8000-0000000000c1")
private val NEWER = Uuid.parse("00000000-0000-7000-8000-0000000000c2")
private val FIRST_QUOTE = ExperienceFactQuote(ENTRY, "built the queue", TextFragmentPosition(2, 17))
private val SECOND_QUOTE = ExperienceFactQuote(ENTRY, "in Kotlin", TextFragmentPosition(18, 27))

class ExperienceFactSpec : StringSpec() {
    private val fact = ExperienceFact.restore(
        FACT,
        ADA,
        null,
        ExperienceFactCategory.Project,
        "Built a payment queue",
        emptyList(),
        listOf("Kotlin"),
        listOf("kotlin"),
        listOf(FIRST_QUOTE, SECOND_QUOTE),
        null,
    )

    init {
        "is live until it is replaced" {
            val replaced = fact.replacedBy(NEWER)

            fact.isLive() shouldBe true
            replaced.isLive() shouldBe false
            replaced.id() shouldBe FACT
            replaced shouldNotBe fact
        }

        "can be placed at a workplace and stays itself otherwise" {
            val placed = fact.placedAt(NEWER)

            placed shouldBe ExperienceFact.restore(
                FACT,
                ADA,
                NEWER,
                ExperienceFactCategory.Project,
                "Built a payment queue",
                emptyList(),
                listOf("Kotlin"),
                listOf("kotlin"),
                listOf(FIRST_QUOTE, SECOND_QUOTE),
                null,
            )
        }

        "says the same text whatever the case" {
            fact.says("built a PAYMENT queue") shouldBe true
            fact.says("Built a payment dashboard") shouldBe false
        }

        "belongs to its account and to no other" {
            fact.isOf(ADA) shouldBe true
            fact.isOf(BOB) shouldBe false
        }

        "tells a record the fact and then its quotes in their order" {
            val told = mutableListOf<String>()

            fact.writeTo(
                object : ExperienceFact.Record {
                    override fun fact(
                        id: Uuid,
                        account: Uuid,
                        workplaceId: Uuid?,
                        category: ExperienceFactCategory,
                        text: String,
                        figures: List<Double>,
                        technologies: List<String>,
                        skills: List<String>,
                        replacedBy: Uuid?,
                    ) {
                        told.add(text)
                    }

                    override fun quote(entryId: Uuid, fragment: String, position: TextFragmentPosition) {
                        told.add(fragment)
                    }
                },
            )

            told shouldBe listOf("Built a payment queue", "built the queue", "in Kotlin")
        }

        "never shows the person's words in its own text" {
            fact.toString() shouldNotContain "queue"
            FIRST_QUOTE.toString() shouldNotContain "queue"
        }
    }
}
