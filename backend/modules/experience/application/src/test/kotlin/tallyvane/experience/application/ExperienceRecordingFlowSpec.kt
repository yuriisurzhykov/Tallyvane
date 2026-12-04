package tallyvane.experience.application

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.shouldBe
import tallyvane.experience.application.ExperienceApplicationWorld.Companion.ADA
import tallyvane.experience.application.ExperienceApplicationWorld.Companion.fact
import tallyvane.experience.application.ExperienceApplicationWorld.Companion.place
import tallyvane.experience.application.model.ExperienceExtractionOutcome
import tallyvane.experience.application.model.ExperienceFactSnapshot
import tallyvane.experience.application.model.ExperienceRecordingPlacement
import tallyvane.experience.application.model.KeptExperienceRecording
import tallyvane.experience.contract.model.ExperienceRecordingRequestView
import tallyvane.platform.kernel.UntrustedText
import kotlin.uuid.Uuid

private const val WORDS = "I wrote the billing system and I mentored two people."
private const val BILLING = "I wrote the billing system"
private const val MENTORING = "I mentored two people"

private fun request(topic: String? = null): ExperienceRecordingRequestView =
    ExperienceRecordingRequestView(ADA, checkNotNull(UntrustedText.of(WORDS)), "voice", topic, null)

private suspend fun ExperienceApplicationWorld.keep(openWorkplaceId: Uuid? = null): KeptExperienceRecording =
    flow.keep(flow.prepare(request()), ExperienceRecordingPlacement(openWorkplaceId, null, null))

private fun ExperienceApplicationWorld.placed(): List<Pair<String, Uuid?>> = facts.liveOfAccount(ADA)
    .map { ExperienceFactSnapshot.of(it) }
    .map { it.text to it.workplaceId }

class ExperienceRecordingFlowSpec :
    StringSpec({
        "asks the model without keeping anything or opening a transaction" {
            val world = ExperienceApplicationWorld()
            world.hears(fact(BILLING))

            world.flow.prepare(request("A topic"))

            world.extractor.requests.single().topic shouldBe "A topic"
            world.entries.ofAccount(ADA).shouldBeEmpty()
            world.transactions.endings.shouldBeEmpty()
        }

        "keeps the words and nothing else when the model did not read them" {
            val world = ExperienceApplicationWorld()
            world.extractor.answers(ExperienceExtractionOutcome.Unavailable())

            world.keep().addedFacts.shouldBeEmpty()

            world.entries.ofAccount(ADA) shouldHaveSize 1
            world.events.events.shouldBeEmpty()
        }

        "puts a fact under the place its words name, and under the open one where they name none" {
            val world = ExperienceApplicationWorld()
            val open = world.workplace("Globex")
            world.extractor.answers(
                ExperienceExtractionOutcome.Extracted(listOf(place("Acme", fact(BILLING))), listOf(fact(MENTORING))),
            )

            world.keep(open.id())

            val acme = world.workplaces.ofAccount(ADA).single { it.id() != open.id() }
            world.placed() shouldBe listOf(BILLING to acme.id(), MENTORING to open.id())
        }

        "leaves a fact without a workplace when none is named or open, and creates none" {
            val world = ExperienceApplicationWorld()
            world.hearsAt(place(null, fact(BILLING)))

            world.keep()

            world.placed() shouldBe listOf(BILLING to null)
            world.workplaces.ofAccount(ADA).shouldBeEmpty()
        }

        "keeps the same fact at two places, and drops it where it names no place" {
            val world = ExperienceApplicationWorld()
            world.extractor.answers(
                ExperienceExtractionOutcome.Extracted(
                    listOf(place("Acme", fact(BILLING)), place("Globex", fact(BILLING))),
                    listOf(fact(BILLING)),
                ),
            )

            world.keep().addedFacts shouldHaveSize 2
        }

        "files under the match that started last" {
            val world = ExperienceApplicationWorld()
            world.workplace("Acme", position = "Intern", started = "2015-01")
            val latest = world.workplace("Acme", position = "Lead", started = "2021-01")
            world.workplace("Acme", position = "Unknown")
            world.hearsAt(place("acme", fact(BILLING)))

            world.keep()

            world.placed() shouldBe listOf(BILLING to latest.id())
        }

        "adds no more than twenty facts from one recording" {
            val world = ExperienceApplicationWorld()
            world.hears(*Array(25) { fact(BILLING, text = "Fact $it") })

            world.keep().addedFacts shouldHaveSize 20
        }
    })
