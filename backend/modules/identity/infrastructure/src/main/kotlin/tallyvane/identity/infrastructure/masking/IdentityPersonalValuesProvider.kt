package tallyvane.identity.infrastructure.masking

import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.jdbc.selectAll
import tallyvane.identity.infrastructure.AccountsTable
import tallyvane.platform.kernel.Secret
import tallyvane.platform.kernel.TransactionRunner
import tallyvane.platform.kernel.Verdict
import tallyvane.platform.llm.masking.PersonalValue
import tallyvane.platform.llm.masking.PersonalValueKind
import tallyvane.platform.llm.masking.PersonalValuesProvider
import kotlin.uuid.Uuid

/**
 * Hands the model layer the name and the mail address that `identity` keeps for an account.
 *
 * The name is offered whole and word by word, because people are often written as one of their words. Words of two
 * letters or fewer are left out, as they are too common in ordinary text to hide safely.
 */
internal class IdentityPersonalValuesProvider(private val bookkeeping: TransactionRunner) : PersonalValuesProvider {
    override suspend fun valuesOf(account: Uuid): List<PersonalValue> {
        val stored = bookkeeping.inTransaction {
            Verdict.Rollback(
                AccountsTable.selectAll()
                    .where { AccountsTable.id eq account }
                    .singleOrNull()
                    ?.let { it[AccountsTable.displayName] to it[AccountsTable.email] },
            )
        } ?: return emptyList()
        val (name, email) = stored
        val words = name.split(WHITESPACE).filter { it.length > MIN_WORD_LENGTH }
        val nameValues = (listOf(name) + words).map { PersonalValue(Secret(it), PersonalValueKind.Name) }
        return nameValues + PersonalValue(Secret(email), PersonalValueKind.Email)
    }

    override fun toString(): String = "IdentityPersonalValuesProvider(schema=identity)"

    private companion object {
        val WHITESPACE = Regex("""\s+""")

        /**
         * Words up to this length are not hidden: `Al` is too common to be a name.
         */
        const val MIN_WORD_LENGTH = 2
    }
}
