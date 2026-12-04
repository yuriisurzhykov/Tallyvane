package tallyvane.experience.application.model

import tallyvane.experience.domain.entry.ExperienceEntry

/**
 * Words the model has been asked about and nothing has kept yet: the entry they will be, and what the model answered.
 */
public class PreparedExperienceRecording(
    public val entry: ExperienceEntry,
    public val extraction: ExperienceExtractionOutcome,
) {
    override fun equals(other: Any?): Boolean =
        other is PreparedExperienceRecording && other.entry == entry && other.extraction == extraction

    override fun hashCode(): Int = listOf(entry, extraction).hashCode()

    override fun toString(): String = "PreparedExperienceRecording($entry, $extraction)"
}
