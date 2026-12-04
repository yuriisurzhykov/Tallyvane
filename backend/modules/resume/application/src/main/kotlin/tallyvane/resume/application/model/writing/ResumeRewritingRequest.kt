package tallyvane.resume.application.model.writing

import tallyvane.resume.domain.line.ResumeSourceFact
import kotlin.uuid.Uuid

/**
 * What the model is asked to rewrite one line by: the account it is charged to, the line as it reads now, the
 * person's instruction and the facts the line rests on. Contact details are never part of it.
 */
public class ResumeRewritingRequest(
    public val account: Uuid,
    public val lineText: String,
    public val instruction: String,
    public val facts: List<ResumeSourceFact>,
) {
    override fun equals(other: Any?): Boolean = other is ResumeRewritingRequest &&
        other.account == account &&
        other.lineText == lineText &&
        other.instruction == instruction &&
        other.facts == facts

    override fun hashCode(): Int = listOf(account, lineText, instruction, facts).hashCode()

    override fun toString(): String = "ResumeRewritingRequest($account, facts=${facts.size})"
}
