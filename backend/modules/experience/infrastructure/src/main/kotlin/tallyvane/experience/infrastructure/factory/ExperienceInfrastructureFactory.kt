package tallyvane.experience.infrastructure.factory

import tallyvane.experience.application.port.storage.DeclaredMissingExperienceRepository
import tallyvane.experience.application.port.storage.ExperienceEntryRepository
import tallyvane.experience.application.port.storage.ExperienceFactRepository
import tallyvane.experience.application.port.storage.WorkplaceRepository
import tallyvane.experience.infrastructure.persistence.PostgresDeclaredMissingExperienceRepository
import tallyvane.experience.infrastructure.persistence.PostgresExperienceEntryRepository
import tallyvane.experience.infrastructure.persistence.PostgresExperienceFactRepository
import tallyvane.experience.infrastructure.persistence.PostgresWorkplaceRepository

/**
 * Hands out what `experience` keeps its things in, as the ports its application layer speaks to (§4.3).
 *
 * The adapters run inside a transaction the caller opened, so they hold no connection and building them needs no
 * database.
 */
public class ExperienceInfrastructureFactory {
    /**
     * Where what people said is kept.
     */
    public fun entries(): ExperienceEntryRepository = PostgresExperienceEntryRepository()

    /**
     * Where the places people worked at are kept.
     */
    public fun workplaces(): WorkplaceRepository = PostgresWorkplaceRepository()

    /**
     * Where the facts, their quotes and the revisions are kept.
     */
    public fun facts(): ExperienceFactRepository = PostgresExperienceFactRepository()

    /**
     * Where people's statements of missing experience are kept.
     */
    public fun declaredMissing(): DeclaredMissingExperienceRepository = PostgresDeclaredMissingExperienceRepository()

    override fun toString(): String = "ExperienceInfrastructureFactory(schema=experience)"
}
