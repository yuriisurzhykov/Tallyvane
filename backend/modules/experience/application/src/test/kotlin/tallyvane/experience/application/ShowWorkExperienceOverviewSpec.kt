package tallyvane.experience.application

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import tallyvane.experience.application.ExperienceApplicationWorld.Companion.ADA
import tallyvane.experience.application.ExperienceApplicationWorld.Companion.EVE
import tallyvane.experience.application.ExperienceApplicationWorld.Companion.fact
import tallyvane.experience.application.ExperienceApplicationWorld.Companion.place
import tallyvane.experience.application.model.ExperienceExtractionOutcome
import tallyvane.experience.application.model.WorkExperienceOverviewView
import tallyvane.experience.application.usecase.showoverview.ShowWorkExperienceOverviewOutcome
import tallyvane.experience.application.usecase.showoverview.ShowWorkExperienceOverviewRequest
import tallyvane.experience.application.usecase.showoverview.ShowWorkExperienceOverviewUseCase
import kotlin.uuid.Uuid

private const val WORDS = "I wrote the billing system and I mentored two people."
private const val BILLING = "I wrote the billing system"
private const val MENTORING = "I mentored two people"

private suspend fun ExperienceApplicationWorld.overview(account: Uuid = ADA): WorkExperienceOverviewView =
    ShowWorkExperienceOverviewUseCase.ShowWorkExperienceOverview(repositories, transactions)
        .show(ShowWorkExperienceOverviewRequest(account))
        .shouldBeInstanceOf<ShowWorkExperienceOverviewOutcome.Shown>()
        .overview

class ShowWorkExperienceOverviewSpec :
    StringSpec({
        "shows workplaces latest first with their facts, and the facts that have no workplace" {
            val world = ExperienceApplicationWorld()
            world.workplace("Undated")
            world.workplace("Earlier", started = "2015-03")
            world.extractor.answers(
                ExperienceExtractionOutcome.Extracted(
                    listOf(place("Later", fact(BILLING), started = "2021-06")),
                    listOf(fact(MENTORING)),
                ),
            )
            world.record(WORDS)
            val commits = world.commits()

            val overview = world.overview()

            overview.workplaces.map { it.company } shouldBe listOf("Later", "Earlier", "Undated")
            overview.workplaces.first().startedMonth shouldBe "2021-06"
            overview.workplaces.first().facts.map { it.quote } shouldBe listOf(BILLING)
            overview.withoutWorkplace.map { it.quote to it.category } shouldBe listOf(MENTORING to "project")
            world.commits() shouldBe commits
        }

        "keeps a start said only as a year, shows it as that year and orders it as January" {
            val world = ExperienceApplicationWorld()
            world.workplace("Spring", started = "2021-03")
            world.workplace("Year", started = "2021")

            val overview = world.overview()

            overview.workplaces.map { it.company } shouldBe listOf("Spring", "Year")
            overview.workplaces.last().startedMonth shouldBe "2021"
        }

        "keeps a start said only as a year when the words give no other date" {
            val world = ExperienceApplicationWorld()
            world.extractor.answers(
                ExperienceExtractionOutcome.Extracted(
                    listOf(place("Acme", fact(BILLING), started = "2020")),
                    emptyList(),
                ),
            )
            world.record(WORDS)

            world.overview().workplaces.single().startedMonth shouldBe "2020"
        }

        "fills a start said only as a year with the month of a later telling in that year" {
            val world = ExperienceApplicationWorld()
            world.workplace("Acme", started = "2020")
            world.extractor.answers(
                ExperienceExtractionOutcome.Extracted(
                    listOf(place("Acme", fact(BILLING), started = "2020-03")),
                    emptyList(),
                ),
            )
            world.record(WORDS)

            world.overview().workplaces.single().startedMonth shouldBe "2020-03"
        }

        "shows nothing of another account" {
            val world = ExperienceApplicationWorld()
            world.hearsAt(place("Acme", fact(BILLING)))
            world.record(WORDS)

            val overview = world.overview(EVE)

            overview.workplaces.shouldBeEmpty()
            overview.withoutWorkplace.shouldBeEmpty()
        }
    })
