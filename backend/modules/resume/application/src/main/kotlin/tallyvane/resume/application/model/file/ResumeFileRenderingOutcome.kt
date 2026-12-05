package tallyvane.resume.application.model.file

/**
 * What rendering a resume file answers: the bytes of the file, or the reason no file was made.
 */
public sealed interface ResumeFileRenderingOutcome {
    /**
     * The file was made. [pageCount] is null for a format that has no pages to count.
     */
    public class Rendered(public val bytes: ByteArray, public val pageCount: Int?) : ResumeFileRenderingOutcome {
        override fun equals(other: Any?): Boolean = other is Rendered &&
            other.bytes.contentEquals(bytes) &&
            other.pageCount == pageCount

        override fun hashCode(): Int = 31 * bytes.contentHashCode() + pageCount.hashCode()

        override fun toString(): String = "Rendered(${bytes.size} bytes, pages=$pageCount)"
    }

    /**
     * No file was made. [reason] is for the operator; it must not hold words of the person, and [toString] never shows
     * it for that reason.
     */
    public class Failed(public val reason: String) : ResumeFileRenderingOutcome {
        override fun equals(other: Any?): Boolean = other is Failed && other.reason == reason

        override fun hashCode(): Int = reason.hashCode()

        override fun toString(): String = "Failed"
    }
}
