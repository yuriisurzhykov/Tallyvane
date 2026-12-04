package tallyvane.vacancies.infrastructure

import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.shouldBe
import tallyvane.platform.webpage.WebPageFetcherFake
import tallyvane.platform.webpage.WebPageFetchingOutcome
import tallyvane.vacancies.application.VacancyPageFetcherConformance
import tallyvane.vacancies.application.model.VacancyPageOutcome
import tallyvane.vacancies.application.port.page.VacancyPageFetcher
import tallyvane.vacancies.infrastructure.page.HttpVacancyPageFetcher
import java.net.URI

private const val LINK = "https://example.test/jobs/1"

class HttpVacancyPageFetcherSpec : VacancyPageFetcherConformance() {
    override fun fresh(): VacancyPageFetcher = HttpVacancyPageFetcher(WebPageFetcherFake())

    init {
        "reads the text of a page the platform fetched, with the link it came from" {
            val platform = WebPageFetcherFake(
                WebPageFetchingOutcome.Fetched("Backend engineer", URI.create(LINK)),
            )

            HttpVacancyPageFetcher(platform).fetchText(LINK) shouldBe VacancyPageOutcome.Read("Backend engineer", LINK)
        }

        "treats every failed fetch, and a page with no text, as unreadable" {
            val failures = listOf(
                WebPageFetchingOutcome.Forbidden(),
                WebPageFetchingOutcome.Unreachable(),
                WebPageFetchingOutcome.TooLarge(),
                WebPageFetchingOutcome.NotText(),
                WebPageFetchingOutcome.Fetched("  ", URI.create(LINK)),
            )

            failures.forEach { outcome ->
                HttpVacancyPageFetcher(WebPageFetcherFake(outcome)).fetchText(LINK) shouldBe
                    VacancyPageOutcome.Unreadable()
            }
        }

        "refuses an address that is not a web address without fetching it" {
            val platform = WebPageFetcherFake()

            HttpVacancyPageFetcher(platform).fetchText("ftp://example.test/jobs") shouldBe
                VacancyPageOutcome.Unreadable()

            platform.requested.shouldBeEmpty()
        }
    }
}
