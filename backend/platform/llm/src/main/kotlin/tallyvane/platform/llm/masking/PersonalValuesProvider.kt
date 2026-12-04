package tallyvane.platform.llm.masking

import kotlin.uuid.Uuid

/**
 * Where a module tells the model layer which personal values an account has.
 *
 * A module that keeps personal data implements this in its `infrastructure` and hands it to the composition root,
 * so `platform:llm` never reads another module's tables.
 */
public fun interface PersonalValuesProvider {
    /**
     * The values of [account], or an empty list when there is no such account.
     */
    public suspend fun valuesOf(account: Uuid): List<PersonalValue>
}
