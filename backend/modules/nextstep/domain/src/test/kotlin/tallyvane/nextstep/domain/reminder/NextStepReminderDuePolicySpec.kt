package tallyvane.nextstep.domain.reminder

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import tallyvane.nextstep.domain.step.HomeScreenNextStep
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZoneOffset
import kotlin.time.Instant
import kotlin.uuid.Uuid

private val ADA: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000a1")
private val APPLICATION_ID: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000b1")
private val VACANCY_ID: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000c1")
private val KYIV: ZoneId = ZoneOffset.ofHours(2)
private val PACIFIC: ZoneId = ZoneOffset.ofHours(-8)
private val INTERVIEW_AT_FIFTEEN_IN_KYIV: Instant = Instant.parse("2026-12-04T13:00:00Z")
private val QUESTIONS: HomeScreenNextStep = HomeScreenNextStep.OpenVacancyQuestions(VACANCY_ID, "Acme", 2)
private val INTERVIEW: HomeScreenNextStep = HomeScreenNextStep.InterviewToday(
    APPLICATION_ID,
    "Acme",
    INTERVIEW_AT_FIFTEEN_IN_KYIV,
)

private fun settingsWith(
    frequency: NextStepReminderFrequency,
    zone: ZoneId = KYIV,
    pausedUntil: Instant? = null,
): NextStepReminderSettings = NextStepReminderSettings.restore(
    ADA,
    NextStepReminderChoice(frequency, NextStepReminderChannel.InApp, zone),
    pausedUntil,
)

private fun moment(now: String, lastSentOnOfSameKind: LocalDate? = null): ReminderMoment =
    ReminderMoment(Instant.parse(now), lastSentOnOfSameKind)

class NextStepReminderDuePolicySpec :
    StringSpec(
        {
            "is not due again on the same day in the person's zone" {
                val policy = NextStepReminderDuePolicy()

                val due = policy.isDue(
                    settingsWith(NextStepReminderFrequency.DailyAtNine, PACIFIC),
                    QUESTIONS,
                    moment("2026-12-05T03:00:00Z", LocalDate.parse("2026-12-04")),
                )

                due shouldBe false
            }

            "is due again on a new day in the person's zone" {
                val policy = NextStepReminderDuePolicy()

                val due = policy.isDue(
                    settingsWith(NextStepReminderFrequency.DailyAtNine, KYIV),
                    QUESTIONS,
                    moment("2026-12-05T10:00:00Z", LocalDate.parse("2026-12-04")),
                )

                due shouldBe true
            }

            "is not due while a pause is running" {
                val policy = NextStepReminderDuePolicy()
                val paused = settingsWith(
                    NextStepReminderFrequency.DailyAtNine,
                    KYIV,
                    Instant.parse("2026-12-05T10:00:00Z"),
                )

                policy.isDue(paused, QUESTIONS, moment("2026-12-04T10:00:00Z")) shouldBe false
            }

            "is due with the frequency from before the pause once the pause is over" {
                val policy = NextStepReminderDuePolicy()
                val ended = settingsWith(
                    NextStepReminderFrequency.DailyAtNine,
                    KYIV,
                    Instant.parse("2026-12-04T09:00:00Z"),
                )

                policy.isDue(ended, QUESTIONS, moment("2026-12-04T10:00:00Z")) shouldBe true
            }

            "is never due for a first visit or when nothing is urgent" {
                val policy = NextStepReminderDuePolicy()
                val settings = settingsWith(NextStepReminderFrequency.DailyAtNine)

                val noon = moment("2026-12-04T10:00:00Z")

                policy.isDue(settings, HomeScreenNextStep.FirstVisit(), noon) shouldBe false
                policy.isDue(settings, HomeScreenNextStep.NothingUrgent(), noon) shouldBe false
            }

            "sends open questions only to people who asked for the daily reminder" {
                val policy = NextStepReminderDuePolicy()

                policy.isDue(
                    settingsWith(NextStepReminderFrequency.OnlyWhenImportant),
                    QUESTIONS,
                    moment("2026-12-04T10:00:00Z"),
                ) shouldBe false
            }

            "sends open questions only from nine in the morning in the person's zone" {
                val policy = NextStepReminderDuePolicy()
                val settings = settingsWith(NextStepReminderFrequency.DailyAtNine, KYIV)

                policy.isDue(settings, QUESTIONS, moment("2026-12-04T06:59:00Z")) shouldBe false
                policy.isDue(settings, QUESTIONS, moment("2026-12-04T07:00:00Z")) shouldBe true
            }

            "does not send an interview reminder before nine when the interview is later in the day" {
                val policy = NextStepReminderDuePolicy()

                policy.isDue(
                    settingsWith(NextStepReminderFrequency.OnlyWhenImportant, KYIV),
                    INTERVIEW,
                    moment("2026-12-04T06:00:00Z"),
                ) shouldBe false
            }

            "sends an interview reminder from nine when the interview is later in the day" {
                val policy = NextStepReminderDuePolicy()

                policy.isDue(
                    settingsWith(NextStepReminderFrequency.OnlyWhenImportant, KYIV),
                    INTERVIEW,
                    moment("2026-12-04T07:00:00Z"),
                ) shouldBe true
            }

            "sends an interview reminder early when the interview starts before nine" {
                val policy = NextStepReminderDuePolicy()
                val earlyInterview = HomeScreenNextStep.InterviewToday(
                    APPLICATION_ID,
                    "Acme",
                    Instant.parse("2026-12-04T05:00:00Z"),
                )

                policy.isDue(
                    settingsWith(NextStepReminderFrequency.OnlyWhenImportant, KYIV),
                    earlyInterview,
                    moment("2026-12-04T04:30:00Z"),
                ) shouldBe true
            }

            "does not send an interview reminder once the interview has started" {
                val policy = NextStepReminderDuePolicy()
                val settings = settingsWith(NextStepReminderFrequency.OnlyWhenImportant, KYIV)

                policy.isDue(settings, INTERVIEW, moment("2026-12-04T13:00:00Z")) shouldBe false
                policy.isDue(settings, INTERVIEW, moment("2026-12-04T13:30:00Z")) shouldBe false
            }

            "tells the kind of reminder each step is sent as" {
                val policy = NextStepReminderDuePolicy()

                policy.kindOf(INTERVIEW) shouldBe NextStepReminderKind.Interview
                policy.kindOf(QUESTIONS) shouldBe NextStepReminderKind.Question
                policy.kindOf(HomeScreenNextStep.FirstVisit()) shouldBe null
                policy.kindOf(HomeScreenNextStep.NothingUrgent()) shouldBe null
            }

            "a question reminder sent today does not stop an interview reminder" {
                val policy = NextStepReminderDuePolicy()
                val sentToday = mapOf(NextStepReminderKind.Question to LocalDate.parse("2026-12-04"))
                val lastInterviewSent = policy.kindOf(INTERVIEW)?.let { sentToday[it] }

                policy.isDue(
                    settingsWith(NextStepReminderFrequency.OnlyWhenImportant, KYIV),
                    INTERVIEW,
                    moment("2026-12-04T07:00:00Z", lastInterviewSent),
                ) shouldBe true
            }

            "an interview reminder sent today does not stop a question reminder" {
                val policy = NextStepReminderDuePolicy()
                val sentToday = mapOf(NextStepReminderKind.Interview to LocalDate.parse("2026-12-04"))
                val lastQuestionSent = policy.kindOf(QUESTIONS)?.let { sentToday[it] }

                policy.isDue(
                    settingsWith(NextStepReminderFrequency.DailyAtNine, KYIV),
                    QUESTIONS,
                    moment("2026-12-04T10:00:00Z", lastQuestionSent),
                ) shouldBe true
            }

            "an interview reminder sent today stops another interview reminder the same day" {
                val policy = NextStepReminderDuePolicy()
                val sentToday = mapOf(NextStepReminderKind.Interview to LocalDate.parse("2026-12-04"))
                val lastInterviewSent = policy.kindOf(INTERVIEW)?.let { sentToday[it] }

                policy.isDue(
                    settingsWith(NextStepReminderFrequency.OnlyWhenImportant, KYIV),
                    INTERVIEW,
                    moment("2026-12-04T07:00:00Z", lastInterviewSent),
                ) shouldBe false
            }
        },
    )
