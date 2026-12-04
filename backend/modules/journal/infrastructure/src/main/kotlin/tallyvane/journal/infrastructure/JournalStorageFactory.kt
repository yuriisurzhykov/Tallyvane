package tallyvane.journal.infrastructure

import kotlinx.coroutines.CoroutineScope
import tallyvane.journal.application.port.Entries
import tallyvane.journal.application.port.SecurityNotifier
import tallyvane.platform.notification.NotificationSender

/**
 * Hands out what `journal` keeps entries in and tells them with, as the ports its application layer speaks to
 * (§4.3).
 *
 * The adapter runs inside a transaction the caller opened, so it holds no connection and building it needs no
 * database.
 */
public class JournalStorageFactory {
    /**
     * Where entries are kept.
     */
    public fun entries(): Entries = PostgresEntries(StoredKinds())

    /**
     * What tells the notable ones, by sending a notification through [sender] on [scope].
     */
    public fun notifier(sender: NotificationSender, scope: CoroutineScope): SecurityNotifier =
        NotificationSecurityNotifier(sender, scope)

    override fun toString(): String = "JournalStorageFactory(schema=journal)"
}
