package tallyvane.nextstep.application.usecase.savesettings

import kotlin.uuid.Uuid

/**
 * The choice a person sends from the reminder settings screen. The three words are as they came in, and the use case
 * decides whether the platform knows them.
 */
public class SaveNextStepReminderSettingsRequest(
    public val account: Uuid,
    public val frequency: String,
    public val channel: String,
    public val zone: String,
) {
    override fun toString(): String = "SaveNextStepReminderSettingsRequest($account)"
}
