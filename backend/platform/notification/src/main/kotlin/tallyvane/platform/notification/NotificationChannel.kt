package tallyvane.platform.notification

/**
 * The place a notification is delivered to.
 *
 * Only the logging sender exists today; Telegram and email are named here so that features can
 * already say where they want a notification to go, and their senders are added later.
 */
public enum class NotificationChannel { InApp, Telegram, Email }
