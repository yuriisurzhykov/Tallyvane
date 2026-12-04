package tallyvane.authentication.web

import kotlinx.serialization.Serializable

/**
 * What the signed-in person has set up as a second factor: [standing] is `off`, `active` or `retired`,
 * and [recoveryCodesRemaining] counts the recovery codes still unspent. Only an active one also says
 * [turnedOnAt], an ISO-8601 moment that is absent when it was not kept, and [recoveryCodesTotal].
 */
@Serializable
internal class SecondFactorState(
    val standing: String,
    val recoveryCodesRemaining: Int,
    val turnedOnAt: String? = null,
    val recoveryCodesTotal: Int? = null,
)
