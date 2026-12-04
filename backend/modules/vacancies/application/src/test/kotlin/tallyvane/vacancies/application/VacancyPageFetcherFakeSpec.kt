package tallyvane.vacancies.application

import tallyvane.vacancies.application.model.VacancyPageOutcome
import tallyvane.vacancies.application.port.page.VacancyPageFetcher

class VacancyPageFetcherFakeSpec : VacancyPageFetcherConformance() {
    override fun fresh(): VacancyPageFetcher = VacancyPageFetcherFake(VacancyPageOutcome.Unreadable())
}
