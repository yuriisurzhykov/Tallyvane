package tallyvane.vacancies.application

import tallyvane.vacancies.application.model.VacancyPageOutcome
import tallyvane.vacancies.application.port.page.VacancyPageFetcher

/**
 * A [VacancyPageFetcher] that answers every call with one fixed [outcome] and records the links it was asked for.
 */
class VacancyPageFetcherFake(private val outcome: VacancyPageOutcome) : VacancyPageFetcher {
    private val asked = mutableListOf<String>()

    /**
     * The links asked for, in order.
     */
    val requested: List<String>
        get() = asked.toList()

    override suspend fun fetchText(link: String): VacancyPageOutcome {
        asked += link
        return outcome
    }

    override fun toString(): String = "VacancyPageFetcherFake"
}
