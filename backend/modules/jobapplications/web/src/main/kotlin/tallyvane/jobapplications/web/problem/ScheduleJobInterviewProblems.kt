package tallyvane.jobapplications.web.problem

import tallyvane.jobapplications.application.usecase.schedule.ScheduleJobInterviewOutcome
import tallyvane.platform.http.problems.Problem
import tallyvane.platform.http.problems.Problems
import tallyvane.platform.http.status.Answers

/**
 * What each refusal to set an interview answers with: `404` for an application not there, `422` for a zone the platform
 * does not know, and `400` for a moment that cannot be read.
 */
internal class ScheduleJobInterviewProblems : Problems<ScheduleJobInterviewOutcome.Failed> {
    override fun Answers.of(failure: ScheduleJobInterviewOutcome.Failed): Problem = when (failure) {
        is ScheduleJobInterviewOutcome.Failed.UnknownApplication -> missing(UNKNOWN)
        is ScheduleJobInterviewOutcome.Failed.UnknownTimeZone -> invalid(emptyList(), ZONE)
        is ScheduleJobInterviewOutcome.Failed.UnreadableTime -> malformed(TIME)
    }

    override fun toString(): String = "ScheduleJobInterviewProblems"

    private companion object {
        const val UNKNOWN = "This application was not found."
        const val ZONE = "This time zone is not known."
        const val TIME = "The interview time cannot be read."
    }
}
