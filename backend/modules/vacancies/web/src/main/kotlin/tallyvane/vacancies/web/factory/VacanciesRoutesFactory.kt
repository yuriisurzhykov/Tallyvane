package tallyvane.vacancies.web.factory

import tallyvane.platform.http.RouteModule
import tallyvane.vacancies.application.usecase.extract.ExtractVacancyRequirementsUseCase
import tallyvane.vacancies.application.usecase.save.SaveVacancyFromTextOrLinkUseCase
import tallyvane.vacancies.application.usecase.show.ShowVacancyWithRequirementsUseCase
import tallyvane.vacancies.web.problem.ExtractVacancyRequirementsProblems
import tallyvane.vacancies.web.problem.SaveVacancyFromTextOrLinkProblems
import tallyvane.vacancies.web.problem.ShowVacancyWithRequirementsProblems
import tallyvane.vacancies.web.route.VacancyRequirementExtractionRoutes
import tallyvane.vacancies.web.route.VacancyRoutes
import tallyvane.vacancies.web.route.VacancySavingRoutes

/**
 * Builds the routes of `vacancies` over the use cases they call, for the composition root to mount.
 */
public class VacanciesRoutesFactory {
    /**
     * `POST /vacancies`, over [save].
     */
    public fun savingVacancy(save: SaveVacancyFromTextOrLinkUseCase): RouteModule =
        VacancySavingRoutes(save, SaveVacancyFromTextOrLinkProblems())

    /**
     * `POST /vacancy-requirement-extractions/{vacancy}`, over [extract].
     */
    public fun requirementExtraction(extract: ExtractVacancyRequirementsUseCase): RouteModule =
        VacancyRequirementExtractionRoutes(extract, ExtractVacancyRequirementsProblems())

    /**
     * `GET /vacancy/{id}`, over [show].
     */
    public fun vacancy(show: ShowVacancyWithRequirementsUseCase): RouteModule =
        VacancyRoutes(show, ShowVacancyWithRequirementsProblems())

    override fun toString(): String = "VacanciesRoutesFactory"
}
