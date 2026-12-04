package tallyvane.server

import tallyvane.catalog.contract.SkillCatalog
import tallyvane.platform.events.EventPublisher
import tallyvane.platform.events.EventSubscriber
import tallyvane.platform.http.RouteModule
import tallyvane.platform.kernel.Clock
import tallyvane.platform.llm.core.Model
import tallyvane.platform.webpage.factory.WebPageFetcherFactory
import tallyvane.vacancies.application.published.PublishedVacancyQuery
import tallyvane.vacancies.application.subscriber.EraseVacanciesOnAccountDeletedSubscriber
import tallyvane.vacancies.application.usecase.extract.ExtractVacancyRequirementsUseCase
import tallyvane.vacancies.application.usecase.save.SaveVacancyFromTextOrLinkUseCase
import tallyvane.vacancies.application.usecase.show.ShowVacancyWithRequirementsUseCase
import tallyvane.vacancies.contract.query.VacancyQuery
import tallyvane.vacancies.infrastructure.factory.VacanciesInfrastructureFactory
import tallyvane.vacancies.web.factory.VacanciesRoutesFactory

/**
 * `vacancies`: the vacancies a person pastes or links to, and the requirements read from each. Nothing here touches a
 * database until a request or an event asks for it; each adapter runs inside the transaction of whoever asks.
 *
 * [events] is handed over lazily: the event bus is built from this module's own subscribers, so the publisher cannot be
 * asked for while this wiring is being built.
 */
public class VacanciesWiring(
    private val platform: PlatformWiring,
    private val model: Model,
    private val catalog: SkillCatalog,
    events: () -> EventPublisher,
) {
    private val storage = VacanciesInfrastructureFactory()
    private val clock = Clock.Wall()
    private val publisher: EventPublisher by lazy(events)
    private val repository by lazy { storage.vacancies() }
    private val transactions get() = platform.persistence.transactions
    private val pages by lazy { storage.pageFetcher(WebPageFetcherFactory().webPageFetcher(clock)) }
    private val extractor by lazy { storage.requirementExtractor(model, catalog.skills().map { it.slug }) }

    private val save by lazy {
        SaveVacancyFromTextOrLinkUseCase.SaveVacancyFromTextOrLink(
            repository,
            pages,
            transactions,
            platform.ids,
            clock,
            publisher,
        )
    }

    private val extract by lazy {
        ExtractVacancyRequirementsUseCase.ExtractVacancyRequirements(
            repository,
            extractor,
            catalog,
            transactions,
            platform.ids,
            clock,
            publisher,
        )
    }

    private val show by lazy {
        ShowVacancyWithRequirementsUseCase.ShowVacancyWithRequirements(repository, transactions)
    }

    /**
     * The saved vacancies of an account, for the modules that match, apply to, or prepare for them.
     */
    public val query: VacancyQuery by lazy { PublishedVacancyQuery(repository) }

    /**
     * The routes this module serves.
     */
    public val routes: List<RouteModule> by lazy {
        val factory = VacanciesRoutesFactory()
        listOf(factory.savingVacancy(save), factory.requirementExtraction(extract), factory.vacancy(show))
    }

    /**
     * What this module answers when other modules say something happened: an account being deleted erases its
     * vacancies.
     */
    public val subscribers: List<EventSubscriber<*>> by lazy {
        listOf(EraseVacanciesOnAccountDeletedSubscriber(repository))
    }

    override fun toString(): String = "VacanciesWiring"
}
