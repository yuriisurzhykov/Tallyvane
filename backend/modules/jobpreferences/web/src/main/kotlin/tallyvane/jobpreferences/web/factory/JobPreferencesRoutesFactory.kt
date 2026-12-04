package tallyvane.jobpreferences.web.factory

import tallyvane.jobpreferences.application.usecase.save.SaveJobSearchPreferencesUseCase
import tallyvane.jobpreferences.application.usecase.show.ShowJobSearchPreferencesUseCase
import tallyvane.jobpreferences.web.problem.SaveJobSearchPreferencesProblems
import tallyvane.jobpreferences.web.route.JobSearchPreferencesRoutes
import tallyvane.jobpreferences.web.route.JobSearchPreferencesSavingRoutes
import tallyvane.platform.http.RouteModule

/**
 * Builds the routes of `jobpreferences` over the use cases they call, for the composition root to mount.
 */
public class JobPreferencesRoutesFactory {
    /**
     * `GET /job-search-preferences`, over [show].
     */
    public fun jobSearchPreferences(show: ShowJobSearchPreferencesUseCase): RouteModule =
        JobSearchPreferencesRoutes(show)

    /**
     * `PUT /job-search-preferences`, over [save].
     */
    public fun savingJobSearchPreferences(save: SaveJobSearchPreferencesUseCase): RouteModule =
        JobSearchPreferencesSavingRoutes(save, SaveJobSearchPreferencesProblems())

    override fun toString(): String = "JobPreferencesRoutesFactory"
}
