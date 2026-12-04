package tallyvane.vacancymatching.web.response

import kotlinx.serialization.Serializable

/**
 * The comparison screen: the count, the rows in their columns, the next question, and whether the comparison is
 * outdated. The answer to a requirement question also carries the follow-up question about a new fact, when owed.
 */
@Serializable
@Suppress("LongParameterList") // The fields of one JSON object.
internal class VacancyComparisonScreenHttpResponse(
    val company: String? = null,
    val position: String? = null,
    val closed: Int,
    val total: Int,
    val openQuestions: Int,
    val outdated: Boolean,
    val rows: List<ComparisonRowHttpResponse>,
    val nextQuestion: RequirementQuestionHttpResponse? = null,
    val question: FollowUpQuestionHttpResponse? = null,
)
