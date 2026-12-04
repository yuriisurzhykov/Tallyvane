package tallyvane.nextstep.application.port.notification

/**
 * The in-memory sender judged by the same suite a real channel is.
 */
class NextStepReminderSenderFakeSpec : NextStepReminderSenderConformance() {
    override suspend fun fresh(): Subject = object : Subject {
        override val sender: NextStepReminderSender = NextStepReminderSenderFake()
    }
}
