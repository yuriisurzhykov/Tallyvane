package tallyvane.experience.application.usecase.showoverview

import kotlin.uuid.Uuid

/**
 * Asks for the experience of [account].
 */
public class ShowWorkExperienceOverviewRequest(public val account: Uuid) {
    override fun toString(): String = "ShowWorkExperienceOverviewRequest($account)"
}
