package tallyvane.nextstep.domain.reminder

/**
 * How often a person wants the next step sent to them. [PausedForAWeek] is a choice only: a stored setting keeps the
 * frequency it had before the pause and the end of the pause in its own field.
 */
public enum class NextStepReminderFrequency {
    DailyAtNine,
    OnlyWhenImportant,
    PausedForAWeek,
}
