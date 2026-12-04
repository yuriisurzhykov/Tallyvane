package tallyvane.experience.infrastructure.persistence.table

import org.jetbrains.exposed.v1.core.Table
import org.jetbrains.exposed.v1.datetime.timestamp

/**
 * `experience.declared_missing`: what a person said they have no experience of, one row a topic.
 */
internal object DeclaredMissingExperienceTable : Table("experience.declared_missing") {
    val accountId = uuid("account_id")
    val topic = text("topic")
    val declaredAt = timestamp("declared_at")

    override val primaryKey = PrimaryKey(accountId, topic)
}
