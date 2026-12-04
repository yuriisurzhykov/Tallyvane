package tallyvane.platform.exec

/**
 * An [ExternalProcessRunner] that records every command it is handed and answers with a fixed [outcome].
 *
 * Lives in `src/testFixtures` so features' tests can check what they asked to run without starting a
 * real program. It records commands even when it answers with a failure, because a test often needs
 * to see what was attempted as well as what came back.
 */
public class ExternalProcessRunnerFake(
    private val outcome: ExternalProcessOutcome = ExternalProcessOutcome.Completed(0, ""),
) : ExternalProcessRunner {
    private val recorded = mutableListOf<ExternalProcessCommand>()

    /**
     * The commands handed to [run], in the order they arrived.
     */
    public val ran: List<ExternalProcessCommand>
        get() = recorded.toList()

    override suspend fun run(command: ExternalProcessCommand): ExternalProcessOutcome {
        recorded += command
        return outcome
    }
}
