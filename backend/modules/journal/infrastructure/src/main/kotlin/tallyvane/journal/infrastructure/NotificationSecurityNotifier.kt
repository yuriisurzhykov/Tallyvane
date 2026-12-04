package tallyvane.journal.infrastructure

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import tallyvane.journal.application.port.SecurityNotifier
import tallyvane.journal.domain.Entry
import tallyvane.journal.domain.EntryKind
import tallyvane.platform.notification.Notification
import tallyvane.platform.notification.NotificationChannel
import tallyvane.platform.notification.NotificationSender
import kotlin.time.Instant
import kotlin.uuid.Uuid

/**
 * [SecurityNotifier] that sends each notable entry as a notification to its account, through `platform:notification`
 * (ADR-083).
 *
 * The notification text names the kind of event and the kind of device, and never the name of the device or the
 * city, which are the person's own. Sending runs on [scope] and is not waited for: the notifier is called inside the
 * transaction of the act, so a notification can leave even when that transaction later rolls back, as the log line
 * did before it.
 */
internal class NotificationSecurityNotifier(
    private val sender: NotificationSender,
    private val scope: CoroutineScope,
) : SecurityNotifier {
    override fun notify(entry: Entry) {
        if (!entry.isNotable()) return
        val told = Told().also { entry.writeTo(it) }
        scope.launch {
            sender.send(Notification(told.account(), KIND, NotificationChannel.InApp, told.text()))
        }
    }

    override fun toString(): String = "NotificationSecurityNotifier"

    /**
     * What an entry told, kept to build one notification from.
     */
    private class Told : Entry.Record {
        private var kind: EntryKind? = null
        private var account: Uuid? = null
        private var browser: String? = null
        private var platform: String? = null

        fun account(): Uuid = checkNotNull(account) { "An entry tells whose it is." }

        fun text(): String {
            val event = sentence(checkNotNull(kind) { "An entry tells what happened." })
            return if (browser == null || platform == null) {
                event
            } else {
                "$event on a $browser device on $platform."
            }
        }

        override fun entry(
            account: Uuid,
            kind: EntryKind,
            occurredAt: Instant,
            session: Uuid?,
            firstFromDevice: Boolean,
            codesLeft: Int?,
        ) {
            this.account = account
            this.kind = kind
        }

        override fun device(browser: String, platform: String, mobile: Boolean, name: String?, city: String?) {
            // Only the kind of device: the name and the city are the person's own and stay out of the text.
            this.browser = browser
            this.platform = platform
        }

        private fun sentence(kind: EntryKind): String = when (kind) {
            EntryKind.SignedIn -> "A new device signed in"
            EntryKind.TotpTurnedOff -> "Two-step sign-in was turned off"
            EntryKind.RecoveryCodeSpent -> "A recovery code was used"
            EntryKind.OtherDevicesSignedOut -> "Other devices were signed out"
            EntryKind.GuessingStopped -> "Sign-in was stopped after wrong codes"
            EntryKind.TotpTurnedOn -> "Two-step sign-in was turned on"
            EntryKind.RecoveryCodesReissued -> "New recovery codes were issued"
        }
    }

    private companion object {
        const val KIND = "security_event"
    }
}
