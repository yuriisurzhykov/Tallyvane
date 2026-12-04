package tallyvane.server

import tallyvane.catalog.contract.SkillCatalog
import tallyvane.experience.application.flow.ExperienceRecordingFlow
import tallyvane.experience.application.flow.ExperienceRepositories
import tallyvane.experience.application.usecase.correct.CorrectExperienceFactUseCase
import tallyvane.experience.application.usecase.record.RecordWorkExperienceFromWordsUseCase
import tallyvane.experience.application.usecase.showoverview.ShowWorkExperienceOverviewUseCase
import tallyvane.experience.application.usecase.showworkplaceentries.ShowWorkplaceExperienceEntriesUseCase
import tallyvane.experience.infrastructure.factory.ExperienceInfrastructureFactory
import tallyvane.experience.web.factory.ExperienceRoutesFactory
import tallyvane.platform.events.EventPublisher
import tallyvane.platform.http.RouteModule
import tallyvane.platform.kernel.Clock
import tallyvane.platform.llm.core.Model

/**
 * `experience`: what a person has told about their work, as facts that quote their own words. Nothing here touches a
 * database until a request asks for it; each adapter runs inside the transaction of whoever asks.
 *
 * [events] is handed over lazily: the event bus is built from the subscribers of the modules, so the publisher
 * cannot be asked for while a wiring is being built.
 */
public class ExperienceWiring(
    private val platform: PlatformWiring,
    private val model: Model,
    private val catalog: SkillCatalog,
    events: () -> EventPublisher,
) {
    private val storage = ExperienceInfrastructureFactory()
    private val clock = Clock.Wall()
    private val publisher: EventPublisher by lazy(events)
    private val repositories by lazy {
        ExperienceRepositories(storage.entries(), storage.workplaces(), storage.facts())
    }
    private val transactions get() = platform.persistence.transactions
    private val extractor by lazy { storage.factExtractor(model, catalog.skills().map { it.slug }) }

    private val record by lazy {
        RecordWorkExperienceFromWordsUseCase.RecordWorkExperienceFromWords(
            ExperienceRecordingFlow(repositories, extractor, catalog, platform.ids, clock, publisher),
            repositories,
            storage.followUpQuestionWriter(model),
            transactions,
        )
    }

    private val correct by lazy {
        CorrectExperienceFactUseCase.CorrectExperienceFact(
            repositories,
            extractor,
            catalog,
            transactions,
            platform.ids,
            clock,
            publisher,
        )
    }

    private val overview by lazy {
        ShowWorkExperienceOverviewUseCase.ShowWorkExperienceOverview(repositories, transactions)
    }

    private val workplaceEntries by lazy {
        ShowWorkplaceExperienceEntriesUseCase.ShowWorkplaceExperienceEntries(repositories, transactions)
    }

    /**
     * The routes this module serves.
     */
    public val routes: List<RouteModule> by lazy {
        val factory = ExperienceRoutesFactory()
        listOf(
            factory.recording(record),
            factory.workExperience(overview),
            factory.workplaceExperience(workplaceEntries),
            factory.factCorrection(correct),
        )
    }

    override fun toString(): String = "ExperienceWiring"
}
