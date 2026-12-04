package tallyvane.experience.application

import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.shouldBe
import tallyvane.catalog.contract.SkillCatalogFake
import tallyvane.experience.application.ExperienceApplicationWorld.Companion.ADA
import tallyvane.experience.application.ExperienceApplicationWorld.Companion.EVE
import tallyvane.experience.application.ExperienceApplicationWorld.Companion.NOW
import tallyvane.experience.application.ExperienceApplicationWorld.Companion.fact
import tallyvane.experience.application.ExperienceApplicationWorld.Companion.place
import tallyvane.experience.application.model.ExperienceEntrySnapshot
import tallyvane.experience.application.model.ExperienceExtractionOutcome
import tallyvane.experience.application.model.ExperienceFactSnapshot
import tallyvane.experience.application.published.PublishedWorkExperienceRecordingCommand
import tallyvane.experience.contract.event.WorkExperienceChangedEvent
import tallyvane.experience.contract.model.ExperienceRecordingDraftView
import tallyvane.experience.contract.model.ExperienceRecordingRequestView
import tallyvane.experience.domain.entry.ExperienceEntryProcessingState
import tallyvane.platform.kernel.ClockFake
import tallyvane.platform.kernel.UntrustedText
import kotlin.time.Instant
import kotlin.uuid.Uuid

private const val WORDS = "I wrote the billing system and I mentored two people."
private const val BILLING = "I wrote the billing system"
private const val MENTORING = "I mentored two people"

private val KEPT_AT: Instant = Instant.parse("2026-12-04T10:00:00Z")
private val UNKNOWN: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000ff")

// The command is given a later clock than the flow, so that the time of reading and of keeping can be told apart.
private fun ExperienceApplicationWorld.command() =
    PublishedWorkExperienceRecordingCommand(flow, SkillCatalogFake(), ids, ClockFake(KEPT_AT))

private fun request(workplaceId: Uuid? = null, channel: String = "requirement_answer") =
    ExperienceRecordingRequestView(ADA, checkNotNull(UntrustedText.of(WORDS)), channel, "Billing", workplaceId)

private suspend fun ExperienceApplicationWorld.draft(workplaceId: Uuid? = null): ExperienceRecordingDraftView =
    command().prepareRecording(request(workplaceId))

private fun ExperienceApplicationWorld.kept(): List<Pair<Uuid, Uuid?>> = facts.liveOfAccount(ADA)
    .map { ExperienceFactSnapshot.of(it) }
    .map { it.id to it.workplaceId }

private fun ExperienceApplicationWorld.saidAt(): Instant =
    ExperienceEntrySnapshot.of(entries.ofAccount(ADA).single()).saidAt

class PublishedWorkExperienceRecordingCommandSpec :
    StringSpec({
        "reads the words without keeping anything or opening a transaction" {
            val world = ExperienceApplicationWorld()
            world.hearsAt(place("Acme", fact(BILLING)))

            world.draft().modelStatus shouldBe "heard"

            world.extractor.requests.single().topic shouldBe "Billing"
            world.entries.ofAccount(ADA).shouldBeEmpty()
            world.workplaces.ofAccount(ADA).shouldBeEmpty()
            world.facts.liveOfAccount(ADA).shouldBeEmpty()
            world.transactions.endings.shouldBeEmpty()
        }

        "shows only the facts whose quotes hold, each under the place its words name" {
            val world = ExperienceApplicationWorld()
            world.extractor.answers(
                ExperienceExtractionOutcome.Extracted(
                    listOf(
                        place("Acme", fact(BILLING), fact("I led forty people"), started = "2020-01"),
                        place(null, fact(MENTORING)),
                    ),
                    emptyList(),
                ),
            )

            val draft = world.draft()

            val acme = draft.workplaces.single()
            (acme.company to acme.startedMonth) shouldBe ("Acme" to "2020-01")
            draft.facts.map { it.quotes to it.workplaceId } shouldBe
                listOf(listOf(BILLING) to acme.id, listOf(MENTORING) to null)
            draft.facts.map { it.category to it.saidAt } shouldBe listOf("project" to NOW, "project" to NOW)
        }

        "drops a repeat within a draft, and shows no more than twenty facts" {
            val world = ExperienceApplicationWorld()
            world.hears(fact(BILLING), fact(BILLING))
            world.draft().facts shouldHaveSize 1

            world.hears(*Array(25) { fact(BILLING, text = "Fact $it") })
            world.draft().facts shouldHaveSize 20
        }

        "counts the open workplace when it looks for repeats" {
            val world = ExperienceApplicationWorld()
            val open = world.workplace("Globex")
            world.extractor.answers(
                ExperienceExtractionOutcome.Extracted(listOf(place("Acme", fact(BILLING))), listOf(fact(BILLING))),
            )

            world.draft().facts shouldHaveSize 1

            val draft = world.draft(open.id())
            draft.facts shouldHaveSize 2
            draft.facts.last().workplaceId shouldBe null
        }

        "keeps the entry and the facts under the ids of the draft, in the caller's transaction" {
            val world = ExperienceApplicationWorld()
            world.hearsAt(place("Acme", fact(BILLING)), place("Globex", fact(BILLING)))
            val draft = world.draft()

            world.command().keepRecording(draft)

            world.entries.ofAccount(ADA).map { it.id() } shouldBe listOf(draft.entryId)
            world.processingStates() shouldBe listOf(ExperienceEntryProcessingState.Processed)
            val places = world.workplaces.ofAccount(ADA).map { it.id() }
            world.kept() shouldContainExactlyInAnyOrder draft.facts.map { it.id }.zip(places)
            world.events.events shouldBe listOf(WorkExperienceChangedEvent(ADA, 1, NOW))
            world.transactions.endings.shouldBeEmpty()
        }

        "files into the workplace already known, whatever id the draft gave it" {
            val world = ExperienceApplicationWorld()
            val acme = world.workplace("Acme")
            world.hearsAt(place("acme", fact(BILLING)))
            val draft = world.draft()

            world.command().keepRecording(draft)

            world.workplaces.ofAccount(ADA).map { it.id() } shouldBe listOf(acme.id())
            world.kept() shouldBe listOf(draft.facts.single().id to acme.id())
        }

        "drops at keeping a fact that is already kept, and announces nothing" {
            val world = ExperienceApplicationWorld()
            world.hears(fact(BILLING))
            world.command().keepRecording(world.draft())
            val again = world.draft()

            world.command().keepRecording(again)

            again.facts shouldHaveSize 1
            world.kept() shouldHaveSize 1
            world.entries.ofAccount(ADA) shouldHaveSize 2
            world.events.events shouldHaveSize 1
        }

        "announces a draft that only names a new workplace, and not the same one again" {
            val world = ExperienceApplicationWorld()
            world.hearsAt(place("Acme"))

            world.command().keepRecording(world.draft())
            world.command().keepRecording(world.draft())

            world.events.events shouldBe listOf(WorkExperienceChangedEvent(ADA, 1, NOW))
        }

        "gives the facts that name no place to the open workplace" {
            val world = ExperienceApplicationWorld()
            val open = world.workplace("Globex")
            world.hears(fact(BILLING))
            val draft = world.draft(open.id())

            world.command().keepRecording(draft)

            world.kept() shouldBe listOf(draft.facts.single().id to open.id())
        }

        "does not use an open workplace that is unknown or another account's" {
            val world = ExperienceApplicationWorld()
            val hers = world.workplace("Globex", account = EVE)

            listOf(hers.id() to BILLING, UNKNOWN to MENTORING).forEach { (workplaceId, quote) ->
                world.hears(fact(quote))
                world.command().keepRecording(world.draft(workplaceId))
            }

            world.kept().map { it.second } shouldBe listOf(null, null)
            world.workplaces.ofAccount(EVE) shouldBe listOf(hers)
        }

        "says the entry was said when its facts were" {
            val world = ExperienceApplicationWorld()
            world.hears(fact(BILLING))

            world.command().keepRecording(world.draft())

            world.saidAt() shouldBe NOW
        }

        "keeps words the model did not read as not processed, said at the time of keeping" {
            listOf(
                ExperienceExtractionOutcome.Unavailable() to "unavailable",
                ExperienceExtractionOutcome.OverBudget() to "over_budget",
            ).forEach { (outcome, status) ->
                val world = ExperienceApplicationWorld()
                world.extractor.answers(outcome)
                val draft = world.draft()

                world.command().keepRecording(draft)

                draft.modelStatus shouldBe status
                draft.facts.shouldBeEmpty()
                draft.workplaces.shouldBeEmpty()
                world.entries.ofAccount(ADA).map { it.id() } shouldBe listOf(draft.entryId)
                world.processingStates() shouldBe listOf(ExperienceEntryProcessingState.NotProcessed)
                world.saidAt() shouldBe KEPT_AT
                world.events.events.shouldBeEmpty()
            }
        }

        "takes a channel it does not know as a mistake of the caller" {
            val world = ExperienceApplicationWorld()

            shouldThrow<IllegalStateException> { world.command().prepareRecording(request(channel = "telepathy")) }

            world.extractor.requests.shouldBeEmpty()
        }
    })
