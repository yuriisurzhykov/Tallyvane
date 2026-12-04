package tallyvane.nextstep.domain.step

import kotlin.time.Duration
import kotlin.time.Duration.Companion.hours
import kotlin.time.Instant

/**
 * Chooses the one step the home screen shows. A person with nothing yet is welcomed first. Otherwise an interview of
 * today comes before open questions, because it cannot wait; among interviews the earliest wins, among vacancies the
 * one compared most recently. An interview stops being shown one hour after it starts.
 */
public class NextStepPriorityPolicy {
    private val shownUntilAfterStart: Duration = 1.hours

    /**
     * The step to show for [candidates] at [now]. An interview is still shown at exactly one hour after its start.
     */
    public fun choose(candidates: NextStepCandidates, now: Instant): HomeScreenNextStep {
        val interview = candidates.interviewsToday.filter { isStillShown(it, now) }.minByOrNull { it.at }
        val questions = candidates.vacanciesWithQuestions.maxByOrNull { it.comparedAt }
        return when {
            !candidates.hasExperience && !candidates.hasApplications -> HomeScreenNextStep.FirstVisit()
            interview != null -> interview
            questions != null -> HomeScreenNextStep.OpenVacancyQuestions(
                questions.vacancyId,
                questions.company,
                questions.questionCount,
            )
            else -> HomeScreenNextStep.NothingUrgent()
        }
    }

    private fun isStillShown(interview: HomeScreenNextStep.InterviewToday, now: Instant): Boolean =
        now <= interview.at + shownUntilAfterStart

    override fun toString(): String = "NextStepPriorityPolicy"
}
