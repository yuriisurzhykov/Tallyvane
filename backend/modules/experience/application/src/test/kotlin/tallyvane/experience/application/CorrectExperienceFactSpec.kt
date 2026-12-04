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
import tallyvane.experience.application.usecase.correct.CorrectExperienceFactOutcome
import tallyvane.experience.application.usecase.correct.CorrectExperienceFactOutcome.Failed
import tallyvane.experience.application.usecase.correct.CorrectExperienceFactRequest
import tallyvane.experience.contract.event.WorkExperienceChangedEvent
import tallyvane.experience.domain.entry.ExperienceEntryProcessingState
import tallyvane.experience.domain.fact.ExperienceFact
import tallyvane.platform.kernel.UntrustedText
import kotlin.uuid.Uuid

private const val OLD = "I led a team of five"
private const val NEW = "I led a team of seven"

// A fact of ADA at Acme, as an earlier recording left it.
private suspend fun ExperienceApplicationWorld.told(): ExperienceFact {
    hearsAt(place("Acme", fact(OLD)))
    record(OLD)
    return facts.liveOfAccount(ADA).single()
}

private suspend fun ExperienceApplicationWorld.correct(
    factId: Uuid,
    words: String = NEW,
    account: Uuid = ADA,
): CorrectExperienceFactOutcome = correction.correct(CorrectExperienceFactRequest(account, factId, words))

class CorrectExperienceFactSpec :
    StringSpec({
        "replaces the fact with one that quotes the new words, and keeps the old one as replaced" {
            val world = ExperienceApplicationWorld()
            val old = world.told()
            val commits = world.commits()
            world.hears(fact(NEW))

            val corrected = world.correct(old.id()).shouldBeInstanceOf<CorrectExperienceFactOutcome.Corrected>()

            corrected.fact.quote shouldBe NEW
            corrected.fact.channel shouldBe "fact_correction"
            world.facts.find(old.id())?.isLive() shouldBe false
            world.facts.liveOfAccount(ADA).map { it.id() } shouldBe listOf(corrected.fact.id)
            world.events.events.last() shouldBe WorkExperienceChangedEvent(ADA, 2, NOW)
            world.commits() shouldBe commits + 1
            world.extractor.corrections.single().oldQuote shouldBe OLD
        }

        "keeps the new fact at the old workplace when the words name none" {
            val world = ExperienceApplicationWorld()
            val old = world.told()
            world.hears(fact(NEW))

            world.correct(old.id())

            val kept = world.facts.liveOfAccount(ADA).single()
            ExperienceFactSnapshot.of(kept).workplaceId shouldBe ExperienceFactSnapshot.of(old).workplaceId
        }

        "puts the new fact at another place the words name" {
            val world = ExperienceApplicationWorld()
            val old = world.told()
            world.hearsAt(place("Globex", fact(NEW)))

            world.correct(old.id())

            val kept = world.facts.liveOfAccount(ADA).single()
            val oldPlace = ExperienceFactSnapshot.of(old).workplaceId
            val globex = world.workplaces.ofAccount(ADA).single { it.id() != oldPlace }
            ExperienceFactSnapshot.of(kept).workplaceId shouldBe globex.id()
        }

        "keeps the words and changes nothing when nothing in them holds" {
            val world = ExperienceApplicationWorld()
            val old = world.told()
            world.hears(fact("words never said"))

            world.correct(old.id()) shouldBe Failed.NothingToChange()

            world.facts.liveOfAccount(ADA) shouldBe listOf(old)
            world.processingStates() shouldBe List(2) { ExperienceEntryProcessingState.Processed }
            world.facts.revisionOf(ADA) shouldBe 1
            world.events.events shouldHaveSize 1
        }

        "keeps the words as not processed when the model is unavailable or the limit is spent" {
            val world = ExperienceApplicationWorld()
            val old = world.told()
            val commits = world.commits()

            world.extractor.answers(ExperienceExtractionOutcome.Unavailable())
            world.correct(old.id()) shouldBe Failed.ModelUnavailable()
            world.extractor.answers(ExperienceExtractionOutcome.OverBudget())
            world.correct(old.id()) shouldBe Failed.BudgetSpent()

            world.processingStates().count { it == ExperienceEntryProcessingState.NotProcessed } shouldBe 2
            world.facts.liveOfAccount(ADA) shouldBe listOf(old)
            world.commits() shouldBe commits + 2
        }

        "refuses words that are blank or too long and keeps nothing" {
            val world = ExperienceApplicationWorld()

            world.correct(Uuid.random(), " ") shouldBe Failed.EmptyWords()
            world.correct(Uuid.random(), "a".repeat(UntrustedText.LIMIT + 1)) shouldBe Failed.TooLongWords()

            world.entries.ofAccount(ADA).shouldBeEmpty()
            world.commits() shouldBe 0
        }

        "does not see another account's fact" {
            val world = ExperienceApplicationWorld()
            val old = world.told()
            val commits = world.commits()

            world.correct(old.id(), account = EVE) shouldBe Failed.UnknownFact()

            world.entries.ofAccount(EVE).shouldBeEmpty()
            world.facts.find(old.id()) shouldBe old
            world.extractor.corrections.shouldBeEmpty()
            world.commits() shouldBe commits
        }

        "refuses a fact that was already replaced" {
            val world = ExperienceApplicationWorld()
            val old = world.told()
            world.hears(fact(NEW))
            world.correct(old.id())

            world.correct(old.id()) shouldBe Failed.UnknownFact()
        }

        "keeps the words and replaces nothing when the fact was replaced while the model was asked" {
            val world = ExperienceApplicationWorld()
            val old = world.told()
            world.hears(fact(NEW))
            world.extractor.whileAsked { world.facts.save(listOf(old.replacedBy(Uuid.random()))) }

            world.correct(old.id()) shouldBe Failed.UnknownFact()

            world.entries.ofAccount(ADA) shouldHaveSize 2
            world.facts.liveOfAccount(ADA).shouldBeEmpty()
        }
    })
