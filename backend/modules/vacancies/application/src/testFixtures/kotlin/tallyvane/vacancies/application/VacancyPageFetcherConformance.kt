package tallyvane.vacancies.application

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.types.shouldBeInstanceOf
import tallyvane.vacancies.application.model.VacancyPageOutcome
import tallyvane.vacancies.application.port.page.VacancyPageFetcher

/**
 * The behaviour every [VacancyPageFetcher] must show: a link that names no page is answered, not thrown.
 */
abstract class VacancyPageFetcherConformance : StringSpec() {
    protected abstract fun fresh(): VacancyPageFetcher

    init {
        "answers a link that names no page with an outcome, not an exception" {
            fresh().fetchText("not a link").shouldBeInstanceOf<VacancyPageOutcome>()
        }
    }
}
