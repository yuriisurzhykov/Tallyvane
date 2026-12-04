package tallyvane.platform.notification

import kotlin.uuid.Uuid

/**
 * One message for one account, going to one channel, of one kind.
 *
 * [kind] names what happened, such as `reminder_due`, so a sender or a reader can tell messages
 * apart without parsing [text]. [toString] gives the sizes and identifiers but never [text], so an
 * accidental log line does not copy the person's words.
 */
public class Notification(
    public val account: Uuid,
    public val kind: String,
    public val channel: NotificationChannel,
    public val text: String,
) {
    init {
        require(kind.matches(KIND_PATTERN)) { "kind must be lowercase words joined by underscores" }
    }

    override fun equals(other: Any?): Boolean = other is Notification &&
        account == other.account &&
        kind == other.kind &&
        channel == other.channel &&
        text == other.text

    override fun hashCode(): Int {
        var result = account.hashCode()
        result = 31 * result + kind.hashCode()
        result = 31 * result + channel.hashCode()
        return 31 * result + text.hashCode()
    }

    override fun toString(): String =
        "Notification(account=$account, kind=$kind, channel=$channel, textLength=${text.length})"

    private companion object {
        val KIND_PATTERN = Regex("[a-z][a-z_]*")
    }
}
