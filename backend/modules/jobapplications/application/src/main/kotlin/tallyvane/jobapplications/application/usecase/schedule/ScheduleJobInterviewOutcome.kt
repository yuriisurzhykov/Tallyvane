package tallyvane.jobapplications.application.usecase.schedule

import tallyvane.jobapplications.application.model.JobApplicationDetailsView
import tallyvane.platform.kernel.Failure

/**
 * What scheduling an interview answers: the application with the interview set, or the refusal with its reason.
 */
public sealed interface ScheduleJobInterviewOutcome {
    /**
     * The application with its interview. The status does not change.
     */
    public class Scheduled(public val details: JobApplicationDetailsView) : ScheduleJobInterviewOutcome {
        override fun equals(other: Any?): Boolean = other is Scheduled && other.details == details

        override fun hashCode(): Int = details.hashCode()

        override fun toString(): String = "Scheduled($details)"
    }

    /**
     * The interview is refused.
     */
    public sealed interface Failed :
        ScheduleJobInterviewOutcome,
        Failure {
        /**
         * The application is missing, or belongs to another account; the two are not told apart.
         */
        public class UnknownApplication : Failed {
            override fun equals(other: Any?): Boolean = other is UnknownApplication

            override fun hashCode(): Int = UnknownApplication::class.hashCode()

            override fun toString(): String = "Failed.UnknownApplication"
        }

        /**
         * The zone spelled in the request is not one of the zones the platform knows.
         */
        public class UnknownTimeZone : Failed {
            override fun equals(other: Any?): Boolean = other is UnknownTimeZone

            override fun hashCode(): Int = UnknownTimeZone::class.hashCode()

            override fun toString(): String = "Failed.UnknownTimeZone"
        }

        /**
         * The moment in the request is not a readable ISO 8601 time.
         */
        public class UnreadableTime : Failed {
            override fun equals(other: Any?): Boolean = other is UnreadableTime

            override fun hashCode(): Int = UnreadableTime::class.hashCode()

            override fun toString(): String = "Failed.UnreadableTime"
        }
    }
}
