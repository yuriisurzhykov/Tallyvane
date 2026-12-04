package tallyvane.platform.llm.masking

import tallyvane.platform.llm.masking.matching.FoundValue
import tallyvane.platform.llm.masking.matching.FoundValueUnion
import tallyvane.platform.llm.masking.matching.KnownTextMatcher
import tallyvane.platform.llm.masking.matching.PhoneNumberShape
import tallyvane.platform.llm.masking.matching.SavedPhoneMatcher
import tallyvane.platform.llm.masking.matching.ShapeMatcher
import tallyvane.platform.llm.masking.matching.ValueFinder

/**
 * Replaces an account's personal values in the model's input with labels such as `[[email:1]]`, and puts them back
 * into the answer.
 *
 * One object serves one call, because it remembers which label stands for which writing. The account's own values
 * are found first; mail addresses, links and phone numbers nobody listed are then found by their shape. Overlapping
 * finds are joined, and labels are numbered in the order the values stand in the text.
 */
public class PersonalValueMasking(values: List<PersonalValue>) {
    private val listedFinders: List<ValueFinder> = values.map { finderFor(it) }
    private val shapeFinders: List<ValueFinder> = listOf(ShapeMatcher(), PhoneNumberShape())
    private val union = FoundValueUnion()
    private val labelOfWriting = mutableMapOf<Pair<PersonalValueKind, String>, String>()
    private val valueOfLabel = mutableMapOf<String, String>()
    private val countOfKind = mutableMapOf<PersonalValueKind, Int>()

    /**
     * [text] with every personal value replaced by its label. The same writing always gets the same label.
     */
    public fun mask(text: String): String {
        val found = union.unite(text, (listedFinders + shapeFinders).flatMap { it.findIn(text) })
        val masked = StringBuilder()
        var copiedUpTo = 0
        for (value in found) {
            masked.append(text, copiedUpTo, value.start).append(labelFor(value))
            copiedUpTo = value.end
        }
        return masked.append(text, copiedUpTo, text.length).toString()
    }

    /**
     * [text] with each label put back as the exact writing it replaced. A label this object did not make stays as
     * it is.
     */
    public fun unmask(text: String): String = LABEL.replace(text) { match -> valueOfLabel[match.value] ?: match.value }

    /**
     * Whether [text] still holds one of the account's values by the same rules [mask] uses, ignoring case. Labels are
     * not counted, as a label can contain a word that is also a name.
     */
    public fun leaksIn(text: String): Boolean {
        val visible = LABEL.replace(text, " ")
        return listedFinders.any { it.findIn(visible).isNotEmpty() }
    }

    private fun finderFor(value: PersonalValue): ValueFinder =
        if (value.kind == PersonalValueKind.Phone) SavedPhoneMatcher(value) else KnownTextMatcher(value)

    private fun labelFor(value: FoundValue): String = labelOfWriting.getOrPut(value.kind to value.text) {
        val number = (countOfKind[value.kind] ?: 0) + 1
        countOfKind[value.kind] = number
        "[[${value.kind.name.lowercase()}:$number]]".also { valueOfLabel[it] = value.text }
    }

    override fun toString(): String = "PersonalValueMasking(labels=${valueOfLabel.size})"

    private companion object {
        val LABEL = Regex("""\[\[[a-z]+:\d+]]""")
    }
}
