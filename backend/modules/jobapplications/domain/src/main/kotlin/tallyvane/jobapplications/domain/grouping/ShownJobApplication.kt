package tallyvane.jobapplications.domain.grouping

import tallyvane.jobapplications.domain.tracking.JobApplication
import tallyvane.jobapplications.domain.tracking.JobApplicationStatus

/**
 * An application together with the status a person sees for it, which can differ from the stored one when a sent
 * application has gone silent.
 */
public class ShownJobApplication(public val application: JobApplication, public val shownStatus: JobApplicationStatus) {
    override fun equals(other: Any?): Boolean = other is ShownJobApplication &&
        other.application == application &&
        other.shownStatus == shownStatus

    override fun hashCode(): Int = listOf(application, shownStatus).hashCode()

    override fun toString(): String = "ShownJobApplication(${application.id()}, ${shownStatus.key})"
}
