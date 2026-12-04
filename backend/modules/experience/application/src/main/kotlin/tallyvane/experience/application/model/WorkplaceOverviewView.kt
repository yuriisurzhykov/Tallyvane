package tallyvane.experience.application.model

import kotlin.uuid.Uuid

/**
 * One workplace as a person sees it, with the facts that hang on it; whatever the person did not say is null.
 */
@Suppress("LongParameterList") // The parts of a workplace and its facts, shown together.
public class WorkplaceOverviewView(
    public val id: Uuid,
    public val company: String?,
    public val position: String?,
    public val startedMonth: String?,
    public val endedMonth: String?,
    public val facts: List<FactOverviewView>,
) {
    override fun equals(other: Any?): Boolean = other is WorkplaceOverviewView &&
        other.id == id &&
        other.company == company &&
        other.position == position &&
        other.startedMonth == startedMonth &&
        other.endedMonth == endedMonth &&
        other.facts == facts

    override fun hashCode(): Int = listOf(id, company, position, startedMonth, endedMonth, facts).hashCode()

    override fun toString(): String = "WorkplaceOverviewView($id, facts=${facts.size})"
}
