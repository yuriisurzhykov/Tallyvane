package tallyvane.platform.exec

import java.nio.file.Path
import kotlin.time.Duration

/**
 * One program to start without a shell: the executable, its arguments, and the limits it must stay within.
 *
 * The arguments are passed to the program one by one, so a space or a semicolon inside one argument
 * never splits it or runs a second command. [toString] names the program and counts the arguments,
 * but never prints the arguments themselves.
 */
public class ExternalProcessCommand(
    public val program: Path,
    public val arguments: List<String>,
    public val workingDirectory: Path,
    public val timeout: Duration,
    public val maximumOutputBytes: Int,
) {
    override fun equals(other: Any?): Boolean = other is ExternalProcessCommand &&
        program == other.program &&
        arguments == other.arguments &&
        workingDirectory == other.workingDirectory &&
        timeout == other.timeout &&
        maximumOutputBytes == other.maximumOutputBytes

    override fun hashCode(): Int {
        var result = program.hashCode()
        result = 31 * result + arguments.hashCode()
        result = 31 * result + workingDirectory.hashCode()
        result = 31 * result + timeout.hashCode()
        return 31 * result + maximumOutputBytes
    }

    override fun toString(): String = "ExternalProcessCommand(program=$program, argumentCount=${arguments.size})"
}
