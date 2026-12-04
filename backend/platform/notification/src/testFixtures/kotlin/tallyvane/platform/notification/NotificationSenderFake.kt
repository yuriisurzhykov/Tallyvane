package tallyvane.platform.notification

/**
 * A [NotificationSender] that records every notification it is handed and answers with a fixed [outcome].
 *
 * Lives in `src/testFixtures` so other modules' tests can check what they sent without a real channel.
 * It records notifications even when it answers [NotificationSendingOutcome.Failed], because a test
 * often needs to see what was attempted as well as what got through.
 */
public class NotificationSenderFake(
    private val outcome: NotificationSendingOutcome = NotificationSendingOutcome.Delivered(),
) : NotificationSender {
    private val recorded = mutableListOf<Notification>()

    /**
     * The notifications handed to [send], in the order they arrived.
     */
    public val sent: List<Notification>
        get() = recorded.toList()

    override suspend fun send(notification: Notification): NotificationSendingOutcome {
        recorded += notification
        return outcome
    }
}
