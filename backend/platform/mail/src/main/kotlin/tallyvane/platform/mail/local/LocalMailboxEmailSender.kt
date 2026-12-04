package tallyvane.platform.mail.local

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.slf4j.Logger
import tallyvane.platform.kernel.Clock
import tallyvane.platform.kernel.IdGenerator
import tallyvane.platform.mail.EmailAttachment
import tallyvane.platform.mail.EmailMessage
import tallyvane.platform.mail.EmailSender
import tallyvane.platform.mail.EmailSendingOutcome
import java.io.IOException
import java.nio.charset.StandardCharsets
import java.nio.file.Files
import java.nio.file.Path

/**
 * Writes each letter as a `.eml` file into a folder, instead of sending it.
 *
 * It stands in for a real mail service until one is connected; the folder can be read by a person
 * during development. File names start with the send time and a generated id, so the folder sorts
 * by time and two letters never share a name.
 */
internal class LocalMailboxEmailSender(
    private val directory: Path,
    private val clock: Clock,
    private val ids: IdGenerator,
    private val log: Logger,
) : EmailSender {
    override suspend fun send(message: EmailMessage): EmailSendingOutcome = withContext(Dispatchers.IO) {
        try {
            Files.createDirectories(directory)
            val stamp = "${clock.now().toEpochMilliseconds()}-${ids.next()}"
            val content = render(message, stamp)
            Files.writeString(directory.resolve("$stamp.eml"), content, StandardCharsets.UTF_8)
            log.info(
                "Letter written to local mailbox: recipient={}, subject={}, bytes={}",
                message.recipient,
                message.subject,
                content.toByteArray(StandardCharsets.UTF_8).size,
            )
            EmailSendingOutcome.Sent()
        } catch (failure: IOException) {
            EmailSendingOutcome.Rejected(failure.message.orEmpty())
        }
    }

    private fun render(message: EmailMessage, stamp: String): String {
        val header = StringBuilder()
            .append("To: ").append(singleLine(message.recipient)).append('\n')
            .append("Subject: ").append(singleLine(message.subject)).append('\n')
            .append('\n')
            .append(message.text)
        message.attachments.forEach { attachment ->
            writeAttachment(attachment, stamp)
            header.append("\nAttachment: ")
                .append(cleanFileName(attachment.fileName))
                .append(" (").append(attachment.bytes.size).append(')')
        }
        return header.toString()
    }

    private fun writeAttachment(attachment: EmailAttachment, stamp: String) {
        val name = "$stamp-${cleanFileName(attachment.fileName)}"
        Files.write(directory.resolve(name), attachment.bytes)
    }

    /**
     * Keeps only letters, digits, dots, dashes and underscores. Separators are dropped, so a name
     * such as `../x` cannot point outside [directory].
     */
    private fun cleanFileName(name: String): String =
        name.filter { it.isLetterOrDigit() || it == '.' || it == '-' || it == '_' }

    /**
     * Headers are one line each; a line break inside a recipient or subject would start a new header.
     */
    private fun singleLine(value: String): String = value.replace('\r', ' ').replace('\n', ' ')
}
