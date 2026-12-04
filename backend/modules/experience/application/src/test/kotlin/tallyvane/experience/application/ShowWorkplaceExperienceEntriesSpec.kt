package tallyvane.experience.application

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import tallyvane.experience.application.ExperienceApplicationWorld.Companion.ADA
import tallyvane.experience.application.ExperienceApplicationWorld.Companion.EVE
import tallyvane.experience.application.ExperienceApplicationWorld.Companion.fact
import tallyvane.experience.application.ExperienceApplicationWorld.Companion.place
import tallyvane.experience.application.usecase.showworkplaceentries.ShowWorkplaceExperienceEntriesOutcome
import tallyvane.experience.application.usecase.showworkplaceentries.ShowWorkplaceExperienceEntriesRequest
import tallyvane.experience.application.usecase.showworkplaceentries.ShowWorkplaceExperienceEntriesUseCase
import tallyvane.experience.domain.entry.TextFragmentPosition
import kotlin.uuid.Uuid

private const val WORDS = "I wrote the billing system and I mentored two people."
private const val BILLING = "I wrote the billing system"
private const val MENTORING = "I mentored two people"

private suspend fun ExperienceApplicationWorld.entriesOf(workplaceId: Uuid): ShowWorkplaceExperienceEntriesOutcome =
    ShowWorkplaceExperienceEntriesUseCase.ShowWorkplaceExperienceEntries(repositories, transactions)
        .show(ShowWorkplaceExperienceEntriesRequest(ADA, workplaceId))

class ShowWorkplaceExperienceEntriesSpec :
    StringSpec({
        "shows the words the facts of the workplace quote, with every quoted place marked" {
            val world = ExperienceApplicationWorld()
            world.hearsAt(place("Acme", fact(MENTORING), fact(BILLING)))
            world.record(WORDS)
            val acme = world.workplaces.ofAccount(ADA).single()
            world.hearsAt(place("Globex", fact(BILLING)))
            world.record(WORDS)

            val entries = world.entriesOf(acme.id())
                .shouldBeInstanceOf<ShowWorkplaceExperienceEntriesOutcome.Shown>()
                .entries

            val mentoringStart = WORDS.indexOf(MENTORING)
            entries.map { it.words to it.channel } shouldBe listOf(WORDS to "typed")
            entries.single().highlights shouldBe listOf(
                TextFragmentPosition(0, BILLING.length),
                TextFragmentPosition(mentoringStart, mentoringStart + MENTORING.length),
            )
        }

        "does not see another account's workplace" {
            val world = ExperienceApplicationWorld()
            val hers = world.workplace("Acme", account = EVE)

            world.entriesOf(hers.id()) shouldBe ShowWorkplaceExperienceEntriesOutcome.Failed.UnknownWorkplace()
            world.commits() shouldBe 0
        }
    })
