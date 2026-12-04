package tallyvane.experience.application

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import tallyvane.experience.application.ExperienceApplicationWorld.Companion.ADA
import tallyvane.experience.application.ExperienceApplicationWorld.Companion.EVE
import tallyvane.experience.application.published.PublishedWorkExperienceQuery
import tallyvane.experience.contract.model.ExperienceFactView
import tallyvane.experience.contract.model.WorkExperienceView
import tallyvane.experience.contract.model.WorkplaceView
import tallyvane.experience.domain.declaration.DeclaredMissingExperience
import tallyvane.experience.domain.entry.ExperienceEntry
import tallyvane.experience.domain.entry.ExperienceEntryInputChannel
import tallyvane.experience.domain.entry.ExperienceEntryProcessingState
import tallyvane.experience.domain.entry.TextFragmentPosition
import tallyvane.experience.domain.fact.ExperienceFact
import tallyvane.experience.domain.fact.ExperienceFactCategory
import tallyvane.experience.domain.fact.ExperienceFactQuote
import kotlin.time.Instant
import kotlin.uuid.Uuid

private val EARLIER: Instant = Instant.parse("2026-12-01T09:00:00Z")
private val LATER: Instant = Instant.parse("2026-12-02T09:00:00Z")
private val FIRST_ENTRY: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000e1")
private val SECOND_ENTRY: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000e2")
private val OLDER_FACT: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000f1")
private val NEWER_FACT: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000f2")
private val REPLACED_FACT: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000f3")

private const val WORDS = "I cut the delay to 5 seconds with Kafka."

private fun ExperienceApplicationWorld.query() = PublishedWorkExperienceQuery(repositories, declarations)

private fun ExperienceApplicationWorld.entry(id: Uuid, saidAt: Instant) = entries.save(
    ExperienceEntry.restore(
        id,
        ADA,
        WORDS,
        ExperienceEntryInputChannel.Typed,
        saidAt,
        ExperienceEntryProcessingState.Processed,
    ),
)

private fun result(id: Uuid, entryId: Uuid, workplaceId: Uuid?, replacedBy: Uuid? = null) = ExperienceFact.restore(
    id,
    ADA,
    workplaceId,
    ExperienceFactCategory.Result,
    "Cut the delay",
    listOf(5.0),
    listOf("Kafka"),
    listOf("architecture"),
    listOf(
        ExperienceFactQuote(entryId, "5 seconds", TextFragmentPosition(19, 28)),
        ExperienceFactQuote(entryId, "with Kafka", TextFragmentPosition(29, 39)),
    ),
    replacedBy,
)

private fun shown(id: Uuid, workplaceId: Uuid?, saidAt: Instant) = ExperienceFactView(
    id,
    workplaceId,
    "result",
    "Cut the delay",
    listOf("5 seconds", "with Kafka"),
    listOf("Kafka"),
    listOf(5.0),
    listOf("architecture"),
    saidAt,
)

class PublishedWorkExperienceQuerySpec :
    StringSpec({
        "answers an account that has told nothing with an empty view" {
            val world = ExperienceApplicationWorld()

            world.query().experienceOf(ADA) shouldBe WorkExperienceView(emptyList(), emptyList(), emptyList(), 0)
            world.query().revisionOf(ADA) shouldBe 0
        }

        "gives the latest workplace first, and live facts and topics in the order they were said" {
            val world = ExperienceApplicationWorld()
            val unknown = world.workplace("Initech")
            val old = world.workplace("Acme", position = "Intern", started = "2015-01")
            val current = world.workplace("Globex", started = "2021-01")
            world.entry(FIRST_ENTRY, EARLIER)
            world.entry(SECOND_ENTRY, LATER)
            world.facts.save(
                listOf(
                    result(NEWER_FACT, SECOND_ENTRY, null),
                    result(REPLACED_FACT, FIRST_ENTRY, old.id(), replacedBy = NEWER_FACT),
                    result(OLDER_FACT, FIRST_ENTRY, current.id()),
                ),
            )
            world.declarations.add(DeclaredMissingExperience(ADA, "Terraform", LATER))
            world.declarations.add(DeclaredMissingExperience(ADA, "Kubernetes", EARLIER))
            world.facts.advanceRevision(ADA)

            world.query().experienceOf(ADA) shouldBe WorkExperienceView(
                listOf(
                    WorkplaceView(current.id(), "Globex", null, "2021-01", null),
                    WorkplaceView(old.id(), "Acme", "Intern", "2015-01", null),
                    WorkplaceView(unknown.id(), "Initech", null, null, null),
                ),
                listOf(shown(OLDER_FACT, current.id(), EARLIER), shown(NEWER_FACT, null, LATER)),
                listOf("Kubernetes", "Terraform"),
                1,
            )
            world.query().revisionOf(ADA) shouldBe 1
        }

        "shows nothing of another account" {
            val world = ExperienceApplicationWorld()
            world.workplace("Acme")
            world.entry(FIRST_ENTRY, EARLIER)
            world.facts.save(listOf(result(OLDER_FACT, FIRST_ENTRY, null)))
            world.declarations.add(DeclaredMissingExperience(ADA, "Kubernetes", EARLIER))
            world.facts.advanceRevision(ADA)

            world.query().experienceOf(EVE) shouldBe WorkExperienceView(emptyList(), emptyList(), emptyList(), 0)
        }
    })
