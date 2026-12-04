package tallyvane.platform.mail

/**
 * The port through which features send letters.
 *
 * Features depend on this interface only; the implementation that talks to a real mail service
 * is chosen once, in the composition root, so replacing it does not touch any feature.
 */
public interface EmailSender {
    /**
     * Hands [message] to the mail service and reports what it did with it.
     */
    public suspend fun send(message: EmailMessage): EmailSendingOutcome
}
