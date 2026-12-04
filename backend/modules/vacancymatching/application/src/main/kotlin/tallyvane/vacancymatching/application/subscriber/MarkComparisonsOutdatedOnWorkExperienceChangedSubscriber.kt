package tallyvane.vacancymatching.application.subscriber

import tallyvane.experience.contract.event.WorkExperienceChangedEvent
import tallyvane.platform.events.EventSubscriber
import tallyvane.vacancymatching.application.port.storage.VacancyExperienceComparisonRepository
import kotlin.reflect.KClass

/**
 * Answers a change of work experience by marking outdated the comparisons of that account made at an earlier revision.
 *
 * Runs in the transaction that changed the experience, so the marks commit together with the change.
 */
public class MarkComparisonsOutdatedOnWorkExperienceChangedSubscriber(
    private val comparisons: VacancyExperienceComparisonRepository,
) : EventSubscriber<WorkExperienceChangedEvent> {
    override val eventType: KClass<WorkExperienceChangedEvent> = WorkExperienceChangedEvent::class

    override fun on(event: WorkExperienceChangedEvent) {
        event.reportTo { account, revision -> comparisons.markOutdatedOf(account, revision) }
    }

    override fun toString(): String = "MarkComparisonsOutdatedOnWorkExperienceChangedSubscriber"
}
