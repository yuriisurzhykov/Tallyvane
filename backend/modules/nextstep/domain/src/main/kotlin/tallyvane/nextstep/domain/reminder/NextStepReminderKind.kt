package tallyvane.nextstep.domain.reminder

/**
 * The kind of a reminder. An interview reminder and a question reminder are counted apart, so one day may carry one of
 * each.
 */
public enum class NextStepReminderKind {
    Interview,
    Question,
}
