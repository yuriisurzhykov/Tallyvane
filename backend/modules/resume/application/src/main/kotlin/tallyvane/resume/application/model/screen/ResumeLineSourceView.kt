package tallyvane.resume.application.model.screen

import kotlin.time.Instant

/**
 * The proof of a resume line on the screen: the quote of the person's words and the moment they were said.
 */
public class ResumeLineSourceView(public val quote: String, public val saidAt: Instant) {
    override fun equals(other: Any?): Boolean = other is ResumeLineSourceView &&
        other.quote == quote &&
        other.saidAt == saidAt

    override fun hashCode(): Int = listOf(quote, saidAt).hashCode()

    override fun toString(): String = "ResumeLineSourceView($saidAt)"
}
