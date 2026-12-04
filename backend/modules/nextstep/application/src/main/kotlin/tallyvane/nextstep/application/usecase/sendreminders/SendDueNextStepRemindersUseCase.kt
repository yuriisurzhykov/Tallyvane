package tallyvane.nextstep.application.usecase.sendreminders

import tallyvane.nextstep.application.flow.NextStepFlow
import tallyvane.nextstep.application.flow.NextStepReminderViewAssembly
import tallyvane.nextstep.application.model.reading.NextStepReminderSettingsReading
import tallyvane.nextstep.application.model.reminder.NextStepReminderSendingOutcome
import tallyvane.nextstep.application.model.reminder.NextStepReminderView
import tallyvane.nextstep.application.model.zone.ZoneCalendar
import tallyvane.nextstep.application.port.notification.NextStepReminderSender
import tallyvane.nextstep.application.port.storage.NextStepReminderSettingsRepository
import tallyvane.nextstep.application.port.storage.SentNextStepReminderRepository
import tallyvane.nextstep.domain.reminder.NextStepReminderDuePolicy
import tallyvane.nextstep.domain.reminder.NextStepReminderSettings
import tallyvane.nextstep.domain.reminder.ReminderMoment
import tallyvane.nextstep.domain.step.HomeScreenNextStep
import tallyvane.platform.kernel.Clock
import tallyvane.platform.kernel.TransactionRunner
import tallyvane.platform.kernel.UseCase
import tallyvane.platform.kernel.Verdict
import java.time.LocalDate
import kotlin.time.Instant
import kotlin.uuid.Uuid

/**
 * Sends the reminders that are due now, to every account that has saved its settings.
 */
public interface SendDueNextStepRemindersUseCase : UseCase {
    /**
     * One pass over all accounts. Each reminder is claimed in its own transaction before it is sent, so a pass that
     * runs twice on one day sends each kind once.
     */
    public suspend fun sendDue(): SendDueNextStepRemindersOutcome

    /**
     * Reads the settings page by page; for each account reads what is due in a read-only transaction, claims each due
     * reminder in a transaction of its own, and sends it outside any transaction.
     */
    @Suppress("LongParameterList") // Six collaborators, each a port or a service of its own; grouping them would hide
    public class SendDueNextStepReminders(
        private val settings: NextStepReminderSettingsRepository,
        private val sent: SentNextStepReminderRepository,
        private val flow: NextStepFlow,
        private val sender: NextStepReminderSender,
        private val clock: Clock,
        private val transactions: TransactionRunner,
    ) : SendDueNextStepRemindersUseCase {
        private val reminders = NextStepReminderDuePolicy()
        private val calendar = ZoneCalendar()
        private val assembly = NextStepReminderViewAssembly()

        override suspend fun sendDue(): SendDueNextStepRemindersOutcome = sendPagesAfter(null, clock.now())

        private suspend fun sendPagesAfter(after: Uuid?, now: Instant): SendDueNextStepRemindersOutcome.Completed {
            val page = transactions.inTransaction { Verdict.Rollback(settings.page(after, PAGE_SIZE)) }
            val done = page.fold(SendDueNextStepRemindersOutcome.Completed(0, 0)) { sum, stored ->
                sum + sendFor(stored, now)
            }
            val last = page.lastOrNull()?.let { NextStepReminderSettingsReading.of(it).account }
            return if (page.size < PAGE_SIZE || last == null) done else done + sendPagesAfter(last, now)
        }

        private suspend fun sendFor(
            stored: NextStepReminderSettings,
            now: Instant,
        ): SendDueNextStepRemindersOutcome.Completed {
            val reading = NextStepReminderSettingsReading.of(stored)
            val due = transactions.inTransaction { Verdict.Rollback(dueSteps(reading, now)) }
            return due.fold(SendDueNextStepRemindersOutcome.Completed(0, 0)) { sum, step ->
                sum + sendStep(reading, step, now)
            }
        }

        private fun dueSteps(reading: NextStepReminderSettingsReading, now: Instant): List<HomeScreenNextStep> =
            flow.reminderStepsOf(reading.account, now, reading.choice.zone).filter { isDue(reading, it, now) }

        private fun isDue(reading: NextStepReminderSettingsReading, step: HomeScreenNextStep, now: Instant): Boolean {
            val kind = reminders.kindOf(step) ?: return false
            val moment = ReminderMoment(now, sent.lastSentOn(reading.account, kind))
            return reminders.isDue(reading.settings, step, moment)
        }

        private suspend fun sendStep(
            reading: NextStepReminderSettingsReading,
            step: HomeScreenNextStep,
            now: Instant,
        ): SendDueNextStepRemindersOutcome.Completed {
            val reminder = assembly.reminderOf(reading, step)
            val day = calendar.dayOf(now, reading.choice.zone)
            return if (reminder != null && claimed(reminder, day)) {
                completedOf(sendWithRetries(reminder, RETRIES_AFTER_FAILURE))
            } else {
                SendDueNextStepRemindersOutcome.Completed(0, 0)
            }
        }

        private suspend fun claimed(reminder: NextStepReminderView, day: LocalDate): Boolean =
            transactions.inTransaction {
                if (sent.claim(reminder.account, reminder.kind, day)) {
                    Verdict.Commit(true)
                } else {
                    Verdict.Rollback(false)
                }
            }

        /**
         * Sends [reminder], and sends it again while a send fails and [retriesLeft] is above zero.
         */
        private suspend fun sendWithRetries(
            reminder: NextStepReminderView,
            retriesLeft: Int,
        ): NextStepReminderSendingOutcome {
            val outcome = sender.send(reminder)
            return if (outcome is NextStepReminderSendingOutcome.Failed && retriesLeft > 0) {
                sendWithRetries(reminder, retriesLeft - 1)
            } else {
                outcome
            }
        }

        private fun completedOf(outcome: NextStepReminderSendingOutcome): SendDueNextStepRemindersOutcome.Completed =
            when (outcome) {
                is NextStepReminderSendingOutcome.Sent -> SendDueNextStepRemindersOutcome.Completed(1, 0)
                is NextStepReminderSendingOutcome.Failed -> SendDueNextStepRemindersOutcome.Completed(0, 1)
            }

        override fun toString(): String = "SendDueNextStepReminders"

        private companion object {
            const val PAGE_SIZE = 100
            const val RETRIES_AFTER_FAILURE = 1
        }
    }
}
