package tallyvane.jobapplications.application.model

import tallyvane.jobapplications.domain.tracking.JobApplication
import tallyvane.jobapplications.domain.tracking.JobApplicationStatus

/**
 * One application with its history, newest line first.
 */
public class JobApplicationDetailsView(
    public val summary: JobApplicationSummaryView,
    public val history: List<JobApplicationHistoryView>,
) {
    override fun equals(other: Any?): Boolean = other is JobApplicationDetailsView &&
        other.summary == summary &&
        other.history == history

    override fun hashCode(): Int = listOf(summary, history).hashCode()

    override fun toString(): String = "JobApplicationDetailsView(${summary.id})"

    public companion object {
        /**
         * The details of [application], showing [shownStatus] as its status.
         */
        public fun of(application: JobApplication, shownStatus: JobApplicationStatus): JobApplicationDetailsView {
            val reading = JobApplicationReading.of(application)
            return JobApplicationDetailsView(reading.summary(shownStatus), reading.historyNewestFirst())
        }
    }
}
