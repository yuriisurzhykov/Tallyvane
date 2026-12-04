package tallyvane.vacancymatching.web.factory

import tallyvane.platform.http.RouteModule
import tallyvane.vacancymatching.application.usecase.answer.AnswerUncoveredRequirementQuestionUseCase
import tallyvane.vacancymatching.application.usecase.compare.CompareVacancyWithExperienceUseCase
import tallyvane.vacancymatching.application.usecase.decline.DeclineUncoveredRequirementQuestionUseCase
import tallyvane.vacancymatching.application.usecase.show.ShowVacancyComparisonUseCase
import tallyvane.vacancymatching.web.problem.AnswerUncoveredRequirementQuestionProblems
import tallyvane.vacancymatching.web.problem.CompareVacancyWithExperienceProblems
import tallyvane.vacancymatching.web.problem.DeclineUncoveredRequirementQuestionProblems
import tallyvane.vacancymatching.web.problem.ShowVacancyComparisonProblems
import tallyvane.vacancymatching.web.route.RequirementAnswerRoutes
import tallyvane.vacancymatching.web.route.RequirementDeclineRoutes
import tallyvane.vacancymatching.web.route.VacancyComparisonRoutes
import tallyvane.vacancymatching.web.route.VacancyComparisonStartRoutes

/**
 * Builds the routes of `vacancymatching` over the use cases they call, for the composition root to mount.
 */
public class VacancyMatchingRoutesFactory {
    /**
     * `POST /vacancy-comparisons/{vacancy}`, over [compare].
     */
    public fun comparisonStart(compare: CompareVacancyWithExperienceUseCase): RouteModule =
        VacancyComparisonStartRoutes(compare, CompareVacancyWithExperienceProblems())

    /**
     * `GET /vacancy-comparison/{vacancy}`, over [show].
     */
    public fun comparison(show: ShowVacancyComparisonUseCase): RouteModule =
        VacancyComparisonRoutes(show, ShowVacancyComparisonProblems())

    /**
     * `POST /requirement-answers/{requirement}`, over [answer].
     */
    public fun requirementAnswer(answer: AnswerUncoveredRequirementQuestionUseCase): RouteModule =
        RequirementAnswerRoutes(answer, AnswerUncoveredRequirementQuestionProblems())

    /**
     * `POST /requirement-declines/{requirement}`, over [decline].
     */
    public fun requirementDecline(decline: DeclineUncoveredRequirementQuestionUseCase): RouteModule =
        RequirementDeclineRoutes(decline, DeclineUncoveredRequirementQuestionProblems())

    override fun toString(): String = "VacancyMatchingRoutesFactory"
}
