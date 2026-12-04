package tallyvane.platform.mail

/**
 * A file sent together with an [EmailMessage], such as a generated résumé document.
 *
 * The bytes are compared by content, not by reference. The text of the file is never printed by
 * [toString], so a log line about the attachment cannot leak what the file says.
 */
public class EmailAttachment(
    public val fileName: String,
    public val contentType: String,
    public val bytes: ByteArray,
) {
    override fun equals(other: Any?): Boolean = other is EmailAttachment &&
        fileName == other.fileName &&
        contentType == other.contentType &&
        bytes.contentEquals(other.bytes)

    override fun hashCode(): Int {
        var result = fileName.hashCode()
        result = 31 * result + contentType.hashCode()
        return 31 * result + bytes.contentHashCode()
    }

    override fun toString(): String = "EmailAttachment(fileName=$fileName, size=${bytes.size})"
}
