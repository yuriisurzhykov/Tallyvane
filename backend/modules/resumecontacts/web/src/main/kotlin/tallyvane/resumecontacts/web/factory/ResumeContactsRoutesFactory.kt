package tallyvane.resumecontacts.web.factory

import tallyvane.platform.http.RouteModule
import tallyvane.resumecontacts.application.usecase.save.SaveResumeContactDetailsUseCase
import tallyvane.resumecontacts.application.usecase.show.ShowResumeContactDetailsUseCase
import tallyvane.resumecontacts.web.problem.SaveResumeContactDetailsProblems
import tallyvane.resumecontacts.web.route.ResumeContactDetailsRoutes
import tallyvane.resumecontacts.web.route.ResumeContactDetailsSavingRoutes

/**
 * Builds the routes of `resumecontacts` over the use cases they call, for the composition root to mount.
 */
public class ResumeContactsRoutesFactory {
    /**
     * `GET /resume-contact-details`, over [show].
     */
    public fun resumeContactDetails(show: ShowResumeContactDetailsUseCase): RouteModule =
        ResumeContactDetailsRoutes(show)

    /**
     * `PUT /resume-contact-details`, over [save].
     */
    public fun savingResumeContactDetails(save: SaveResumeContactDetailsUseCase): RouteModule =
        ResumeContactDetailsSavingRoutes(save, SaveResumeContactDetailsProblems())

    override fun toString(): String = "ResumeContactsRoutesFactory"
}
