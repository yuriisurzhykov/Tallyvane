package tallyvane.vacancies.application

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.shouldBe
import tallyvane.identity.contract.AccountDeleted
import tallyvane.identity.contract.AccountId
import tallyvane.vacancies.application.subscriber.EraseVacanciesOnAccountDeletedSubscriber
import tallyvane.vacancies.domain.vacancy.Vacancy
import kotlin.time.Instant
import kotlin.uuid.Uuid

private val VACANCY: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000b1")
private val ADA: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000a1")
private val AT: Instant = Instant.parse("2026-12-03T09:00:00Z")

class EraseVacanciesOnAccountDeletedSubscriberSpec :
    StringSpec(
        {
            "forgets the vacancies of the deleted account" {
                val vacancies = VacancyRepositoryFake()
                vacancies.save(Vacancy.saved(VACANCY, ADA, "Backend engineer.", null, AT))

                EraseVacanciesOnAccountDeletedSubscriber(vacancies).on(AccountDeleted(AccountId(ADA), AT))

                vacancies.ofAccount(ADA).shouldBeEmpty()
                vacancies.find(VACANCY) shouldBe null
            }
        },
    )
