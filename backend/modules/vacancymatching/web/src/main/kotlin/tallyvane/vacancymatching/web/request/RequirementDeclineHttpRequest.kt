package tallyvane.vacancymatching.web.request

import kotlinx.serialization.Serializable

/**
 * The body of `POST /requirement-declines/{requirement}`: the vacancy the requirement belongs to.
 */
@Serializable
internal class RequirementDeclineHttpRequest(val vacancyId: String) {
    override fun toString(): String = "RequirementDeclineHttpRequest"
}
