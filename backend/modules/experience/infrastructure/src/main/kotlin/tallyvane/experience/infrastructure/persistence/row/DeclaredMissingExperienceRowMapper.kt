package tallyvane.experience.infrastructure.persistence.row

import org.jetbrains.exposed.v1.core.ResultRow
import org.jetbrains.exposed.v1.jdbc.upsert
import tallyvane.experience.domain.declaration.DeclaredMissingExperience
import tallyvane.experience.infrastructure.persistence.table.DeclaredMissingExperienceTable

/**
 * Moves a statement of missing experience between the domain and a row of `experience.declared_missing`.
 */
internal class DeclaredMissingExperienceRowMapper {
    /**
     * Writes [declaration], unless its account already has a row for the topic: that row stays as it is.
     */
    fun insertUnlessDeclared(declaration: DeclaredMissingExperience) {
        // The update writes the time the row already has: a conflict changes nothing.
        DeclaredMissingExperienceTable.upsert(
            onUpdate = { it[DeclaredMissingExperienceTable.declaredAt] = DeclaredMissingExperienceTable.declaredAt },
        ) {
            it[DeclaredMissingExperienceTable.accountId] = declaration.account
            it[DeclaredMissingExperienceTable.topic] = declaration.topic
            it[DeclaredMissingExperienceTable.declaredAt] = declaration.declaredAt
        }
    }

    /**
     * The statement a row holds.
     */
    fun restore(row: ResultRow): DeclaredMissingExperience = DeclaredMissingExperience(
        row[DeclaredMissingExperienceTable.accountId],
        row[DeclaredMissingExperienceTable.topic],
        row[DeclaredMissingExperienceTable.declaredAt],
    )

    override fun toString(): String = "DeclaredMissingExperienceRowMapper"
}
