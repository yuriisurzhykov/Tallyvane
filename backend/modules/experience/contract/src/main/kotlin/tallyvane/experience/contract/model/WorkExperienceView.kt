package tallyvane.experience.contract.model

/**
 * The experience of an account as a neighbouring module reads it: the workplaces, the facts, the topics the
 * person said they have no experience of, and the revision this was read at.
 */
public class WorkExperienceView(
    public val workplaces: List<WorkplaceView>,
    public val facts: List<ExperienceFactView>,
    public val missingTopics: List<String>,
    public val revision: Long,
) {
    override fun equals(other: Any?): Boolean = other is WorkExperienceView &&
        other.workplaces == workplaces &&
        other.facts == facts &&
        other.missingTopics == missingTopics &&
        other.revision == revision

    override fun hashCode(): Int = listOf(workplaces, facts, missingTopics, revision).hashCode()

    override fun toString(): String =
        "WorkExperienceView(workplaces=${workplaces.size}, facts=${facts.size}, revision=$revision)"
}
