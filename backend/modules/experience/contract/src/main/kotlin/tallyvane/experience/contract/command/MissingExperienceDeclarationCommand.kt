package tallyvane.experience.contract.command

import kotlin.uuid.Uuid

/**
 * How a neighbouring module notes that a person says they have no experience of something, so that it is not
 * asked about again.
 */
public interface MissingExperienceDeclarationCommand {
    /**
     * Keeps, inside the transaction of the caller, that [account] has no experience of [topic].
     */
    public fun declareMissing(account: Uuid, topic: String)
}
