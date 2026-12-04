package tallyvane.jobapplications.domain.tracking

/**
 * Where an application stands. [key] is how storage and the API both spell the status.
 */
public enum class JobApplicationStatus(public val key: String) {
    NotSent("not_sent"),
    Sent("sent"),
    Interview("interview"),
    Offer("offer"),
    Rejected("rejected"),
    Silent("silent"),
    ;

    public companion object {
        /**
         * The status spelled [key], or null for a key no status has.
         */
        public fun keyed(key: String): JobApplicationStatus? = entries.firstOrNull { it.key == key }
    }
}
