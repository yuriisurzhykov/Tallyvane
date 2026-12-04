package tallyvane.vacancies.application.model

import tallyvane.vacancies.domain.requirement.VacancyRequirement
import tallyvane.vacancies.domain.vacancy.Vacancy
import tallyvane.vacancies.domain.vacancy.VacancyEmployer
import kotlin.time.Instant
import kotlin.uuid.Uuid

/**
 * A saved vacancy with its requirements, as the use cases hand it to the routes. Built by reading the [Vacancy], so the
 * entity's state never leaves it directly.
 */
@Suppress("LongParameterList") // A vacancy as a person sees it: each of these facts has its own place in the answer.
public class VacancyWithRequirementsView(
    public val id: Uuid,
    public val employer: VacancyEmployer,
    public val link: String?,
    public val text: String,
    public val addedAt: Instant,
    public val requirements: List<VacancyRequirement>,
) {
    override fun equals(other: Any?): Boolean = other is VacancyWithRequirementsView &&
        other.id == id &&
        other.employer == employer &&
        other.link == link &&
        other.text == text &&
        other.addedAt == addedAt &&
        other.requirements == requirements

    override fun hashCode(): Int = listOf(id, employer, link, text, addedAt, requirements).hashCode()

    override fun toString(): String = "VacancyWithRequirementsView($id)"

    public companion object {
        /**
         * The view of [vacancy], built by reading what the vacancy tells.
         */
        public fun of(vacancy: Vacancy): VacancyWithRequirementsView {
            val telling = Telling()
            vacancy.writeTo(telling)
            return telling.view()
        }
    }

    /**
     * Gathers what [Vacancy.writeTo] tells, for one view.
     */
    private class Telling : Vacancy.Record {
        private var id: Uuid? = null
        private var employer: VacancyEmployer = VacancyEmployer(null, null)
        private var link: String? = null
        private var text: String = ""
        private var addedAt: Instant? = null
        private val requirements = mutableListOf<VacancyRequirement>()

        override fun vacancy(
            id: Uuid,
            account: Uuid,
            text: String,
            link: String?,
            employer: VacancyEmployer,
            addedAt: Instant,
        ) {
            this.id = id
            this.text = text
            this.link = link
            this.employer = employer
            this.addedAt = addedAt
        }

        override fun requirement(vacancy: Uuid, requirement: VacancyRequirement) {
            requirements += requirement
        }

        fun view(): VacancyWithRequirementsView = VacancyWithRequirementsView(
            id = checkNotNull(id),
            employer = employer,
            link = link,
            text = text,
            addedAt = checkNotNull(addedAt),
            requirements = requirements.toList(),
        )

        override fun toString(): String = "VacancyWithRequirementsView.Telling"
    }
}
