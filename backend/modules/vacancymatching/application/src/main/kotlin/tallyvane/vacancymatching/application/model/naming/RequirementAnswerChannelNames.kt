package tallyvane.vacancymatching.application.model.naming

/**
 * The ways words can come in for an answer to a requirement question, by the names the contract uses. A request that
 * names no way uses the requirement answer.
 */
internal class RequirementAnswerChannelNames {
    private val known = setOf(
        "voice",
        "typed",
        "document_import",
        "requirement_answer",
        "fact_correction",
        "resume_line_edit",
    )

    /**
     * The name of the way [requested] stands for, or null when it is not a known way. A null [requested] means the
     * requirement answer.
     */
    fun resolve(requested: String?): String? = (requested ?: DEFAULT).takeIf { it in known }

    override fun toString(): String = "RequirementAnswerChannelNames"

    private companion object {
        private const val DEFAULT = "requirement_answer"
    }
}
