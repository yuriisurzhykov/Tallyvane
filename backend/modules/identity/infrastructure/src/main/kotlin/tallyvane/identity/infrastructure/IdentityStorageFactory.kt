package tallyvane.identity.infrastructure

import tallyvane.identity.application.port.KeptAccounts
import tallyvane.identity.infrastructure.masking.IdentityPersonalValuesProvider
import tallyvane.platform.kernel.TransactionRunner
import tallyvane.platform.llm.masking.PersonalValuesProvider

/**
 * Hands out what `identity` keeps accounts in, as the port its application layer speaks to (§4.3).
 *
 * The adapter runs inside a transaction the caller opened, so it holds no connection and building it
 * needs no database.
 */
public class IdentityStorageFactory {
    /**
     * Where accounts are kept.
     */
    public fun accounts(): KeptAccounts = PostgresKeptAccounts()

    /**
     * The personal values of an account, which the model layer hides from the model. Read in [bookkeeping], a
     * transaction of its own.
     */
    public fun personalValues(bookkeeping: TransactionRunner): PersonalValuesProvider =
        IdentityPersonalValuesProvider(bookkeeping)

    override fun toString(): String = "IdentityStorageFactory(schema=identity)"
}
