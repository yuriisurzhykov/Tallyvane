package tallyvane.jobapplications.application.model

/**
 * The list of applications of an account, in the three groups, empty groups included.
 */
public class JobApplicationListView(public val groups: List<JobApplicationGroupView>) {
    override fun equals(other: Any?): Boolean = other is JobApplicationListView && other.groups == groups

    override fun hashCode(): Int = groups.hashCode()

    override fun toString(): String = "JobApplicationListView(${groups.size})"
}
