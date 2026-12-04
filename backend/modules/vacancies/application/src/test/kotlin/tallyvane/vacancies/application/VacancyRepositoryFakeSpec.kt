package tallyvane.vacancies.application

import tallyvane.platform.kernel.TransactionRunner
import tallyvane.platform.kernel.TransactionRunnerFake
import tallyvane.vacancies.application.port.storage.VacancyRepository

class VacancyRepositoryFakeSpec : VacancyRepositoryConformance() {
    override suspend fun fresh(): Subject = object : Subject {
        override val vacancies: VacancyRepository = VacancyRepositoryFake()
        override val transactions: TransactionRunner = TransactionRunnerFake()
    }
}
