package tallyvane.experience.application.model

import tallyvane.experience.domain.entry.ExperienceEntry
import tallyvane.experience.domain.fact.ExperienceFact
import tallyvane.experience.domain.workplace.Workplace

/**
 * What keeping a recording changed: the entry, the new facts, the earlier facts that found their workplace, and the
 * workplaces the words spoke of, the open one first and the others in the order they were mentioned.
 */
public class KeptExperienceRecording(
    public val entry: ExperienceEntry,
    public val addedFacts: List<ExperienceFact>,
    public val movedFacts: List<ExperienceFact>,
    public val workplaces: List<Workplace>,
) {
    override fun equals(other: Any?): Boolean = other is KeptExperienceRecording &&
        other.entry == entry &&
        other.addedFacts == addedFacts &&
        other.movedFacts == movedFacts &&
        other.workplaces == workplaces

    override fun hashCode(): Int = listOf(entry, addedFacts, movedFacts, workplaces).hashCode()

    override fun toString(): String =
        "KeptExperienceRecording($entry, added=${addedFacts.size}, moved=${movedFacts.size})"
}
