package tallyvane.platform.mail

/**
 * One letter to one recipient: who it goes to, what it says, and the files it carries.
 *
 * [toString] names the recipient and subject and gives the length of the text, but never the
 * text itself, so an accidental log line does not copy a letter's body.
 */
public class EmailMessage(
    public val recipient: String,
    public val subject: String,
    public val text: String,
    public val attachments: List<EmailAttachment> = emptyList(),
) {
    override fun equals(other: Any?): Boolean = other is EmailMessage &&
        recipient == other.recipient &&
        subject == other.subject &&
        text == other.text &&
        attachments == other.attachments

    override fun hashCode(): Int {
        var result = recipient.hashCode()
        result = 31 * result + subject.hashCode()
        result = 31 * result + text.hashCode()
        return 31 * result + attachments.hashCode()
    }

    override fun toString(): String = "EmailMessage(recipient=$recipient, subject=$subject, textLength=${text.length})"
}
