package tallyvane.experience.domain.entry

/**
 * Whether the model has read the words of an entry. An entry is kept either way.
 */
public enum class ExperienceEntryProcessingState {
    Processed,

    /**
     * The model could not be asked or gave no answer that can be read.
     */
    NotProcessed,
}
