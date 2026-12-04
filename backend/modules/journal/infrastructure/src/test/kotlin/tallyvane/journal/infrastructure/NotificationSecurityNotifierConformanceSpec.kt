package tallyvane.journal.infrastructure

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import tallyvane.journal.application.SecurityNotifierConformance
import tallyvane.journal.application.port.SecurityNotifier
import tallyvane.platform.notification.NotificationSenderFake

/**
 * The notification adapter, held to the suite every notifier passes.
 */
class NotificationSecurityNotifierConformanceSpec : SecurityNotifierConformance() {
    override fun fresh(): SecurityNotifier =
        NotificationSecurityNotifier(NotificationSenderFake(), CoroutineScope(Dispatchers.Unconfined))
}
