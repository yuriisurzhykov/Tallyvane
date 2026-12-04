package tallyvane.nextstep.domain.step

/**
 * What the home screen may choose from, already read for one person: whether they have any experience or any
 * application, the interviews that start today, and the vacancies with open questions that are not sent yet.
 */
public class NextStepCandidates(
    public val hasExperience: Boolean,
    public val hasApplications: Boolean,
    public val interviewsToday: List<HomeScreenNextStep.InterviewToday>,
    public val vacanciesWithQuestions: List<VacancyWithOpenQuestions>,
) {
    override fun equals(other: Any?): Boolean = other is NextStepCandidates &&
        other.hasExperience == hasExperience &&
        other.hasApplications == hasApplications &&
        other.interviewsToday == interviewsToday &&
        other.vacanciesWithQuestions == vacanciesWithQuestions

    override fun hashCode(): Int =
        listOf(hasExperience, hasApplications, interviewsToday, vacanciesWithQuestions).hashCode()

    override fun toString(): String = "NextStepCandidates(${interviewsToday.size}, ${vacanciesWithQuestions.size})"
}
