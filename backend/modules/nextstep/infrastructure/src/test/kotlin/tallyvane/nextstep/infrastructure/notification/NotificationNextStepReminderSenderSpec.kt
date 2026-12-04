package tallyvane.nextstep.infrastructure.notification

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import tallyvane.nextstep.application.model.reminder.NextStepReminderSendingOutcome
import tallyvane.nextstep.application.model.reminder.NextStepReminderView
import tallyvane.nextstep.domain.reminder.NextStepReminderChannel
import tallyvane.nextstep.domain.reminder.NextStepReminderKind
import tallyvane.platform.notification.NotificationChannel
import tallyvane.platform.notification.NotificationSenderFake
import tallyvane.platform.notification.NotificationSendingOutcome
import java.time.ZoneId
import java.time.ZoneOffset
import kotlin.time.Instant
import kotlin.uuid.Uuid

private val ADA: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000a1")
private val INTERVIEW_AT: Instant = Instant.parse("2026-12-04T15:00:00Z")

/**
 * What the notification sender receives from a next-step reminder: the kind, the channel, the account and the sentence,
 * and the outcome the platform's answer turns into.
 */
class NotificationNextStepReminderSenderSpec : StringSpec() {
    init {
        "answers the sent outcome when the platform accepts the notification" {
            val outcome = NotificationNextStepReminderSender(NotificationSenderFake()).send(
                interview(company = "Acme", zone = ZoneOffset.UTC),
            )
            outcome.shouldBeInstanceOf<NextStepReminderSendingOutcome.Sent>()
        }

        "answers the failed outcome when the platform refuses the notification" {
            val refusing = NotificationSenderFake(NotificationSendingOutcome.Failed("unreachable"))
            val outcome = NotificationNextStepReminderSender(refusing).send(
                interview(company = "Acme", zone = ZoneOffset.UTC),
            )
            outcome.shouldBeInstanceOf<NextStepReminderSendingOutcome.Failed>()
        }

        "names the interview kind, the channel and the time in the person's zone" {
            val notifications = NotificationSenderFake()
            NotificationNextStepReminderSender(notifications).send(
                interview(company = "Acme", zone = ZoneId.of("Europe/Kyiv")),
            )
            val sent = notifications.sent.single()
            sent.kind shouldBe "interview_today"
            sent.channel shouldBe NotificationChannel.Telegram
            sent.account shouldBe ADA
            sent.text shouldBe "You have an interview today at 17:00 with Acme."
        }

        "leaves the company out of the sentence when the reminder carries none" {
            val notifications = NotificationSenderFake()
            NotificationNextStepReminderSender(notifications).send(
                interview(company = null, zone = ZoneOffset.UTC),
            )
            notifications.sent.single().text shouldBe "You have an interview today at 15:00."
        }

        "counts the open questions in the sentence of a question reminder" {
            val notifications = NotificationSenderFake()
            NotificationNextStepReminderSender(notifications).send(question(count = 2))
            val sent = notifications.sent.single()
            sent.kind shouldBe "open_vacancy_questions"
            sent.channel shouldBe NotificationChannel.InApp
            sent.text shouldBe "You have 2 open vacancy questions to answer."
        }

        "uses the singular for one open question" {
            val notifications = NotificationSenderFake()
            NotificationNextStepReminderSender(notifications).send(question(count = 1))
            notifications.sent.single().text shouldBe "You have 1 open vacancy question to answer."
        }
    }

    private fun interview(company: String?, zone: ZoneId): NextStepReminderView = NextStepReminderView(
        ADA,
        NextStepReminderKind.Interview,
        NextStepReminderChannel.Telegram,
        company,
        INTERVIEW_AT,
        zone,
        null,
    )

    private fun question(count: Int): NextStepReminderView = NextStepReminderView(
        ADA,
        NextStepReminderKind.Question,
        NextStepReminderChannel.InApp,
        null,
        null,
        ZoneOffset.UTC,
        count,
    )
}
