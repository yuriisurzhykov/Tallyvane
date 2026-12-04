package tallyvane.jobapplications.application.model

import tallyvane.jobapplications.domain.grouping.JobApplicationActionGroup

/**
 * One group of the list: how many applications it holds in all, and the first of them that are shown.
 */
public class JobApplicationGroupView(
    public val group: JobApplicationActionGroup,
    public val total: Int,
    public val items: List<JobApplicationSummaryView>,
) {
    override fun equals(other: Any?): Boolean = other is JobApplicationGroupView &&
        other.group == group &&
        other.total == total &&
        other.items == items

    override fun hashCode(): Int = listOf(group, total, items).hashCode()

    override fun toString(): String = "JobApplicationGroupView(${group.key}, $total)"
}
