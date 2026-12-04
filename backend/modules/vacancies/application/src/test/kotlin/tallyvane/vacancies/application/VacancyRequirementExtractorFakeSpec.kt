package tallyvane.vacancies.application

import tallyvane.vacancies.application.model.VacancyExtractionOutcome
import tallyvane.vacancies.application.port.model.VacancyRequirementExtractor

class VacancyRequirementExtractorFakeSpec : VacancyRequirementExtractorConformance() {
    override fun fresh(): VacancyRequirementExtractor =
        VacancyRequirementExtractorFake(VacancyExtractionOutcome.Unavailable())
}
