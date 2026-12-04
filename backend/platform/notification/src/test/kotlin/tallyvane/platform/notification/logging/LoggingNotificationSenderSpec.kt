package tallyvane.platform.notification.logging

import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.string.shouldNotContain
import io.kotest.matchers.types.shouldBeInstanceOf
import org.slf4j.LoggerFactory
import tallyvane.platform.notification.Notification
import tallyvane.platform.notification.NotificationChannel
import tallyvane.platform.notification.NotificationSendingOutcome
import kotlin.uuid.Uuid

private val ACCOUNT = Uuid.parse("00000000-0000-7000-8000-0000000000a1")
private const val KIND = "reminder_due"
private const val TEXT = "Your interview is tomorrow at 10:00."

class LoggingNotificationSenderSpec :
    StringSpec({
        val log = LoggerFactory.getLogger(LoggingNotificationSenderSpec::class.java)

        "reports a logged notification as delivered" {
            val sender = LoggingNotificationSender(log)

            val outcome = sender.send(Notification(ACCOUNT, KIND, NotificationChannel.InApp, TEXT))

            outcome.shouldBeInstanceOf<NotificationSendingOutcome.Delivered>()
        }

        "keeps the text out of toString" {
            val notification = Notification(ACCOUNT, KIND, NotificationChannel.Email, TEXT)

            notification.toString() shouldNotContain TEXT
        }

        "refuses a kind that is not lowercase words joined by underscores" {
            shouldThrow<IllegalArgumentException> {
                Notification(ACCOUNT, "Reminder-Due", NotificationChannel.Telegram, TEXT)
            }
        }
    })
