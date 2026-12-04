package tallyvane.platform.llm

import org.slf4j.Logger
import tallyvane.platform.kernel.Clock
import tallyvane.platform.kernel.TransactionRunner
import tallyvane.platform.llm.core.Model
import tallyvane.platform.llm.masking.PersonalValuesMaskingModel
import tallyvane.platform.llm.masking.PersonalValuesProvider

/**
 * The model for the composition root: the provider an administrator chose, remembered and recorded, within a
 * daily budget per person, with an account's personal values hidden from it. [bookkeeping] is a runner of its own,
 * outside any request's transaction.
 */
public class ModelFactory {
    @Suppress("LongParameterList") // What the gateway is built from.
    public fun model(
        records: ProviderRecords,
        tokensADay: Long,
        bookkeeping: TransactionRunner,
        clock: Clock,
        providers: List<PersonalValuesProvider>,
        log: Logger,
    ): Model = PersonalValuesMaskingModel(
        BudgetedModel(
            RoutedModel(
                PostgresProviders(records, bookkeeping),
                ClientSpeakers(),
                PostgresMemo(bookkeeping),
                PostgresCallLog(bookkeeping),
                clock,
            ),
            PostgresSpending(bookkeeping),
            clock,
            tokensADay,
        ),
        providers,
        log,
    )

    override fun toString(): String = "ModelFactory"
}
