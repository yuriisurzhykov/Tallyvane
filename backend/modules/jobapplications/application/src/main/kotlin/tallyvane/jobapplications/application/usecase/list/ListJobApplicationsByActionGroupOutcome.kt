package tallyvane.jobapplications.application.usecase.list

import tallyvane.jobapplications.application.model.JobApplicationListView

/**
 * What listing the applications answers: the list, in its three groups.
 */
public sealed interface ListJobApplicationsByActionGroupOutcome {
    /**
     * The applications of the account, grouped and ordered.
     */
    public class Listed(public val list: JobApplicationListView) : ListJobApplicationsByActionGroupOutcome {
        override fun equals(other: Any?): Boolean = other is Listed && other.list == list

        override fun hashCode(): Int = list.hashCode()

        override fun toString(): String = "Listed($list)"
    }
}
