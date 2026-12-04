package tallyvane.nextstep.application.usecase.showhome

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import tallyvane.experience.contract.model.ExperienceFactView
import tallyvane.experience.contract.model.WorkExperienceView
import tallyvane.jobapplications.contract.model.JobApplicationView
import tallyvane.nextstep.application.flow.NextStepFlow
import tallyvane.nextstep.application.port.storage.NextStepReminderSettingsRepositoryFake
import tallyvane.nextstep.application.query.JobApplicationQueryFake
import tallyvane.nextstep.application.query.VacancyComparisonQueryFake
import tallyvane.nextstep.application.query.WorkExperienceQueryFake
import tallyvane.nextstep.domain.reminder.NextStepReminderChannel
import tallyvane.nextstep.domain.reminder.NextStepReminderChoice
import tallyvane.nextstep.domain.reminder.NextStepReminderFrequency
import tallyvane.nextstep.domain.reminder.NextStepReminderSettings
import tallyvane.nextstep.domain.step.HomeScreenNextStep
import tallyvane.platform.kernel.ClockFake
import tallyvane.platform.kernel.TransactionRunnerFake
import java.time.ZoneId
import kotlin.time.Instant
import kotlin.uuid.Uuid

private val ADA: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000a1")
private val APPLICATION: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000b1")
private val VACANCY: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000c1")
private val FACT: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000d1")
private val NOW: Instant = Instant.parse("2026-12-04T08:00:00Z")
private val LATE_IN_UTC: Instant = Instant.parse("2026-12-04T23:30:00Z")
private val KYIV: ZoneId = ZoneId.of("Europe/Kyiv")

/**
 * The home screen use case: the step it shows, the zone it counts days in, and the one read it makes.
 */
class ShowHomeScreenNextStepSpec : StringSpec() {
    private var experience = WorkExperienceQueryFake()
    private var applications = JobApplicationQueryFake()
    private var comparisons = VacancyComparisonQueryFake()
    private var settings = NextStepReminderSettingsRepositoryFake()
    private var transactions = TransactionRunnerFake()

    private fun useCase(): ShowHomeScreenNextStepUseCase.ShowHomeScreenNextStep =
        ShowHomeScreenNextStepUseCase.ShowHomeScreenNextStep(
            NextStepFlow(experience, applications, comparisons),
            settings,
            ClockFake(NOW),
            transactions,
        )

    init {
        beforeTest {
            experience = WorkExperienceQueryFake()
            applications = JobApplicationQueryFake()
            comparisons = VacancyComparisonQueryFake()
            settings = NextStepReminderSettingsRepositoryFake()
            transactions = TransactionRunnerFake()
        }

        "shows the first visit to a person with nothing yet" {
            val outcome = useCase().show(ADA, null)
            (outcome as ShowHomeScreenNextStepOutcome.Shown).step.shouldBeInstanceOf<HomeScreenNextStep.FirstVisit>()
        }

        "counts an interview by the zone the request names" {
            experience.keep(ADA, EXPERIENCE)
            applications.keep(ADA, listOf(application()))
            val inKyiv = useCase().show(ADA, "Europe/Kyiv") as ShowHomeScreenNextStepOutcome.Shown
            val inUtc = useCase().show(ADA, "UTC") as ShowHomeScreenNextStepOutcome.Shown
            inKyiv.step.shouldBeInstanceOf<HomeScreenNextStep.NothingUrgent>()
            inUtc.step.shouldBeInstanceOf<HomeScreenNextStep.InterviewToday>()
        }

        "uses the zone the person stored when the request names none the platform knows" {
            experience.keep(ADA, EXPERIENCE)
            applications.keep(ADA, listOf(application()))
            settings.save(storedIn(KYIV))
            val outcome = useCase().show(ADA, "Mars/Olympus") as ShowHomeScreenNextStepOutcome.Shown
            outcome.step.shouldBeInstanceOf<HomeScreenNextStep.NothingUrgent>()
        }

        "reads inside one transaction and writes nothing" {
            useCase().show(ADA, null)
            transactions.endings shouldBe listOf(TransactionRunnerFake.Ending.RolledBack)
        }
    }

    private fun application(): JobApplicationView = JobApplicationView(
        APPLICATION,
        VACANCY,
        "Acme",
        "Engineer",
        "interview",
        "interview",
        LATE_IN_UTC,
        null,
        NOW,
    )

    private fun storedIn(zone: ZoneId): NextStepReminderSettings = NextStepReminderSettings.initial(ADA).changed(
        NextStepReminderChoice(NextStepReminderFrequency.OnlyWhenImportant, NextStepReminderChannel.InApp, zone),
        NOW,
    )

    private companion object {
        val EXPERIENCE = WorkExperienceView(
            emptyList(),
            listOf(
                ExperienceFactView(
                    FACT,
                    null,
                    "work",
                    "built APIs",
                    emptyList(),
                    emptyList(),
                    emptyList(),
                    emptyList(),
                    NOW,
                ),
            ),
            emptyList(),
            1L,
        )
    }
}
