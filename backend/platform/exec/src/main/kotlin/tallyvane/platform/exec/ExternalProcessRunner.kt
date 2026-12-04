package tallyvane.platform.exec

/**
 * The port through which features start an external program, such as the Typst compiler for a résumé.
 *
 * Callers depend on this interface only. The implementation is chosen in [ExternalProcessRunnerFactory],
 * so the way a program is started and limited can change without touching the code that uses it.
 */
public interface ExternalProcessRunner {
    /**
     * Starts the program in [command], waits for it within the time limit, and reports how the run ended.
     *
     * Never throws for a program that fails, hangs, or prints too much; those are outcomes.
     */
    public suspend fun run(command: ExternalProcessCommand): ExternalProcessOutcome
}
