package tallyvane.jobapplications.web.response

import tallyvane.jobapplications.application.model.JobApplicationDetailsView
import tallyvane.jobapplications.application.model.JobApplicationGroupView
import tallyvane.jobapplications.application.model.JobApplicationHistoryView
import tallyvane.jobapplications.application.model.JobApplicationListView
import tallyvane.jobapplications.application.model.JobApplicationSummaryView

/**
 * Turns the application views into the bodies the routes answer with. The status a person sees is the one shown.
 */
internal class JobApplicationHttpResponses {
    fun of(details: JobApplicationDetailsView): JobApplicationDetailsHttpResponse {
        val summary = summaryOf(details.summary)
        return JobApplicationDetailsHttpResponse(
            id = summary.id,
            vacancyId = summary.vacancyId,
            company = summary.company,
            position = summary.position,
            status = summary.status,
            interviewAt = summary.interviewAt,
            interviewZone = summary.interviewZone,
            hasResume = summary.hasResume,
            changedAt = summary.changedAt,
            history = details.history.map { historyOf(it) },
        )
    }

    fun ofList(list: JobApplicationListView): JobApplicationListHttpResponse = JobApplicationListHttpResponse(
        groups = list.groups.map { groupOf(it) },
    )

    private fun groupOf(group: JobApplicationGroupView): JobApplicationGroupHttpResponse =
        JobApplicationGroupHttpResponse(
            group = group.group.key,
            total = group.total,
            items = group.items.map { summaryOf(it) },
        )

    private fun summaryOf(summary: JobApplicationSummaryView): JobApplicationSummaryHttpResponse =
        JobApplicationSummaryHttpResponse(
            id = summary.id.toString(),
            vacancyId = summary.vacancyId.toString(),
            company = summary.company,
            position = summary.position,
            status = summary.status.key,
            interviewAt = summary.interviewAt?.toString(),
            interviewZone = summary.interviewZone,
            hasResume = summary.hasResume,
            changedAt = summary.changedAt.toString(),
        )

    private fun historyOf(line: JobApplicationHistoryView): JobApplicationHistoryHttpResponse =
        JobApplicationHistoryHttpResponse(
            kind = line.kind.key,
            status = line.status?.key,
            at = line.at.toString(),
            interviewAt = line.interviewAt?.toString(),
            interviewZone = line.interviewZone,
        )

    override fun toString(): String = "JobApplicationHttpResponses"
}
