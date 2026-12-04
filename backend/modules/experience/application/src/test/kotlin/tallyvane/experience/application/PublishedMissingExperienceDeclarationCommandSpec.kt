package tallyvane.experience.application

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.shouldBe
import tallyvane.experience.application.ExperienceApplicationWorld.Companion.ADA
import tallyvane.experience.application.ExperienceApplicationWorld.Companion.EVE
import tallyvane.experience.application.ExperienceApplicationWorld.Companion.NOW
import tallyvane.experience.application.published.PublishedMissingExperienceDeclarationCommand
import tallyvane.experience.contract.event.WorkExperienceChangedEvent
import tallyvane.experience.domain.declaration.DeclaredMissingExperience
import tallyvane.platform.kernel.ClockFake

private fun ExperienceApplicationWorld.command() =
    PublishedMissingExperienceDeclarationCommand(declarations, facts, ClockFake(NOW), events)

class PublishedMissingExperienceDeclarationCommandSpec :
    StringSpec({
        "keeps the topic, raises the revision and announces it, in the caller's transaction" {
            val world = ExperienceApplicationWorld()

            world.command().declareMissing(ADA, "Kubernetes")

            world.declarations.ofAccount(ADA) shouldBe listOf(DeclaredMissingExperience(ADA, "Kubernetes", NOW))
            world.facts.revisionOf(ADA) shouldBe 1
            world.events.events shouldBe listOf(WorkExperienceChangedEvent(ADA, 1, NOW))
            world.transactions.endings.shouldBeEmpty()
        }

        "changes nothing for a topic said before, case and extra spaces aside" {
            val world = ExperienceApplicationWorld()
            world.command().declareMissing(ADA, "Leading a team")

            world.command().declareMissing(ADA, "  leading   a TEAM ")

            world.declarations.ofAccount(ADA).map { it.topic } shouldBe listOf("Leading a team")
            world.facts.revisionOf(ADA) shouldBe 1
            world.events.events shouldHaveSize 1
        }

        "changes nothing for a blank topic" {
            val world = ExperienceApplicationWorld()

            listOf("", "   ", "\n\t", " ").forEach { world.command().declareMissing(ADA, it) }

            world.declarations.ofAccount(ADA).shouldBeEmpty()
            world.facts.revisionOf(ADA) shouldBe 0
            world.events.events.shouldBeEmpty()
        }

        "keeps the same topic of another account apart" {
            val world = ExperienceApplicationWorld()
            world.command().declareMissing(EVE, "Kubernetes")

            world.command().declareMissing(ADA, "Kubernetes")

            world.declarations.ofAccount(ADA) shouldHaveSize 1
            world.declarations.ofAccount(EVE) shouldHaveSize 1
            world.facts.revisionOf(ADA) shouldBe 1
        }
    })
