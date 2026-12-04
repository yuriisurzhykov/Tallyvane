package tallyvane.vacancymatching.web.response

import kotlinx.serialization.Serializable

/**
 * The requirement the person is asked about next, with its place among the open required ones.
 */
@Serializable
internal class RequirementQuestionHttpResponse(
    val requirementId: String,
    val phrase: String,
    val number: Int,
    val total: Int,
)
