package tallyvane.nextstep.application.usecase.sendreminders

import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import tallyvane.platform.kernel.Fallback
import kotlin.time.Duration

/**
 * Runs the reminder pass every [every] for as long as the coroutine it runs in lives.
 *
 * The first pass comes after [every] and not at start, so a process that restarts often does not send at every start.
 * A failed pass is handed to [onFailure] and the next one, [every] later, tries again. The application layer has no
 * logger, so the process that runs the sweep decides how a failure is written down.
 */
public class NextStepReminderSweep(
    private val useCase: SendDueNextStepRemindersUseCase,
    private val every: Duration,
    private val onFailure: (Throwable) -> Unit,
) {
    /**
     * Sends the due reminders until the coroutine is cancelled.
     */
    public suspend fun run() {
        while (currentCoroutineContext().isActive) {
            delay(every)
            pass()
        }
    }

    private suspend fun pass() {
        Fallback {
            useCase.sendDue()
            Unit
        }.orRecover { failure -> onFailure(failure) }
    }

    override fun toString(): String = "NextStepReminderSweep"
}
