package tallyvane.resume.application.usecase.rewrite

import kotlin.uuid.Uuid

/**
 * Asks for the line [lineId] of [account] to be rewritten by the person's [instruction], such as "shorter".
 */
public class RewriteResumeLineByInstructionRequest(
    public val account: Uuid,
    public val lineId: Uuid,
    public val instruction: String,
) {
    override fun equals(other: Any?): Boolean = other is RewriteResumeLineByInstructionRequest &&
        other.account == account &&
        other.lineId == lineId &&
        other.instruction == instruction

    override fun hashCode(): Int = listOf(account, lineId, instruction).hashCode()

    override fun toString(): String = "RewriteResumeLineByInstructionRequest($lineId, ${instruction.length} characters)"
}
