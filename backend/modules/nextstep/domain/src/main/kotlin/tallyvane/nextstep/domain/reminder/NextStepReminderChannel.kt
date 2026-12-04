package tallyvane.nextstep.domain.reminder

/**
 * Where a reminder is delivered: to Telegram, or only into the application.
 */
public enum class NextStepReminderChannel {
    Telegram,
    InApp,
}
