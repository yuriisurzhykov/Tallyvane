package tallyvane.vacancymatching.web.request

import kotlinx.serialization.Serializable

/**
 * The body of `POST /requirement-answers/{requirement}`: the vacancy the requirement belongs to, the words, and how
 * they came in. Without a channel the words count as a requirement answer.
 */
@Serializable
internal class RequirementAnswerHttpRequest(val vacancyId: String, val words: String, val channel: String? = null) {
    override fun toString(): String = "RequirementAnswerHttpRequest"
}
