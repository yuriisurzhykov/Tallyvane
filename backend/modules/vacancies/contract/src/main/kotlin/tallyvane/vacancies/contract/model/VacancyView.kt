package tallyvane.vacancies.contract.model

import kotlin.time.Instant
import kotlin.uuid.Uuid

/**
 * A vacancy a person saved, as other modules read it: its text, its link when it came from one, and its requirements.
 */
@Suppress("LongParameterList") // A vacancy is these facts, and each one is read by its own name.
public class VacancyView(
    public val id: Uuid,
    public val company: String?,
    public val position: String?,
    public val link: String?,
    public val text: String,
    public val addedAt: Instant,
    public val requirements: List<VacancyRequirementView>,
) {
    override fun equals(other: Any?): Boolean = other is VacancyView &&
        other.id == id &&
        other.company == company &&
        other.position == position &&
        other.link == link &&
        other.text == text &&
        other.addedAt == addedAt &&
        other.requirements == requirements

    override fun hashCode(): Int = listOf(id, company, position, link, text, addedAt, requirements).hashCode()

    override fun toString(): String = "VacancyView($id)"
}
