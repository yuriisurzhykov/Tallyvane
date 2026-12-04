package tallyvane.jobapplications.web.factory

import tallyvane.jobapplications.application.usecase.company.ChangeJobApplicationCompanyUseCase
import tallyvane.jobapplications.application.usecase.list.ListJobApplicationsByActionGroupUseCase
import tallyvane.jobapplications.application.usecase.schedule.ScheduleJobInterviewUseCase
import tallyvane.jobapplications.application.usecase.show.ShowJobApplicationDetailsUseCase
import tallyvane.jobapplications.application.usecase.status.ChangeJobApplicationStatusUseCase
import tallyvane.jobapplications.web.problem.ChangeJobApplicationCompanyProblems
import tallyvane.jobapplications.web.problem.ChangeJobApplicationStatusProblems
import tallyvane.jobapplications.web.problem.ScheduleJobInterviewProblems
import tallyvane.jobapplications.web.problem.ShowJobApplicationDetailsProblems
import tallyvane.jobapplications.web.route.JobApplicationCompanyRoutes
import tallyvane.jobapplications.web.route.JobApplicationListRoutes
import tallyvane.jobapplications.web.route.JobApplicationRoutes
import tallyvane.jobapplications.web.route.JobApplicationStatusRoutes
import tallyvane.jobapplications.web.route.JobInterviewRoutes
import tallyvane.platform.http.RouteModule

/**
 * Builds the routes of `jobapplications` over the use cases they call, for the composition root to mount.
 */
public class JobApplicationsRoutesFactory {
    /**
     * `GET /job-applications`, over [list].
     */
    public fun listing(list: ListJobApplicationsByActionGroupUseCase): RouteModule = JobApplicationListRoutes(list)

    /**
     * `GET /job-application/{id}`, over [show].
     */
    public fun detail(show: ShowJobApplicationDetailsUseCase): RouteModule =
        JobApplicationRoutes(show, ShowJobApplicationDetailsProblems())

    /**
     * `PUT /job-application-status/{id}`, over [change].
     */
    public fun status(change: ChangeJobApplicationStatusUseCase): RouteModule =
        JobApplicationStatusRoutes(change, ChangeJobApplicationStatusProblems())

    /**
     * `PUT /job-application-interview/{id}`, over [schedule].
     */
    public fun interview(schedule: ScheduleJobInterviewUseCase): RouteModule =
        JobInterviewRoutes(schedule, ScheduleJobInterviewProblems())

    /**
     * `PUT /job-application-company/{id}`, over [change].
     */
    public fun company(change: ChangeJobApplicationCompanyUseCase): RouteModule =
        JobApplicationCompanyRoutes(change, ChangeJobApplicationCompanyProblems())

    override fun toString(): String = "JobApplicationsRoutesFactory"
}
