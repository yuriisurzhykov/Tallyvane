package tallyvane.resume.application.command

import tallyvane.jobapplications.contract.command.ResumeBuiltHistoryCommand
import kotlin.time.Instant
import kotlin.uuid.Uuid

/**
 * A [ResumeBuiltHistoryCommand] that keeps every record it was asked to write, in order.
 */
class ResumeBuiltHistoryCommandFake : ResumeBuiltHistoryCommand {
    private val recorded = mutableListOf<Triple<Uuid, Uuid, Instant>>()

    /**
     * The records asked for so far, as account, vacancy and moment.
     */
    val records: List<Triple<Uuid, Uuid, Instant>> get() = recorded.toList()

    override fun recordResumeBuilt(account: Uuid, vacancyId: Uuid, at: Instant) {
        recorded += Triple(account, vacancyId, at)
    }

    override fun toString(): String = "ResumeBuiltHistoryCommandFake(${recorded.size})"
}
