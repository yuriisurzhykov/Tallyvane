package tallyvane.jobapplications.application

import tallyvane.platform.events.DomainEvent
import tallyvane.platform.events.EventPublisher

/**
 * An [EventPublisher] that keeps every event it was handed, so a test can check what was announced.
 */
class EventPublisherFake : EventPublisher {
    private val published = mutableListOf<DomainEvent>()

    /**
     * The events published, in order.
     */
    val events: List<DomainEvent>
        get() = published.toList()

    override fun publish(event: DomainEvent) {
        published += event
    }

    override fun toString(): String = "EventPublisherFake(${published.size})"
}
