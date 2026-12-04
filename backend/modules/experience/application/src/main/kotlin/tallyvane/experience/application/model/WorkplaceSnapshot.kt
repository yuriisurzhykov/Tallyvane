package tallyvane.experience.application.model

import tallyvane.experience.domain.workplace.WorkPeriod
import tallyvane.experience.domain.workplace.Workplace
import kotlin.uuid.Uuid

/**
 * What the application layer reads of a workplace, taken from it through [Workplace.Record].
 */
internal class WorkplaceSnapshot(val id: Uuid, val company: String?, val position: String?, val period: WorkPeriod) {
    override fun toString(): String = "WorkplaceSnapshot($id)"

    companion object {
        fun of(workplace: Workplace): WorkplaceSnapshot {
            val taken = mutableListOf<WorkplaceSnapshot>()
            workplace.writeTo { id, _, company, position, period ->
                taken.add(WorkplaceSnapshot(id, company, position, period))
            }
            return taken.single()
        }
    }
}
