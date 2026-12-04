package tallyvane.nextstep.domain.step

import kotlin.time.Instant
import kotlin.uuid.Uuid

/**
 * The one step the home screen points at: the thing to do now, or nothing when nothing is urgent. Each step carries
 * only the facts the screen needs to point at it.
 */
public sealed interface HomeScreenNextStep {
    /**
     * Shown to a person who has neither experience nor applications yet.
     */
    public class FirstVisit : HomeScreenNextStep {
        override fun equals(other: Any?): Boolean = other is FirstVisit

        override fun hashCode(): Int = FirstVisit::class.hashCode()

        override fun toString(): String = "FirstVisit"
    }

    /**
     * An interview of the application that starts today, at [at].
     */
    public class InterviewToday(public val applicationId: Uuid, public val company: String?, public val at: Instant) :
        HomeScreenNextStep {
        override fun equals(other: Any?): Boolean = other is InterviewToday &&
            other.applicationId == applicationId &&
            other.company == company &&
            other.at == at

        override fun hashCode(): Int = listOf(applicationId, company, at).hashCode()

        override fun toString(): String = "InterviewToday($applicationId)"
    }

    /**
     * A vacancy whose comparison with the experience still has [questionCount] open questions.
     */
    public class OpenVacancyQuestions(
        public val vacancyId: Uuid,
        public val company: String?,
        public val questionCount: Int,
    ) : HomeScreenNextStep {
        override fun equals(other: Any?): Boolean = other is OpenVacancyQuestions &&
            other.vacancyId == vacancyId &&
            other.company == company &&
            other.questionCount == questionCount

        override fun hashCode(): Int = listOf(vacancyId, company, questionCount).hashCode()

        override fun toString(): String = "OpenVacancyQuestions($vacancyId, $questionCount)"
    }

    /**
     * Shown when no step is urgent.
     */
    public class NothingUrgent : HomeScreenNextStep {
        override fun equals(other: Any?): Boolean = other is NothingUrgent

        override fun hashCode(): Int = NothingUrgent::class.hashCode()

        override fun toString(): String = "NothingUrgent"
    }
}
