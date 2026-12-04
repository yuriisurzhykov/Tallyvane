package tallyvane.experience.application.usecase.correct

import kotlin.uuid.Uuid

/**
 * Asks for the fact [factId] of [account] to be corrected by what the person says.
 */
public class CorrectExperienceFactRequest(public val account: Uuid, public val factId: Uuid, public val words: String) {
    override fun toString(): String = "CorrectExperienceFactRequest($account, $factId)"
}
