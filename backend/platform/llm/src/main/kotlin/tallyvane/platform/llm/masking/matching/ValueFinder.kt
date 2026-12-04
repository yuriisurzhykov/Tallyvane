package tallyvane.platform.llm.masking.matching

/**
 * Something that finds personal values in a text by one set of matching rules.
 *
 * Masking and the leak check both ask the same finders, so that they agree on what counts as a value.
 */
internal interface ValueFinder {
    /**
     * Every personal value found in [text], in the order they stand in it.
     */
    fun findIn(text: String): List<FoundValue>
}
