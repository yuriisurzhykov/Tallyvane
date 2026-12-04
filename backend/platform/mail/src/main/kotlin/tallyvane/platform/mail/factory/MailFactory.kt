package tallyvane.platform.mail.factory

import org.slf4j.Logger
import tallyvane.platform.kernel.Clock
import tallyvane.platform.kernel.IdGenerator
import tallyvane.platform.mail.EmailSender
import tallyvane.platform.mail.local.LocalMailboxEmailSender
import java.nio.file.Path

/**
 * The composition point for the mail port: the one place that decides which [EmailSender] runs.
 *
 * Feature modules and the server ask this factory for a sender and never name the implementation,
 * so swapping the local folder for a real mail service is a change here and in the server only.
 */
public class MailFactory {
    /**
     * A sender that writes letters as files into [directory], creating the folder when needed.
     */
    @Suppress("LongParameterList") // The four collaborators the local sender needs; none groups with another.
    public fun localMailbox(directory: Path, clock: Clock, ids: IdGenerator, log: Logger): EmailSender =
        LocalMailboxEmailSender(directory, clock, ids, log)
}
