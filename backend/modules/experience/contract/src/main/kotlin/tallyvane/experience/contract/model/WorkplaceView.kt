package tallyvane.experience.contract.model

import kotlin.uuid.Uuid

/**
 * One place a person worked at, as a neighbouring module reads it; whatever the person did not say is null.
 *
 * The texts are the person's, so this view never shows them in its own text.
 */
public class WorkplaceView(
    public val id: Uuid,
    public val company: String?,
    public val position: String?,
    public val startedMonth: String?,
    public val endedMonth: String?,
) {
    override fun equals(other: Any?): Boolean = other is WorkplaceView &&
        other.id == id &&
        other.company == company &&
        other.position == position &&
        other.startedMonth == startedMonth &&
        other.endedMonth == endedMonth

    override fun hashCode(): Int = listOf(id, company, position, startedMonth, endedMonth).hashCode()

    override fun toString(): String = "WorkplaceView($id)"
}
