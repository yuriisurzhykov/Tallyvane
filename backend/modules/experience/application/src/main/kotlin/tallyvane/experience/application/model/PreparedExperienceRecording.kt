package tallyvane.experience.application.model

import tallyvane.experience.domain.entry.ExperienceEntry

/**
 * Words the model has been asked about and nothing has kept yet: the entry they will be, what the model answered
 * and the ids already promised for facts of that answer.
 */
public class PreparedExperienceRecording(
    public val entry: ExperienceEntry,
    public val extraction: ExperienceExtractionOutcome,
    public val issuedFactIds: IssuedExperienceFactIds = IssuedExperienceFactIds(emptyList()),
) {
    override fun equals(other: Any?): Boolean = other is PreparedExperienceRecording &&
        other.entry == entry &&
        other.extraction == extraction &&
        other.issuedFactIds == issuedFactIds

    override fun hashCode(): Int = listOf(entry, extraction, issuedFactIds).hashCode()

    override fun toString(): String = "PreparedExperienceRecording($entry, $extraction)"
}
