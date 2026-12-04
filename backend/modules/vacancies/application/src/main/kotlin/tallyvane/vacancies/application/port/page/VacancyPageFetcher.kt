package tallyvane.vacancies.application.port.page

import tallyvane.vacancies.application.model.VacancyPageOutcome

/**
 * Reads the text of the page a person gave as a link to a vacancy.
 *
 * Never called inside a transaction, because reading a page takes seconds.
 */
public interface VacancyPageFetcher {
    /**
     * The visible text of the page at [link], or the fact that it cannot be read.
     */
    public suspend fun fetchText(link: String): VacancyPageOutcome
}
