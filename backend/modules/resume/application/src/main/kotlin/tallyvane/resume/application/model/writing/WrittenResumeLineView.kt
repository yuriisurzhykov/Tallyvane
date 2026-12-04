package tallyvane.resume.application.model.writing

import kotlin.uuid.Uuid

/**
 * One line the model wrote, with the ids of the facts it says it rests on. Untrusted: a flow checks it before it is
 * kept as a resume line.
 */
public class WrittenResumeLineView(public val factIds: List<Uuid>, public val text: String) {
    override fun equals(other: Any?): Boolean = other is WrittenResumeLineView &&
        other.factIds == factIds &&
        other.text == text

    override fun hashCode(): Int = listOf(factIds, text).hashCode()

    override fun toString(): String = "WrittenResumeLineView(${factIds.size} facts)"
}
