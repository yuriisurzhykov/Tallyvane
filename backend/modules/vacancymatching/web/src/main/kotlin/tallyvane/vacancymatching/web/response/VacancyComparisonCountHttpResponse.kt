package tallyvane.vacancymatching.web.response

import kotlinx.serialization.Serializable

/**
 * The count of one comparison: the employer and the position of the vacancy, the required requirements closed and in
 * all, and the questions still open. The count is the number of rows in the columns of the comparison.
 */
@Serializable
internal class VacancyComparisonCountHttpResponse(
    val company: String? = null,
    val position: String? = null,
    val closed: Int,
    val total: Int,
    val openQuestions: Int,
)
