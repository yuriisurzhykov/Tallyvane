package tallyvane.vacancies.infrastructure.factory

import tallyvane.platform.llm.core.Model
import tallyvane.platform.webpage.WebPageFetcher
import tallyvane.vacancies.application.port.model.VacancyRequirementExtractor
import tallyvane.vacancies.application.port.page.VacancyPageFetcher
import tallyvane.vacancies.application.port.storage.VacancyRepository
import tallyvane.vacancies.infrastructure.model.LanguageModelVacancyRequirementExtractor
import tallyvane.vacancies.infrastructure.page.HttpVacancyPageFetcher
import tallyvane.vacancies.infrastructure.persistence.PostgresVacancyRepository

/**
 * Hands out the adapters of `vacancies` as the ports its application layer speaks to.
 */
public class VacanciesInfrastructureFactory {
    /**
     * Where saved vacancies and their requirements are kept.
     */
    public fun vacancies(): VacancyRepository = PostgresVacancyRepository()

    /**
     * The requirement extractor over [model], which may credit only the skill slugs in [skills].
     */
    public fun requirementExtractor(model: Model, skills: List<String>): VacancyRequirementExtractor =
        LanguageModelVacancyRequirementExtractor(model, skills)

    /**
     * The page fetcher over the platform's [fetcher].
     */
    public fun pageFetcher(fetcher: WebPageFetcher): VacancyPageFetcher = HttpVacancyPageFetcher(fetcher)

    override fun toString(): String = "VacanciesInfrastructureFactory(schema=vacancies)"
}
