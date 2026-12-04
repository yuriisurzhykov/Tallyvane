package tallyvane.vacancies.infrastructure.page

import tallyvane.platform.webpage.WebPageAddress
import tallyvane.platform.webpage.WebPageFetcher
import tallyvane.platform.webpage.WebPageFetchingOutcome
import tallyvane.vacancies.application.model.VacancyPageOutcome
import tallyvane.vacancies.application.port.page.VacancyPageFetcher

/**
 * [VacancyPageFetcher] over the platform's web page fetcher. Only a page that came back with text is read; every other
 * answer, including an address the platform refuses, is unreadable.
 */
internal class HttpVacancyPageFetcher(private val fetcher: WebPageFetcher) : VacancyPageFetcher {
    override suspend fun fetchText(link: String): VacancyPageOutcome {
        val address = WebPageAddress.of(link) ?: return VacancyPageOutcome.Unreadable()
        return when (val outcome = fetcher.fetch(address)) {
            is WebPageFetchingOutcome.Fetched ->
                if (outcome.text.isBlank()) {
                    VacancyPageOutcome.Unreadable()
                } else {
                    VacancyPageOutcome.Read(outcome.text, link)
                }
            else -> VacancyPageOutcome.Unreadable()
        }
    }

    override fun toString(): String = "HttpVacancyPageFetcher"
}
