package tallyvane.vacancymatching.web.response

import kotlinx.serialization.Serializable

/**
 * One requirement of the comparison: its column, its level, and the quote that proves it when there is one.
 */
@Serializable
@Suppress("LongParameterList") // The fields of one JSON object.
internal class ComparisonRowHttpResponse(
    val requirementId: String,
    val column: String,
    val summary: String,
    val level: String,
    val evidence: String? = null,
    val start: Int,
    val end: Int,
)
