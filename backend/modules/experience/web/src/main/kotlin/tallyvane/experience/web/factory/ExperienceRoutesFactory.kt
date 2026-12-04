package tallyvane.experience.web.factory

import tallyvane.experience.application.usecase.correct.CorrectExperienceFactUseCase
import tallyvane.experience.application.usecase.record.RecordWorkExperienceFromWordsUseCase
import tallyvane.experience.application.usecase.showoverview.ShowWorkExperienceOverviewUseCase
import tallyvane.experience.application.usecase.showworkplaceentries.ShowWorkplaceExperienceEntriesUseCase
import tallyvane.experience.web.problem.CorrectExperienceFactProblems
import tallyvane.experience.web.problem.RecordWorkExperienceFromWordsProblems
import tallyvane.experience.web.problem.ShowWorkplaceExperienceEntriesProblems
import tallyvane.experience.web.route.ExperienceEntryRoutes
import tallyvane.experience.web.route.ExperienceFactCorrectionRoutes
import tallyvane.experience.web.route.WorkExperienceRoutes
import tallyvane.experience.web.route.WorkplaceExperienceRoutes
import tallyvane.platform.http.RouteModule

/**
 * Builds the routes of `experience` over the use cases they call, for the composition root to mount.
 */
public class ExperienceRoutesFactory {
    /**
     * `POST /experience-entries`, over [record].
     */
    public fun recording(record: RecordWorkExperienceFromWordsUseCase): RouteModule =
        ExperienceEntryRoutes(record, RecordWorkExperienceFromWordsProblems())

    /**
     * `GET /work-experience`, over [show].
     */
    public fun workExperience(show: ShowWorkExperienceOverviewUseCase): RouteModule = WorkExperienceRoutes(show)

    /**
     * `GET /workplace-experience/{id}`, over [show].
     */
    public fun workplaceExperience(show: ShowWorkplaceExperienceEntriesUseCase): RouteModule =
        WorkplaceExperienceRoutes(show, ShowWorkplaceExperienceEntriesProblems())

    /**
     * `POST /experience-fact-corrections`, over [correct].
     */
    public fun factCorrection(correct: CorrectExperienceFactUseCase): RouteModule =
        ExperienceFactCorrectionRoutes(correct, CorrectExperienceFactProblems())

    override fun toString(): String = "ExperienceRoutesFactory"
}
