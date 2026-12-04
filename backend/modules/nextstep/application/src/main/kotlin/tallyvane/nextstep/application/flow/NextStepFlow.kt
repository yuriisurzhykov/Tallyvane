package tallyvane.nextstep.application.flow

import tallyvane.experience.contract.query.WorkExperienceQuery
import tallyvane.jobapplications.contract.query.JobApplicationQuery
import tallyvane.nextstep.application.model.zone.ZoneCalendar
import tallyvane.nextstep.domain.reminder.NextStepReminderDuePolicy
import tallyvane.nextstep.domain.step.HomeScreenNextStep
import tallyvane.nextstep.domain.step.NextStepCandidates
import tallyvane.nextstep.domain.step.NextStepPriorityPolicy
import tallyvane.nextstep.domain.step.VacancyWithOpenQuestions
import tallyvane.vacancymatching.contract.query.VacancyComparisonQuery
import java.time.ZoneId
import kotlin.time.Instant
import kotlin.uuid.Uuid

/**
 * Reads what one person has done and offers the steps the rules choose from it. Opens no transaction: the caller
 * reads inside its own, so the steps and the writes that follow see the same data.
 */
public class NextStepFlow(
    private val experience: WorkExperienceQuery,
    private val applicationQuery: JobApplicationQuery,
    private val comparisons: VacancyComparisonQuery,
) {
    private val priority = NextStepPriorityPolicy()
    private val reminders = NextStepReminderDuePolicy()
    private val calendar = ZoneCalendar()

    /**
     * The one step the home screen points at for [account] at [now], with days counted in [zone].
     */
    public fun currentStepOf(account: Uuid, now: Instant, zone: ZoneId): HomeScreenNextStep =
        priority.choose(candidatesOf(account, now, zone), now)

    /**
     * The steps that may be sent as reminders to [account] at [now]: the interview of today, if one is shown, and the
     * question of the freshest vacancy whose application is not sent. Each kind is chosen on its own, so a question is
     * still offered when an interview is.
     */
    public fun reminderStepsOf(account: Uuid, now: Instant, zone: ZoneId): List<HomeScreenNextStep> {
        val candidates = candidatesOf(account, now, zone)
        val sent = sentVacancyIds(account)
        val interviewsOnly = NextStepCandidates(
            candidates.hasExperience,
            candidates.hasApplications,
            candidates.interviewsToday,
            emptyList(),
        )
        val notSentQuestions = candidates.vacanciesWithQuestions.filter { it.vacancyId !in sent }
        val questionsOnly = NextStepCandidates(
            candidates.hasExperience,
            candidates.hasApplications,
            emptyList(),
            notSentQuestions,
        )
        return listOf(priority.choose(interviewsOnly, now), priority.choose(questionsOnly, now))
            .filter { reminders.kindOf(it) != null }
    }

    private fun candidatesOf(account: Uuid, now: Instant, zone: ZoneId): NextStepCandidates {
        val applications = applicationQuery.applicationsOf(account)
        val today = calendar.dayOf(now, zone)
        val companies = applications.associate { it.vacancyId to it.company }
        val interviews = applications.mapNotNull { application ->
            application.interviewAt
                ?.takeIf { calendar.dayOf(it, zone) == today }
                ?.let { HomeScreenNextStep.InterviewToday(application.id, application.company, it) }
        }
        val questions = comparisons.comparisonsWithOpenQuestionsOf(account).map {
            VacancyWithOpenQuestions(it.vacancyId, companies[it.vacancyId], it.openQuestions, it.comparedAt)
        }
        return NextStepCandidates(
            experience.experienceOf(account).facts.isNotEmpty(),
            applications.isNotEmpty(),
            interviews,
            questions,
        )
    }

    /**
     * The vacancies whose application has been sent. A vacancy with no application at all has not been sent.
     */
    private fun sentVacancyIds(account: Uuid): Set<Uuid> = applicationQuery.applicationsOf(account)
        .filter { it.status != NOT_SENT }
        .map { it.vacancyId }
        .toSet()

    override fun toString(): String = "NextStepFlow"

    private companion object {
        const val NOT_SENT = "not_sent"
    }
}
