package tallyvane.vacancymatching.infrastructure.model

import kotlinx.serialization.Serializable

/**
 * The coverage of one requirement as the spec answers it: the short id of the requirement, the level name, the
 * short ids of the facts that prove it and the note. The note is model text, so it never appears in [toString].
 */
@Serializable
internal data class RequirementCoverageModelAnswer(
    val requirement: String,
    val level: String,
    val facts: List<String>,
    val note: String? = null,
) {
    override fun toString(): String = "RequirementCoverageModelAnswer($requirement, $level, ${facts.size})"
}
