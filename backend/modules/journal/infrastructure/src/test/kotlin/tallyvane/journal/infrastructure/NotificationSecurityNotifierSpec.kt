package tallyvane.journal.infrastructure

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldNotContain
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import tallyvane.journal.domain.DeviceLabel
import tallyvane.journal.domain.Entry
import tallyvane.platform.notification.Notification
import tallyvane.platform.notification.NotificationChannel
import tallyvane.platform.notification.NotificationSenderFake
import kotlin.time.Instant
import kotlin.uuid.Uuid

private val ADA = Uuid.parse("00000000-0000-7000-8000-000000000001")
private val SESSION = Uuid.parse("00000000-0000-7000-8000-0000000000e1")
private val AT = Instant.parse("2026-10-06T09:00:00Z")
private val NAMED_IN_CITY = DeviceLabel("chrome", "windows", false, "Work laptop", "Seattle")

class NotificationSecurityNotifierSpec :
    StringSpec(
        {
            "sends a notable entry once, as one in-app notification to its account" {
                val sender = NotificationSenderFake()

                notifierOver(sender).notify(Entry.totpTurnedOff(ADA, AT, NAMED_IN_CITY))

                sender.sent.single() shouldBe Notification(
                    ADA,
                    "security_event",
                    NotificationChannel.InApp,
                    "Two-step sign-in was turned off on a chrome device on windows.",
                )
            }

            "does not send an entry that is not notable" {
                val sender = NotificationSenderFake()

                notifierOver(sender).notify(Entry.totpTurnedOn(ADA, AT, NAMED_IN_CITY))

                sender.sent shouldBe emptyList()
            }

            "does not put the name of the device or its city in the text" {
                val sender = NotificationSenderFake()

                notifierOver(sender).notify(
                    Entry.signedIn(ADA, AT, SESSION, NAMED_IN_CITY, firstFromDevice = true),
                )

                val text = sender.sent.single().text
                text shouldNotContain "Work laptop"
                text shouldNotContain "Seattle"
            }
        },
    )

private fun notifierOver(sender: NotificationSenderFake): NotificationSecurityNotifier =
    NotificationSecurityNotifier(sender, CoroutineScope(Dispatchers.Unconfined))
