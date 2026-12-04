package tallyvane.vacancies.domain.vacancy

import tallyvane.vacancies.domain.requirement.VacancyRequirement
import kotlin.time.Instant
import kotlin.uuid.Uuid

/**
 * A vacancy a person saved: the text as they gave it, the link it came from when it came from one, and the
 * requirements read from the text. The text never changes after it is saved, and requirements are added once.
 *
 * [saved] makes a vacancy from a new text, and [restore] trusts what storage gives back. State leaves only through
 * [writeTo], so nothing outside this class reads its fields directly.
 */
public class Vacancy private constructor(
    private val id: Uuid,
    private val account: Uuid,
    private val text: String,
    private val link: String?,
    private val employer: VacancyEmployer,
    private val addedAt: Instant,
    private val requirements: List<VacancyRequirement>,
) {
    /**
     * The identifier of this vacancy.
     */
    public fun id(): Uuid = id

    /**
     * Whether this vacancy belongs to [account].
     */
    public fun isOf(account: Uuid): Boolean = this.account == account

    /**
     * The fingerprint of the text, which tells a repeat of the same vacancy apart from a new one.
     */
    public fun textFingerprint(): VacancyTextFingerprint = VacancyTextFingerprint.of(text)

    /**
     * Whether requirements were already read from this vacancy.
     */
    public fun hasRequirements(): Boolean = requirements.isNotEmpty()

    /**
     * This vacancy with [employer] and [requirements] added. A vacancy that already has requirements is returned as it
     * is, so requirements are never read twice.
     */
    public fun withRequirements(employer: VacancyEmployer, requirements: List<VacancyRequirement>): Vacancy =
        if (hasRequirements()) this else Vacancy(id, account, text, link, employer, addedAt, requirements)

    /**
     * Tells [record] everything this vacancy holds, the requirements in the order they were kept.
     */
    public fun writeTo(record: Record) {
        record.vacancy(id, account, text, link, employer, addedAt)
        requirements.forEach { record.requirement(id, it) }
    }

    override fun equals(other: Any?): Boolean = other is Vacancy &&
        other.id == id &&
        other.account == account &&
        other.text == text &&
        other.link == link &&
        other.employer == employer &&
        other.addedAt == addedAt &&
        other.requirements == requirements

    override fun hashCode(): Int = listOf(id, account, text, link, employer, addedAt, requirements).hashCode()

    override fun toString(): String = "Vacancy($id)"

    /**
     * Receives what [Vacancy.writeTo] tells, one call for the vacancy and one for each of its requirements.
     */
    public interface Record {
        @Suppress("LongParameterList") // A vacancy is these facts, and storage keeps each of them.
        public fun vacancy(
            id: Uuid,
            account: Uuid,
            text: String,
            link: String?,
            employer: VacancyEmployer,
            addedAt: Instant,
        )

        public fun requirement(vacancy: Uuid, requirement: VacancyRequirement)
    }

    public companion object {
        /**
         * A vacancy a person just saved, with no employer and no requirements yet.
         */
        @Suppress("LongParameterList") // A vacancy is these facts, and each one is named where it is given.
        public fun saved(id: Uuid, account: Uuid, text: String, link: String?, addedAt: Instant): Vacancy =
            Vacancy(id, account, text, link, VacancyEmployer(null, null), addedAt, emptyList())

        /**
         * A vacancy as storage holds it, with no change to any of its facts.
         */
        @Suppress("LongParameterList") // The stored facts of a vacancy, handed back as they were written.
        public fun restore(
            id: Uuid,
            account: Uuid,
            text: String,
            link: String?,
            employer: VacancyEmployer,
            addedAt: Instant,
            requirements: List<VacancyRequirement>,
        ): Vacancy = Vacancy(id, account, text, link, employer, addedAt, requirements)
    }
}
