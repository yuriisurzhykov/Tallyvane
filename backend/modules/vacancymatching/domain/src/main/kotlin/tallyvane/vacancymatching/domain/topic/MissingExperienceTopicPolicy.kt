package tallyvane.vacancymatching.domain.topic

import tallyvane.vacancymatching.domain.coverage.RequirementToCover

/**
 * Decides the topic a person's "never had" is remembered under, and whether a remembered topic already covers a
 * requirement. The topic is the single skill a requirement names, or else its phrase. Names match ignoring case and
 * extra spaces.
 */
public class MissingExperienceTopicPolicy {
    /**
     * The topic remembered for [requirement]: its single skill when it has exactly one, otherwise its phrase.
     */
    public fun topicOf(requirement: RequirementToCover): String =
        requirement.skills.singleOrNull() ?: requirement.phrase

    /**
     * Whether one of [topics] names [requirement]: it equals the single skill, the phrase or the summary.
     */
    public fun covers(requirement: RequirementToCover, topics: Collection<String>): Boolean {
        val names = listOfNotNull(requirement.skills.singleOrNull(), requirement.phrase, requirement.summary)
            .map { normalized(it) }
            .toSet()
        return topics.any { normalized(it) in names }
    }

    private fun normalized(text: String): String = text.trim().replace(SPACES, " ").lowercase()

    override fun toString(): String = "MissingExperienceTopicPolicy"

    private companion object {
        private val SPACES = Regex("\\s+")
    }
}
