package tallyvane.nextstep.application.usecase.sendreminders

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import tallyvane.experience.contract.model.ExperienceFactView
import tallyvane.experience.contract.model.WorkExperienceView
import tallyvane.jobapplications.contract.model.JobApplicationView
import tallyvane.nextstep.application.flow.NextStepFlow
import tallyvane.nextstep.application.flow.NextStepReminderRepositories
import tallyvane.nextstep.application.port.notification.NextStepReminderSenderFake
import tallyvane.nextstep.application.port.storage.NextStepReminderSettingsRepositoryFake
import tallyvane.nextstep.application.port.storage.SentNextStepReminderRepositoryFake
import tallyvane.nextstep.application.query.JobApplicationQueryFake
import tallyvane.nextstep.application.query.VacancyComparisonQueryFake
import tallyvane.nextstep.application.query.WorkExperienceQueryFake
import tallyvane.nextstep.domain.reminder.NextStepReminderChannel
import tallyvane.nextstep.domain.reminder.NextStepReminderChoice
import tallyvane.nextstep.domain.reminder.NextStepReminderFrequency
import tallyvane.nextstep.domain.reminder.NextStepReminderKind
import tallyvane.nextstep.domain.reminder.NextStepReminderSettings
import tallyvane.platform.kernel.ClockFake
import tallyvane.platform.kernel.TransactionRunnerFake
import tallyvane.vacancymatching.contract.model.VacancyComparisonSummaryView
import java.time.LocalDate
import java.time.ZoneOffset
import kotlin.time.Instant
import kotlin.uuid.Uuid

private val ADA: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000a1")
private val GRACE: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000a2")
private val VACANCY: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000c1")
private val OTHER_VACANCY: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000c2")
private val APPLICATION: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000b1")
private val OTHER_APPLICATION: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000b2")
private val FACT: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000d1")
private val BEFORE_NINE: Instant = Instant.parse("2026-12-04T08:00:00Z")
private val NINE_THIRTY: Instant = Instant.parse("2026-12-04T09:30:00Z")
private val NOON: Instant = Instant.parse("2026-12-04T12:00:00Z")
private val TODAY: LocalDate = LocalDate.of(2026, 12, 4)
private val CREATED: Instant = Instant.parse("2026-12-01T10:00:00Z")

/**
 * The reminder pass: what is due, what is sent once a day, how a failed send is retried, and how one account's failure
 * leaves the others alone.
 */
class SendDueNextStepRemindersSpec : StringSpec() {
    private var settings = NextStepReminderSettingsRepositoryFake()
    private var sent = SentNextStepReminderRepositoryFake()
    private var experience = WorkExperienceQueryFake()
    private var applications = JobApplicationQueryFake()
    private var comparisons = VacancyComparisonQueryFake()
    private var sender = NextStepReminderSenderFake()
    private var transactions = TransactionRunnerFake()

    private fun passAt(now: Instant): SendDueNextStepRemindersUseCase.SendDueNextStepReminders =
        SendDueNextStepRemindersUseCase.SendDueNextStepReminders(
            NextStepReminderRepositories(settings, sent),
            NextStepFlow(experience, applications, comparisons),
            sender,
            ClockFake(now),
            transactions,
        )

    init {
        beforeTest {
            settings = NextStepReminderSettingsRepositoryFake()
            sent = SentNextStepReminderRepositoryFake()
            experience = WorkExperienceQueryFake()
            applications = JobApplicationQueryFake()
            comparisons = VacancyComparisonQueryFake()
            sender = NextStepReminderSenderFake()
            transactions = TransactionRunnerFake()
        }

        "sends a question reminder once the clock passes nine, and never twice on one day" {
            prepareWithQuestions(ADA, dailyAtNine(ZoneOffset.UTC))
            passAt(NINE_THIRTY).sendDue() shouldBe SendDueNextStepRemindersOutcome.Completed(1, 0)
            sender.sentReminders.map { it.kind } shouldBe listOf(NextStepReminderKind.Question)
            passAt(NINE_THIRTY).sendDue() shouldBe SendDueNextStepRemindersOutcome.Completed(0, 0)
        }

        "sends no question before nine in the zone of the person" {
            prepareWithQuestions(ADA, dailyAtNine(ZoneOffset.UTC))
            passAt(BEFORE_NINE).sendDue() shouldBe SendDueNextStepRemindersOutcome.Completed(0, 0)
        }

        "counts nine in the zone of the person, not in UTC" {
            prepareWithQuestions(ADA, dailyAtNine(ZoneOffset.ofHours(2)))
            val sevenThirtyUtc = Instant.parse("2026-12-04T07:30:00Z")
            passAt(sevenThirtyUtc).sendDue() shouldBe SendDueNextStepRemindersOutcome.Completed(1, 0)
        }

        "sends an interview reminder even when a question reminder went out earlier that day" {
            prepareWithInterviewAndQuestions(ADA, onlyWhenImportant())
            sent.claim(ADA, NextStepReminderKind.Question, TODAY)
            passAt(NINE_THIRTY).sendDue() shouldBe SendDueNextStepRemindersOutcome.Completed(1, 0)
            sender.sentReminders.map { it.kind } shouldBe listOf(NextStepReminderKind.Interview)
        }

        "still sends the question when the interview of the day was already sent" {
            prepareWithInterviewAndQuestions(ADA, dailyAtNine(ZoneOffset.UTC))
            sent.claim(ADA, NextStepReminderKind.Interview, TODAY)
            passAt(NINE_THIRTY).sendDue() shouldBe SendDueNextStepRemindersOutcome.Completed(1, 0)
            sender.sentReminders.map { it.kind } shouldBe listOf(NextStepReminderKind.Question)
        }

        "retries a failed send once and counts it sent when the retry goes through" {
            prepareWithQuestions(ADA, dailyAtNine(ZoneOffset.UTC))
            sender.failNext(1)
            passAt(NINE_THIRTY).sendDue() shouldBe SendDueNextStepRemindersOutcome.Completed(1, 0)
        }

        "counts a reminder failed when both attempts fail, and does not send it again that day" {
            prepareWithQuestions(ADA, dailyAtNine(ZoneOffset.UTC))
            sender.failNext(2)
            passAt(NINE_THIRTY).sendDue() shouldBe SendDueNextStepRemindersOutcome.Completed(0, 1)
            passAt(NINE_THIRTY).sendDue() shouldBe SendDueNextStepRemindersOutcome.Completed(0, 0)
        }

        "a failed send for one account does not stop the next account" {
            prepareWithQuestions(ADA, dailyAtNine(ZoneOffset.UTC))
            prepareWithQuestions(GRACE, dailyAtNine(ZoneOffset.UTC))
            sender.failNext(2)
            passAt(NINE_THIRTY).sendDue() shouldBe SendDueNextStepRemindersOutcome.Completed(1, 1)
        }

        "sends nothing to an account that never saved its settings" {
            experience.keep(ADA, experienceWithFact())
            applications.keep(ADA, listOf(application(APPLICATION, VACANCY, "not_sent", null)))
            comparisons.keep(ADA, listOf(VacancyComparisonSummaryView(VACANCY, 2, CREATED)))
            passAt(NINE_THIRTY).sendDue() shouldBe SendDueNextStepRemindersOutcome.Completed(0, 0)
        }

        "claims a reminder in a transaction of its own, after the reads" {
            prepareWithQuestions(ADA, dailyAtNine(ZoneOffset.UTC))
            passAt(NINE_THIRTY).sendDue()
            transactions.endings.count { it == TransactionRunnerFake.Ending.Committed } shouldBe 1
        }
    }

    private fun prepareWithQuestions(account: Uuid, choice: NextStepReminderChoice) {
        settings.save(NextStepReminderSettings.initial(account).changed(choice, CREATED))
        experience.keep(account, experienceWithFact())
        applications.keep(account, listOf(application(APPLICATION, VACANCY, "not_sent", null)))
        comparisons.keep(account, listOf(VacancyComparisonSummaryView(VACANCY, 2, CREATED)))
    }

    private fun prepareWithInterviewAndQuestions(account: Uuid, choice: NextStepReminderChoice) {
        settings.save(NextStepReminderSettings.initial(account).changed(choice, CREATED))
        experience.keep(account, experienceWithFact())
        applications.keep(
            account,
            listOf(
                application(OTHER_APPLICATION, OTHER_VACANCY, "interview", NOON),
                application(APPLICATION, VACANCY, "not_sent", null),
            ),
        )
        comparisons.keep(account, listOf(VacancyComparisonSummaryView(VACANCY, 2, CREATED)))
    }

    private fun dailyAtNine(zone: ZoneOffset): NextStepReminderChoice =
        NextStepReminderChoice(NextStepReminderFrequency.DailyAtNine, NextStepReminderChannel.InApp, zone)

    private fun onlyWhenImportant(): NextStepReminderChoice = NextStepReminderChoice(
        NextStepReminderFrequency.OnlyWhenImportant,
        NextStepReminderChannel.InApp,
        ZoneOffset.UTC,
    )

    private fun application(id: Uuid, vacancy: Uuid, status: String, interviewAt: Instant?): JobApplicationView =
        JobApplicationView(id, vacancy, "Acme", "Engineer", status, status, interviewAt, null, CREATED)

    private fun experienceWithFact(): WorkExperienceView = WorkExperienceView(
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
                CREATED,
            ),
        ),
        emptyList(),
        1L,
    )
}
