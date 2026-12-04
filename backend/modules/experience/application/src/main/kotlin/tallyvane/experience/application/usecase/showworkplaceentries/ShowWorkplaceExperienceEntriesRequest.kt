package tallyvane.experience.application.usecase.showworkplaceentries

import kotlin.uuid.Uuid

/**
 * Asks for the words behind the workplace [workplaceId] of [account].
 */
public class ShowWorkplaceExperienceEntriesRequest(public val account: Uuid, public val workplaceId: Uuid) {
    override fun toString(): String = "ShowWorkplaceExperienceEntriesRequest($account, $workplaceId)"
}
