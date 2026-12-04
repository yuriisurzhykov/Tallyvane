package tallyvane.vacancies.contract.model

/**
 * The company and the position a vacancy names, as other modules read them. Either may be unknown.
 */
public class VacancyEmployerView(public val company: String?, public val position: String?) {
    override fun equals(other: Any?): Boolean =
        other is VacancyEmployerView && other.company == company && other.position == position

    override fun hashCode(): Int = listOf(company, position).hashCode()

    override fun toString(): String = "VacancyEmployerView"
}
