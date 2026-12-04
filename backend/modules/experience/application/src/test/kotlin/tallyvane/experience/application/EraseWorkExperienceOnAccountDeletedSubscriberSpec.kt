package tallyvane.experience.application

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.shouldBe
import tallyvane.experience.application.ExperienceApplicationWorld.Companion.ADA
import tallyvane.experience.application.ExperienceApplicationWorld.Companion.EVE
import tallyvane.experience.application.ExperienceApplicationWorld.Companion.NOW
import tallyvane.experience.application.ExperienceApplicationWorld.Companion.fact
import tallyvane.experience.application.ExperienceApplicationWorld.Companion.place
import tallyvane.experience.application.flow.ExperienceRepositories
import tallyvane.experience.application.port.storage.ExperienceEntryRepository
import tallyvane.experience.application.port.storage.WorkplaceRepository
import tallyvane.experience.application.subscriber.EraseWorkExperienceOnAccountDeletedSubscriber
import tallyvane.experience.domain.declaration.DeclaredMissingExperience
import tallyvane.identity.contract.AccountDeleted
import tallyvane.identity.contract.AccountId
import kotlin.uuid.Uuid

private const val WORDS = "I rewrote the payments service."
private const val QUOTE = "I rewrote the payments service"

// Storage refuses to erase an entry or a workplace a fact still points at, so these refuse it too.
private fun ExperienceApplicationWorld.factsFirst(): ExperienceRepositories = ExperienceRepositories(
    object : ExperienceEntryRepository by entries {
        override fun eraseOf(account: Uuid) {
            facts.liveOfAccount(account).shouldBeEmpty()
            entries.eraseOf(account)
        }
    },
    object : WorkplaceRepository by workplaces {
        override fun eraseOf(account: Uuid) {
            facts.liveOfAccount(account).shouldBeEmpty()
            workplaces.eraseOf(account)
        }
    },
    facts,
)

class EraseWorkExperienceOnAccountDeletedSubscriberSpec :
    StringSpec({
        "forgets everything the deleted account told, its facts first, and nothing of another account" {
            val world = ExperienceApplicationWorld()
            world.hearsAt(place("Acme", fact(QUOTE)))
            listOf(ADA, EVE).forEach { account ->
                world.record(WORDS, account = account)
                world.declarations.add(DeclaredMissingExperience(account, "Kubernetes", NOW))
            }

            EraseWorkExperienceOnAccountDeletedSubscriber(world.factsFirst(), world.declarations)
                .on(AccountDeleted(AccountId(ADA), NOW))

            world.facts.liveOfAccount(ADA).shouldBeEmpty()
            world.entries.ofAccount(ADA).shouldBeEmpty()
            world.workplaces.ofAccount(ADA).shouldBeEmpty()
            world.declarations.ofAccount(ADA).shouldBeEmpty()
            world.facts.revisionOf(ADA) shouldBe 0
            world.facts.liveOfAccount(EVE) shouldHaveSize 1
            world.entries.ofAccount(EVE) shouldHaveSize 1
            world.workplaces.ofAccount(EVE) shouldHaveSize 1
            world.declarations.ofAccount(EVE) shouldHaveSize 1
            world.facts.revisionOf(EVE) shouldBe 1
        }
    })
