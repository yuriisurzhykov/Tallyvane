package tallyvane.jobapplications.application.subscriber

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import tallyvane.jobapplications.application.JobApplicationRepositoryFake
import tallyvane.jobapplications.domain.tracking.JobApplicationStatus
import tallyvane.platform.kernel.IdGeneratorFake
import tallyvane.vacancies.contract.event.VacancyRequirementsExtractedEvent
import tallyvane.vacancies.contract.event.VacancySavedEvent
import tallyvane.vacancies.contract.model.VacancyEmployerView
import kotlin.time.Instant
import kotlin.uuid.Uuid

private val ADA: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000a1")
private val VACANCY: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000b1")
private val AT: Instant = Instant.parse("2026-12-03T09:00:00Z")

class VacancyEventSubscribersSpec :
    StringSpec(
        {
            "saving a vacancy opens its application, and a repeated event does not open a second one" {
                val applications = JobApplicationRepositoryFake()
                val subscriber = CreateJobApplicationOnVacancySavedSubscriber(applications, IdGeneratorFake())
                val saved = VacancySavedEvent(ADA, VACANCY, AT)

                subscriber.on(saved)
                subscriber.on(saved)

                applications.ofAccount(ADA, null).single().vacancyId() shouldBe VACANCY
                applications.ofAccount(ADA, null).single().status() shouldBe JobApplicationStatus.NotSent
            }

            "the names the vacancy extracted are copied onto its application" {
                val applications = JobApplicationRepositoryFake()
                CreateJobApplicationOnVacancySavedSubscriber(applications, IdGeneratorFake())
                    .on(VacancySavedEvent(ADA, VACANCY, AT))

                CopyEmployerOnVacancyRequirementsExtractedSubscriber(applications).on(
                    VacancyRequirementsExtractedEvent(VACANCY, ADA, VacancyEmployerView("Acme", "Engineer"), AT),
                )

                val copied = applications.ofAccount(ADA, "acme").single()
                copied.vacancyId() shouldBe VACANCY
            }
        },
    )
