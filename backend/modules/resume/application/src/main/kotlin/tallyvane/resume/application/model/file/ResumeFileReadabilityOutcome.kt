package tallyvane.resume.application.model.file

/**
 * What checking a rendered file against its text answers: every line can be read back from it, or some cannot.
 */
public sealed interface ResumeFileReadabilityOutcome {
    /**
     * Every expected line is in the file, in the same order.
     */
    public class Readable : ResumeFileReadabilityOutcome {
        override fun equals(other: Any?): Boolean = other is Readable

        override fun hashCode(): Int = Readable::class.hashCode()

        override fun toString(): String = "Readable"
    }

    /**
     * Some expected lines cannot be read back. [missingLines] holds their text, which is the person's, so [toString]
     * shows only how many there are.
     */
    public class Unreadable(public val missingLines: List<String>) : ResumeFileReadabilityOutcome {
        override fun equals(other: Any?): Boolean = other is Unreadable && other.missingLines == missingLines

        override fun hashCode(): Int = missingLines.hashCode()

        override fun toString(): String = "Unreadable(${missingLines.size} lines)"
    }
}
