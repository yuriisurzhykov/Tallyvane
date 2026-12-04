package tallyvane.nextstep.application.port.notification

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.nulls.shouldNotBeNull
import tallyvane.nextstep.application.model.reminder.NextStepReminderView
import tallyvane.nextstep.domain.reminder.NextStepReminderChannel
import tallyvane.nextstep.domain.reminder.NextStepReminderKind
import java.time.ZoneOffset
import kotlin.uuid.Uuid

private val ADA: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000a1")

/**
 * The behaviour every reminder sender shows. A hostile company name still yields an outcome, never an exception.
 */
abstract class NextStepReminderSenderConformance : StringSpec() {
    protected abstract suspend fun fresh(): Subject

    interface Subject {
        val sender: NextStepReminderSender
    }

    init {
        "answers an outcome for a reminder whose text is hostile" {
            val subject = fresh()
            val reminder = NextStepReminderView(
                ADA,
                NextStepReminderKind.Question,
                NextStepReminderChannel.InApp,
                "<script>alert('x')</script>",
                null,
                ZoneOffset.UTC,
                2,
            )
            subject.sender.send(reminder).shouldNotBeNull()
        }
    }
}
