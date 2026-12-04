package tallyvane.experience.application.published

import tallyvane.experience.application.flow.WorkExperienceChangeAnnouncement
import tallyvane.experience.application.port.storage.DeclaredMissingExperienceRepository
import tallyvane.experience.application.port.storage.ExperienceFactRepository
import tallyvane.experience.contract.command.MissingExperienceDeclarationCommand
import tallyvane.experience.domain.declaration.DeclaredMissingExperience
import tallyvane.platform.events.EventPublisher
import tallyvane.platform.kernel.Clock
import kotlin.uuid.Uuid

/**
 * Keeps, for a neighbouring module and inside its transaction, that a person has no experience of a topic.
 *
 * A blank topic, and one the person has declared before (case and extra spaces aside), change nothing; the topic
 * stays written as it was the first time.
 */
public class PublishedMissingExperienceDeclarationCommand(
    private val declarations: DeclaredMissingExperienceRepository,
    facts: ExperienceFactRepository,
    private val clock: Clock,
    events: EventPublisher,
) : MissingExperienceDeclarationCommand {
    private val announcement = WorkExperienceChangeAnnouncement(facts, events, clock)

    override fun declareMissing(account: Uuid, topic: String) {
        val declaration = DeclaredMissingExperience(account, topic, clock.now())
        // A topic that is covered by no words at all is a blank one.
        val nothingNew = declaration.covers("") || declarations.ofAccount(account).any { it.covers(topic) }
        if (!nothingNew) {
            declarations.add(declaration)
            announcement.announce(account)
        }
    }

    override fun toString(): String = "PublishedMissingExperienceDeclarationCommand"
}
