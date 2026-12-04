package tallyvane.resume.application.model.writing

/**
 * How the model answered a request to write: with lines, with no usable answer, or not at all because today's budget
 * for model calls is spent.
 */
public sealed interface ResumeWritingOutcome {
    /**
     * The model wrote [lines]. They are untrusted until the flows check each line against its facts.
     */
    public class Written(public val lines: List<WrittenResumeLineView>) : ResumeWritingOutcome {
        override fun equals(other: Any?): Boolean = other is Written && other.lines == lines

        override fun hashCode(): Int = lines.hashCode()

        override fun toString(): String = "Written(${lines.size})"
    }

    /**
     * The model gave no usable answer.
     */
    public class Unavailable : ResumeWritingOutcome {
        override fun equals(other: Any?): Boolean = other is Unavailable

        override fun hashCode(): Int = Unavailable::class.hashCode()

        override fun toString(): String = "Unavailable"
    }

    /**
     * The daily budget for model calls is spent.
     */
    public class OverBudget : ResumeWritingOutcome {
        override fun equals(other: Any?): Boolean = other is OverBudget

        override fun hashCode(): Int = OverBudget::class.hashCode()

        override fun toString(): String = "OverBudget"
    }
}
