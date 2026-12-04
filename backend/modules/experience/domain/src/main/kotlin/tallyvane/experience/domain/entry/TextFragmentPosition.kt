package tallyvane.experience.domain.entry

/**
 * Where a fragment stands in a text: from the character at [start] up to, not including, the one at [end].
 */
public class TextFragmentPosition(public val start: Int, public val end: Int) {
    init {
        require(0 <= start && start < end) { "A fragment starts inside the text and has at least one character." }
    }

    override fun equals(other: Any?): Boolean =
        other is TextFragmentPosition && other.start == start && other.end == end

    override fun hashCode(): Int = listOf(start, end).hashCode()

    override fun toString(): String = "TextFragmentPosition($start, $end)"
}
