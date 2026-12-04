package tallyvane.server

import tallyvane.platform.events.EventSubscriber
import tallyvane.platform.http.RouteModule
import tallyvane.platform.kernel.Clock
import tallyvane.platform.llm.core.Model
import tallyvane.vacancies.contract.query.VacancyQuery
import tallyvane.vacancymatching.application.flow.ComparisonExperienceCommands
import tallyvane.vacancymatching.application.flow.ComparisonSources
import tallyvane.vacancymatching.application.published.PublishedVacancyComparisonQuery
import tallyvane.vacancymatching.application.subscriber.EraseVacancyComparisonsOnAccountDeletedSubscriber
import tallyvane.vacancymatching.application.subscriber.MarkComparisonsOutdatedOnWorkExperienceChangedSubscriber
import tallyvane.vacancymatching.application.usecase.answer.AnswerUncoveredRequirementQuestionUseCase
import tallyvane.vacancymatching.application.usecase.compare.CompareVacancyWithExperienceUseCase
import tallyvane.vacancymatching.application.usecase.decline.DeclineUncoveredRequirementQuestionUseCase
import tallyvane.vacancymatching.application.usecase.show.ShowVacancyComparisonUseCase
import tallyvane.vacancymatching.contract.query.VacancyComparisonQuery
import tallyvane.vacancymatching.infrastructure.factory.VacancyMatchingInfrastructureFactory
import tallyvane.vacancymatching.web.factory.VacancyMatchingRoutesFactory

/**
 * `vacancymatching`: how well a vacancy fits a person's experience, requirement by requirement, and the questions asked
 * about the requirements that are not covered. Nothing here touches a database until a request or an event asks for it;
 * each adapter runs inside the transaction of whoever asks.
 *
 * It publishes no event, so it takes no event bus; its subscribers are handed to the bus of the root.
 */
public class VacancyMatchingWiring(
    private val platform: PlatformWiring,
    private val model: Model,
    private val vacancies: VacancyQuery,
    private val experience: ExperienceWiring,
) {
    private val storage = VacancyMatchingInfrastructureFactory()
    private val clock = Clock.Wall()
    private val transactions get() = platform.persistence.transactions
    private val comparisons by lazy { storage.comparisons() }
    private val evaluator by lazy { storage.requirementCoverageEvaluator(model) }
    private val sources by lazy { ComparisonSources(vacancies, experience.query, comparisons) }
    private val commands by lazy { ComparisonExperienceCommands(experience.recording, experience.declaration) }

    private val compare by lazy {
        CompareVacancyWithExperienceUseCase.CompareVacancyWithExperience(sources, evaluator, transactions, clock)
    }

    private val show by lazy {
        ShowVacancyComparisonUseCase.ShowVacancyComparison(sources, transactions)
    }

    private val answer by lazy {
        AnswerUncoveredRequirementQuestionUseCase.AnswerUncoveredRequirementQuestion(
            sources,
            evaluator,
            commands,
            transactions,
            clock,
        )
    }

    private val decline by lazy {
        DeclineUncoveredRequirementQuestionUseCase.DeclineUncoveredRequirementQuestion(
            sources,
            commands,
            transactions,
            clock,
        )
    }

    /**
     * The comparisons of an account, for the modules that prepare an interview, plan the next step or build a résumé.
     */
    public val query: VacancyComparisonQuery by lazy { PublishedVacancyComparisonQuery(comparisons) }

    /**
     * The routes this module serves.
     */
    public val routes: List<RouteModule> by lazy {
        val factory = VacancyMatchingRoutesFactory()
        listOf(
            factory.comparisonStart(compare),
            factory.comparison(show),
            factory.requirementAnswer(answer),
            factory.requirementDecline(decline),
        )
    }

    /**
     * What this module answers when other modules say something happened: a changed work experience marks the saved
     * comparisons outdated, and a deleted account has its comparisons erased.
     */
    public val subscribers: List<EventSubscriber<*>> by lazy {
        listOf(
            MarkComparisonsOutdatedOnWorkExperienceChangedSubscriber(comparisons),
            EraseVacancyComparisonsOnAccountDeletedSubscriber(comparisons),
        )
    }

    override fun toString(): String = "VacancyMatchingWiring"
}
