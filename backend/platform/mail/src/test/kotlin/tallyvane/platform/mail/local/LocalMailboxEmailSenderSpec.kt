package tallyvane.platform.mail.local

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldNotContain
import io.kotest.matchers.types.shouldBeInstanceOf
import org.slf4j.LoggerFactory
import tallyvane.platform.kernel.ClockFake
import tallyvane.platform.kernel.IdGeneratorFake
import tallyvane.platform.mail.EmailAttachment
import tallyvane.platform.mail.EmailMessage
import tallyvane.platform.mail.EmailSendingOutcome
import java.nio.file.Files
import java.nio.file.Path
import kotlin.time.Instant

private val SENT_AT = Instant.parse("2026-01-02T03:04:05Z")
private const val RECIPIENT = "alice@example.com"
private const val SUBJECT = "Your application"
private const val BODY = "Thank you for applying."
private const val FIRST_ID = "00000000-0000-7000-8000-000000000001"

class LocalMailboxEmailSenderSpec :
    StringSpec({
        val log = LoggerFactory.getLogger(LocalMailboxEmailSenderSpec::class.java)
        val stamp = "${SENT_AT.toEpochMilliseconds()}-$FIRST_ID"
        val withTemporaryFolder: suspend (suspend (Path) -> Unit) -> Unit = { block ->
            val root = Files.createTempDirectory("local-mailbox-spec")
            try {
                block(root)
            } finally {
                root.toFile().deleteRecursively()
            }
        }

        "writes one letter file with the recipient, subject and text" {
            withTemporaryFolder { root ->
                val directory = root.resolve("mailbox")
                val sender = LocalMailboxEmailSender(directory, ClockFake(SENT_AT), IdGeneratorFake(), log)

                val outcome = sender.send(EmailMessage(RECIPIENT, SUBJECT, BODY))

                outcome.shouldBeInstanceOf<EmailSendingOutcome.Sent>()
                directory.toFile().listFiles()!!.map { it.name } shouldBe listOf("$stamp.eml")
                Files.readString(directory.resolve("$stamp.eml")) shouldBe
                    "To: $RECIPIENT\nSubject: $SUBJECT\n\n$BODY"
            }
        }

        "keeps an attachment next to the letter with unsafe characters removed" {
            withTemporaryFolder { root ->
                val directory = root.resolve("mailbox")
                val sender = LocalMailboxEmailSender(directory, ClockFake(SENT_AT), IdGeneratorFake(), log)
                val message = EmailMessage(
                    RECIPIENT,
                    SUBJECT,
                    BODY,
                    listOf(
                        EmailAttachment("../x", "text/plain", "escape".toByteArray()),
                        EmailAttachment("cv 2026?.pdf", "application/pdf", "pdf-bytes".toByteArray()),
                    ),
                )

                sender.send(message)

                directory.toFile().listFiles()!!.map { it.name }.toSet() shouldBe
                    setOf("$stamp.eml", "$stamp-..x", "$stamp-cv2026.pdf")
                Files.readString(directory.resolve("$stamp-cv2026.pdf")) shouldBe "pdf-bytes"
                root.toFile().listFiles()!!.map { it.name } shouldBe listOf("mailbox")
            }
        }

        "a line break in the subject does not start a new header" {
            withTemporaryFolder { root ->
                val directory = root.resolve("mailbox")
                val sender = LocalMailboxEmailSender(directory, ClockFake(SENT_AT), IdGeneratorFake(), log)

                sender.send(EmailMessage(RECIPIENT, "Hello\nBcc: spy@example.com", BODY))

                Files.readString(directory.resolve("$stamp.eml")) shouldBe
                    "To: $RECIPIENT\nSubject: Hello Bcc: spy@example.com\n\n$BODY"
            }
        }

        "a folder that cannot be written to is reported as rejected" {
            withTemporaryFolder { root ->
                val blocked = root.resolve("blocked")
                Files.writeString(blocked, "not a folder")
                val sender = LocalMailboxEmailSender(blocked, ClockFake(SENT_AT), IdGeneratorFake(), log)

                val outcome = sender.send(EmailMessage(RECIPIENT, SUBJECT, BODY))

                outcome.shouldBeInstanceOf<EmailSendingOutcome.Rejected>()
            }
        }

        "the text of a letter is left out of its toString" {
            val message = EmailMessage(RECIPIENT, SUBJECT, "Confidential salary offer")

            message.toString() shouldNotContain "Confidential salary offer"
        }

        "an attachment's toString leaves out its bytes" {
            val attachment = EmailAttachment("cv.pdf", "application/pdf", "secret-content".toByteArray())

            attachment.toString() shouldNotContain "secret-content"
        }
    })
