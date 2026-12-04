package tallyvane.platform.llm.masking.matching

/**
 * Joins found values that overlap into one value, so that every character found is hidden and none is left behind.
 *
 * The joined value keeps the kind of the one that starts first, and of the longer one when two start together.
 */
internal class FoundValueUnion {
    /**
     * The found values of [text] with the overlapping ones joined, in the order they stand in the text.
     */
    fun unite(text: String, found: List<FoundValue>): List<FoundValue> {
        val united = mutableListOf<FoundValue>()
        for (value in found.sortedWith(compareBy<FoundValue> { it.start }.thenByDescending { it.end })) {
            val last = united.lastOrNull()
            if (last != null && value.start < last.end) {
                val end = maxOf(last.end, value.end)
                united[united.lastIndex] = FoundValue(last.start, end, text.substring(last.start, end), last.kind)
            } else {
                united.add(value)
            }
        }
        return united
    }

    override fun toString(): String = "FoundValueUnion"
}
