package tallyvane.nextstep.domain.step

import kotlin.time.Instant
import kotlin.uuid.Uuid

/**
 * A vacancy whose latest comparison with the experience still has open questions, and the moment that comparison was
 * made. The moment lets the policy pick the freshest one.
 */
public class VacancyWithOpenQuestions(
    public val vacancyId: Uuid,
    public val company: String?,
    public val questionCount: Int,
    public val comparedAt: Instant,
) {
    override fun equals(other: Any?): Boolean = other is VacancyWithOpenQuestions &&
        other.vacancyId == vacancyId &&
        other.company == company &&
        other.questionCount == questionCount &&
        other.comparedAt == comparedAt

    override fun hashCode(): Int = listOf(vacancyId, company, questionCount, comparedAt).hashCode()

    override fun toString(): String = "VacancyWithOpenQuestions($vacancyId, $questionCount)"
}
