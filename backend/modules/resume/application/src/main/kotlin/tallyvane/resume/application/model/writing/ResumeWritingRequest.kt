package tallyvane.resume.application.model.writing

import tallyvane.resume.domain.line.ResumeSourceFact
import kotlin.uuid.Uuid

/**
 * What the model is asked to write lines from: the account it is charged to and the facts it may write from. Contact
 * details are never part of it, so the model never sees them.
 */
public class ResumeWritingRequest(public val account: Uuid, public val facts: List<ResumeSourceFact>) {
    override fun equals(other: Any?): Boolean = other is ResumeWritingRequest &&
        other.account == account &&
        other.facts == facts

    override fun hashCode(): Int = listOf(account, facts).hashCode()

    override fun toString(): String = "ResumeWritingRequest($account, facts=${facts.size})"
}
