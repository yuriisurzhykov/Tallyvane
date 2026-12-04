package tallyvane.experience.application

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import tallyvane.experience.application.ExperienceApplicationWorld.Companion.ADA
import tallyvane.experience.application.ExperienceApplicationWorld.Companion.EVE
import tallyvane.experience.application.ExperienceApplicationWorld.Companion.NOW
import tallyvane.experience.application.ExperienceApplicationWorld.Companion.fact
import tallyvane.experience.application.ExperienceApplicationWorld.Companion.place
import tallyvane.experience.application.model.ExperienceExtractionOutcome
import tallyvane.experience.application.model.ExperienceFactSnapshot
import tallyvane.experience.application.model.FollowUpQuestionOutcome
import tallyvane.experience.application.model.FollowUpQuestionView
import tallyvane.experience.application.model.WorkplaceSnapshot
import tallyvane.experience.application.usecase.record.ExperienceWordsSource
import tallyvane.experience.application.usecase.record.RecordWorkExperienceFromWordsOutcome
import tallyvane.experience.application.usecase.record.RecordWorkExperienceFromWordsOutcome.Failed
import tallyvane.experience.application.usecase.record.RecordWorkExperienceFromWordsRequest
import tallyvane.experience.contract.event.WorkExperienceChangedEvent
import tallyvane.experience.domain.entry.ExperienceEntryProcessingState
import tallyvane.experience.domain.fact.ExperienceFactCategory
import tallyvane.experience.domain.workplace.WorkMonth
import tallyvane.platform.kernel.UntrustedText
import kotlin.uuid.Uuid

private const val WORDS = "I rewrote the payments service."
private const val QUOTE = "I rewrote the payments service"

private fun RecordWorkExperienceFromWordsOutcome.recorded(): RecordWorkExperienceFromWordsOutcome.Recorded =
    shouldBeInstanceOf<RecordWorkExperienceFromWordsOutcome.Recorded>()

private fun ExperienceApplicationWorld.places(): List<Uuid?> =
    facts.liveOfAccount(ADA).map { ExperienceFactSnapshot.of(it).workplaceId }

private suspend fun ExperienceApplicationWorld.recordThrough(channel: String, detail: String?) = recording.record(
    RecordWorkExperienceFromWordsRequest(ADA, WORDS, ExperienceWordsSource(channel, detail, null, null)),
)

class RecordWorkExperienceFromWordsSpec :
    StringSpec({
        "keeps the words and the facts that hold in them in one transaction" {
            val world = ExperienceApplicationWorld()
            world.hears(fact(QUOTE))

            val added = world.record(WORDS).recorded().addedFacts

            added.map { it.quote to it.channel } shouldBe listOf(QUOTE to "typed")
            world.processingStates() shouldBe listOf(ExperienceEntryProcessingState.Processed)
            world.events.events shouldBe listOf(WorkExperienceChangedEvent(ADA, 1, NOW))
            world.commits() shouldBe 1
        }

        "adds nothing for a quote that was never said, and announces nothing" {
            val world = ExperienceApplicationWorld()
            world.hears(fact("I led forty people"))

            val recorded = world.record(WORDS).recorded()

            recorded.addedFacts.shouldBeEmpty()
            recorded.followUpQuestion shouldBe null
            world.entries.ofAccount(ADA) shouldHaveSize 1
            world.events.events.shouldBeEmpty()
        }

        "keeps the words as not processed when the model is unavailable" {
            val world = ExperienceApplicationWorld()
            world.extractor.answers(ExperienceExtractionOutcome.Unavailable())

            world.record(WORDS) shouldBe Failed.ModelUnavailable()

            world.processingStates() shouldBe listOf(ExperienceEntryProcessingState.NotProcessed)
            world.commits() shouldBe 1
            world.events.events.shouldBeEmpty()
            world.questions.requests.shouldBeEmpty()
        }

        "keeps the words as not processed when the day's limit is spent" {
            val world = ExperienceApplicationWorld()
            world.extractor.answers(ExperienceExtractionOutcome.OverBudget())

            world.record(WORDS) shouldBe Failed.BudgetSpent()

            world.processingStates() shouldBe listOf(ExperienceEntryProcessingState.NotProcessed)
            world.commits() shouldBe 1
        }

        "refuses words that are blank or too long and keeps nothing" {
            val world = ExperienceApplicationWorld()

            world.record("   ") shouldBe Failed.EmptyWords()
            world.record("a".repeat(UntrustedText.LIMIT + 1)) shouldBe Failed.TooLongWords()

            world.extractor.requests.shouldBeEmpty()
            world.entries.ofAccount(ADA).shouldBeEmpty()
            world.commits() shouldBe 0
        }

        "refuses a channel and a question it does not know" {
            val world = ExperienceApplicationWorld()

            world.recordThrough("telepathy", null) shouldBe Failed.UnknownChannel()
            world.recordThrough("typed", "salary") shouldBe Failed.UnknownDetail()

            world.extractor.requests.shouldBeEmpty()
            world.commits() shouldBe 0
        }

        "does not see another account's workplace or entry" {
            val world = ExperienceApplicationWorld()
            val hers = world.workplace("Acme", account = EVE)
            world.hears(fact(QUOTE))
            world.record(WORDS, account = EVE)
            val herEntry = world.entries.ofAccount(EVE).single()
            val kept = world.commits()

            world.record(WORDS, workplaceId = hers.id()) shouldBe Failed.UnknownWorkplace()
            world.record(WORDS, answeringEntryId = herEntry.id()) shouldBe Failed.UnknownEntry()

            world.entries.ofAccount(ADA).shouldBeEmpty()
            world.extractor.requests shouldHaveSize 1
            world.commits() shouldBe kept
        }

        "does not add a fact that is said again" {
            val world = ExperienceApplicationWorld()
            world.hears(fact(QUOTE))
            world.record(WORDS)

            world.record(WORDS).recorded().addedFacts.shouldBeEmpty()

            world.facts.liveOfAccount(ADA) shouldHaveSize 1
            world.events.events shouldHaveSize 1
        }

        "asks one question, in the words of the model, about the first detail still missing" {
            val world = ExperienceApplicationWorld()
            world.hears(fact(QUOTE))
            world.questions.answers(FollowUpQuestionOutcome.Question("Where was that?"))

            val question = world.record(WORDS).recorded().followUpQuestion

            val entry = world.entries.ofAccount(ADA).single()
            question shouldBe FollowUpQuestionView("company", "Where was that?", entry.id(), null)
            world.questions.requests shouldHaveSize 1
        }

        "asks the prepared question when the model has none of its own" {
            val world = ExperienceApplicationWorld()
            world.hears(fact(QUOTE))

            world.record(WORDS).recorded().followUpQuestion?.text shouldBe "Which company was this at?"
        }

        "asks nothing when the model sees nothing to ask" {
            val world = ExperienceApplicationWorld()
            world.hears(fact(QUOTE))
            world.questions.answers(FollowUpQuestionOutcome.NothingToAsk())

            world.record(WORDS).recorded().followUpQuestion shouldBe null
        }

        "asks about the period of the workplace the words name" {
            val world = ExperienceApplicationWorld()
            world.hearsAt(place("Acme", fact(QUOTE)))

            val question = world.record(WORDS).recorded().followUpQuestion

            question?.detail shouldBe "period"
            question?.workplaceId shouldBe world.workplaces.ofAccount(ADA).single().id()
        }

        "tells the model which question the words answer, and asks only what comes after it" {
            val world = ExperienceApplicationWorld()
            world.hearsAt(place("Acme", fact(QUOTE)))

            val question = world.record(WORDS, answeringDetail = "period").recorded().followUpQuestion

            world.extractor.requests.single().topic shouldBe
                "Which month and year did you start there, and when did you finish?"
            question?.detail shouldBe "measurable_outcome"
        }

        "asks what the person did when the words only describe the place" {
            val world = ExperienceApplicationWorld()
            val described = fact(QUOTE, category = ExperienceFactCategory.Workplace)
            world.hearsAt(place("Acme", described, started = "2020-01"))

            world.record(WORDS).recorded().followUpQuestion?.detail shouldBe "personal_contribution"
        }

        "moves the unplaced facts of the answered entry to the one place the answer names" {
            val world = ExperienceApplicationWorld()
            world.hears(fact(QUOTE))
            world.record(WORDS)
            val answered = world.entries.ofAccount(ADA).single()
            world.hearsAt(place("Acme"))

            val recorded = world.record("At Acme.", answeringDetail = "company", answeringEntryId = answered.id())
                .recorded()

            val acme = world.workplaces.ofAccount(ADA).single()
            recorded.addedFacts.shouldBeEmpty()
            recorded.followUpQuestion?.detail shouldBe "period"
            world.places() shouldBe listOf(acme.id())
            world.events.events.last() shouldBe WorkExperienceChangedEvent(ADA, 2, NOW)
        }

        "moves nothing when the answer names several places" {
            val world = ExperienceApplicationWorld()
            world.hears(fact(QUOTE))
            world.record(WORDS)
            val answered = world.entries.ofAccount(ADA).single()
            world.hearsAt(place("Acme"), place("Globex"))

            world.record("At Acme and Globex.", answeringEntryId = answered.id())

            world.places() shouldBe listOf(null)
            // The two new places are a change of their own.
            world.events.events shouldHaveSize 2
        }

        "announces words that only name a new workplace" {
            val world = ExperienceApplicationWorld()
            world.hearsAt(place("Acme"))

            world.record("I worked at Acme.").recorded().addedFacts.shouldBeEmpty()

            world.events.events shouldBe listOf(WorkExperienceChangedEvent(ADA, 1, NOW))
        }

        "announces words that only add dates to a known workplace" {
            val world = ExperienceApplicationWorld()
            world.workplace("Acme")
            world.hearsAt(place("Acme", started = "2020-01"))

            world.record("I joined Acme in January 2020.")

            world.events.events shouldBe listOf(WorkExperienceChangedEvent(ADA, 1, NOW))
        }

        "announces nothing when the words say nothing new about a workplace" {
            val world = ExperienceApplicationWorld()
            world.workplace("Acme", started = "2020-01")
            world.hearsAt(place("acme", started = "2021-05"))

            world.record("I worked at Acme.")

            world.events.events.shouldBeEmpty()
            world.facts.revisionOf(ADA) shouldBe 0
        }

        "fills the asked workplace with dates heard with no place named" {
            val world = ExperienceApplicationWorld()
            val acme = world.workplace("Acme")
            world.hearsAt(place(null, started = "2020-01"))

            world.record("Since January 2020.", workplaceId = acme.id(), answeringDetail = "period")

            val kept = world.workplaces.ofAccount(ADA).single()
            WorkplaceSnapshot.of(kept).period.startedMonth shouldBe WorkMonth.ofMonth(2020, 1)
            world.events.events shouldHaveSize 1
        }

        "refines a start known only by its year when the answer to the period question names the month" {
            val world = ExperienceApplicationWorld()
            val acme = world.workplace("Acme", started = "2020")
            world.hearsAt(place(null, started = "2020-03"))

            world.record("Since March 2020.", workplaceId = acme.id(), answeringDetail = "period")

            val kept = world.workplaces.ofAccount(ADA).single()
            WorkplaceSnapshot.of(kept).period.startedMonth shouldBe WorkMonth.ofMonth(2020, 3)
        }

        "fills a workplace known by its position when asked for the company" {
            val world = ExperienceApplicationWorld()
            val developer = world.workplace(null, position = "Developer")
            world.hearsAt(place("Acme"))

            world.record("It was Acme.", workplaceId = developer.id(), answeringDetail = "company")

            val kept = world.workplaces.ofAccount(ADA).single()
            kept.id() shouldBe developer.id()
            WorkplaceSnapshot.of(kept).company shouldBe "Acme"
        }
    })
