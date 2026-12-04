package tallyvane.resume.application.model.change

import kotlin.uuid.Uuid

/**
 * What checking a new text of a resume line answers: the ids of the facts the line rests on once the text is kept, or
 * the numbers and known names the text says that no fact of the person gives, which the person must confirm first.
 */
public sealed interface ResumeLineChangeCheck {
    /**
     * The text may be kept. [factIds] are the facts the line had, then the facts that back what the text gained.
     */
    public class Accepted(public val factIds: List<Uuid>) : ResumeLineChangeCheck {
        override fun equals(other: Any?): Boolean = other is Accepted && other.factIds == factIds

        override fun hashCode(): Int = factIds.hashCode()

        override fun toString(): String = "Accepted(${factIds.size} facts)"
    }

    /**
     * The text may not be kept yet. [unconfirmed] are the numbers and names no fact gives, as the text wrote them.
     */
    public class NeedsConfirmation(public val unconfirmed: List<String>) : ResumeLineChangeCheck {
        override fun equals(other: Any?): Boolean = other is NeedsConfirmation && other.unconfirmed == unconfirmed

        override fun hashCode(): Int = unconfirmed.hashCode()

        override fun toString(): String = "NeedsConfirmation(${unconfirmed.size} unconfirmed)"
    }
}
