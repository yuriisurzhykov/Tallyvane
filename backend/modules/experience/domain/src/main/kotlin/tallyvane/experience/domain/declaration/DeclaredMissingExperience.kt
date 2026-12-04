package tallyvane.experience.domain.declaration

import kotlin.time.Instant
import kotlin.uuid.Uuid

/**
 * A person's own statement that they have no experience of [topic], and when they made it.
 */
public class DeclaredMissingExperience(
    public val account: Uuid,
    public val topic: String,
    public val declaredAt: Instant,
) {
    /**
     * Whether this statement is about [topic]: the same words, case and extra spaces aside. Another name for the
     * same thing is not recognised.
     */
    public fun covers(topic: String): Boolean = comparable(topic) == comparable(this.topic)

    private fun comparable(words: String): String = words.replace(BLANKS, " ").trim().lowercase()

    override fun equals(other: Any?): Boolean = other is DeclaredMissingExperience &&
        other.account == account &&
        other.topic == topic &&
        other.declaredAt == declaredAt

    override fun hashCode(): Int = listOf(account, topic, declaredAt).hashCode()

    override fun toString(): String = "DeclaredMissingExperience($account, ${topic.length} characters)"

    private companion object {
        // `(?U)` so that a non-breaking space typed between two words is a blank like any other.
        val BLANKS = Regex("""(?U)\s+""")
    }
}
