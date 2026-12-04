package tallyvane.platform.mail

/**
 * An [EmailSender] that records every letter it is handed and answers with a fixed [outcome].
 *
 * Lives in `src/testFixtures` so features' tests can check what they sent without a mail service.
 * It records letters even when it answers [EmailSendingOutcome.Rejected], because a test often needs
 * to see what was attempted as well as what got through.
 */
public class EmailSenderFake(private val outcome: EmailSendingOutcome = EmailSendingOutcome.Sent()) : EmailSender {
    private val recorded = mutableListOf<EmailMessage>()

    /**
     * The letters handed to [send], in the order they arrived.
     */
    public val sent: List<EmailMessage>
        get() = recorded.toList()

    override suspend fun send(message: EmailMessage): EmailSendingOutcome {
        recorded += message
        return outcome
    }
}
