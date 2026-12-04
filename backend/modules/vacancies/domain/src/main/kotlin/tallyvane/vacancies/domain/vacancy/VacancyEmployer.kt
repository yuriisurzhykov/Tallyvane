package tallyvane.vacancies.domain.vacancy

/**
 * The company and the position a vacancy text names. The model reads them from the text; either may be unknown.
 */
public class VacancyEmployer(public val company: String?, public val position: String?) {
    override fun equals(other: Any?): Boolean =
        other is VacancyEmployer && other.company == company && other.position == position

    override fun hashCode(): Int = listOf(company, position).hashCode()

    override fun toString(): String = "VacancyEmployer"
}
