package tallyvane.experience.application.flow

import tallyvane.experience.application.port.storage.ExperienceEntryRepository
import tallyvane.experience.application.port.storage.ExperienceFactRepository
import tallyvane.experience.application.port.storage.WorkplaceRepository

/**
 * Where a person's work experience is kept, handed around as one collaborator.
 */
public class ExperienceRepositories(
    public val entries: ExperienceEntryRepository,
    public val workplaces: WorkplaceRepository,
    public val facts: ExperienceFactRepository,
) {
    override fun toString(): String = "ExperienceRepositories"
}
