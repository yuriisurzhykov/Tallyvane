package tallyvane.resume.web.factory

import tallyvane.platform.http.RouteModule
import tallyvane.resume.application.usecase.build.BuildResumeForVacancyUseCase
import tallyvane.resume.application.usecase.confirm.ConfirmResumeLineAsNewExperienceUseCase
import tallyvane.resume.application.usecase.download.DownloadResumeFileUseCase
import tallyvane.resume.application.usecase.edit.EditResumeLineTextUseCase
import tallyvane.resume.application.usecase.rewrite.RewriteResumeLineByInstructionUseCase
import tallyvane.resume.application.usecase.show.ShowResumeForVacancyUseCase
import tallyvane.resume.application.usecase.template.ChooseResumeTemplateUseCase
import tallyvane.resume.web.problem.BuildResumeForVacancyProblems
import tallyvane.resume.web.problem.ChooseResumeTemplateProblems
import tallyvane.resume.web.problem.ConfirmResumeLineAsNewExperienceProblems
import tallyvane.resume.web.problem.DownloadResumeFileProblems
import tallyvane.resume.web.problem.EditResumeLineTextProblems
import tallyvane.resume.web.problem.RewriteResumeLineByInstructionProblems
import tallyvane.resume.web.problem.ShowResumeForVacancyProblems
import tallyvane.resume.web.route.ResumeBuildingRoutes
import tallyvane.resume.web.route.ResumeFileRoutes
import tallyvane.resume.web.route.ResumeLineConfirmationRoutes
import tallyvane.resume.web.route.ResumeLineEditingRoutes
import tallyvane.resume.web.route.ResumeLineRewriteRoutes
import tallyvane.resume.web.route.ResumeRoutes
import tallyvane.resume.web.route.ResumeTemplateRoutes

/**
 * Builds the routes of `resume` over the use cases they call, for the composition root to mount.
 */
public class ResumeRoutesFactory {
    /**
     * `POST /resumes`, over [build].
     */
    public fun building(build: BuildResumeForVacancyUseCase): RouteModule =
        ResumeBuildingRoutes(build, BuildResumeForVacancyProblems())

    /**
     * `GET /tailored-resume/{vacancy}`, over [show].
     */
    public fun tailoredResume(show: ShowResumeForVacancyUseCase): RouteModule =
        ResumeRoutes(show, ShowResumeForVacancyProblems())

    /**
     * `PUT /resume-line/{id}`, over [edit].
     */
    public fun lineEditing(edit: EditResumeLineTextUseCase): RouteModule =
        ResumeLineEditingRoutes(edit, EditResumeLineTextProblems())

    /**
     * `POST /resume-line-rewrites/{id}`, over [rewrite].
     */
    public fun lineRewrite(rewrite: RewriteResumeLineByInstructionUseCase): RouteModule =
        ResumeLineRewriteRoutes(rewrite, RewriteResumeLineByInstructionProblems())

    /**
     * `POST /resume-line-confirmations/{id}`, over [confirm].
     */
    public fun lineConfirmation(confirm: ConfirmResumeLineAsNewExperienceUseCase): RouteModule =
        ResumeLineConfirmationRoutes(confirm, ConfirmResumeLineAsNewExperienceProblems())

    /**
     * `PUT /resume-template/{vacancy}`, over [choose].
     */
    public fun template(choose: ChooseResumeTemplateUseCase): RouteModule =
        ResumeTemplateRoutes(choose, ChooseResumeTemplateProblems())

    /**
     * `GET /resume-file/{vacancy}`, over [download].
     */
    public fun resumeFile(download: DownloadResumeFileUseCase): RouteModule =
        ResumeFileRoutes(download, DownloadResumeFileProblems())

    override fun toString(): String = "ResumeRoutesFactory"
}
