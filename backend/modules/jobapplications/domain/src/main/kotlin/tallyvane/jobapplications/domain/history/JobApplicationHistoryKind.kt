package tallyvane.jobapplications.domain.history

/**
 * What a line of an application's history says happened. [key] is how storage and the API both spell the kind.
 */
public enum class JobApplicationHistoryKind(public val key: String) {
    VacancyAdded("vacancy_added"),
    ResumeBuilt("resume_built"),
    StatusChanged("status_changed"),
    InterviewScheduled("interview_scheduled"),
    ;

    public companion object {
        /**
         * The kind spelled [key], or null for a key no kind has.
         */
        public fun keyed(key: String): JobApplicationHistoryKind? = entries.firstOrNull { it.key == key }
    }
}
