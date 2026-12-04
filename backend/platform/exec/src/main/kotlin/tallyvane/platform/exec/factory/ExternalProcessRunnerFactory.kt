package tallyvane.platform.exec.factory

import tallyvane.platform.exec.ExternalProcessRunner
import tallyvane.platform.exec.jvm.JvmExternalProcessRunner

/**
 * The composition point for the external-process port: the one place that decides which [ExternalProcessRunner] runs.
 *
 * Features ask this factory for a runner and never name the implementation, so a change of how programs
 * are started is made here alone.
 */
public class ExternalProcessRunnerFactory {
    /**
     * A runner that starts programs on the JVM with [ProcessBuilder], without a shell.
     */
    public fun jvm(): ExternalProcessRunner = JvmExternalProcessRunner()
}
