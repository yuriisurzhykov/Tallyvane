package tallyvane.experience.application.flow

import tallyvane.experience.application.port.storage.ExperienceFactRepository
import tallyvane.experience.contract.event.WorkExperienceChangedEvent
import tallyvane.platform.events.EventPublisher
import tallyvane.platform.kernel.Clock
import kotlin.uuid.Uuid

/**
 * Raises the revision of an account's experience and says so, inside the transaction that made the change.
 */
internal class WorkExperienceChangeAnnouncement(
    private val facts: ExperienceFactRepository,
    private val events: EventPublisher,
    private val clock: Clock,
) {
    fun announce(account: Uuid) {
        val revision = facts.advanceRevision(account)
        events.publish(WorkExperienceChangedEvent(account, revision, clock.now()))
    }

    override fun toString(): String = "WorkExperienceChangeAnnouncement"
}
