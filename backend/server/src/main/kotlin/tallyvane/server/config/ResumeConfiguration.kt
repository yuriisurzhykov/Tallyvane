package tallyvane.server.config

import java.nio.file.Path

/**
 * The résumé settings as the deploy wrote them, already checked by [EnvironmentConfiguration] at startup.
 *
 * @param linesPerWorkplace How many lines one workplace may hold in a résumé: a positive whole number.
 * @param typstProgram Where the Typst program that makes PDF files is, or null when the deploy names none. Without it
 *   the PDF download is not served and answers 503, rather than a file that was never made.
 */
public class ResumeConfiguration(public val linesPerWorkplace: Int, public val typstProgram: Path?) {
    public companion object {
        /**
         * What a résumé holds for each workplace when the deploy says nothing.
         */
        public const val DEFAULT_LINES_PER_WORKPLACE: Int = 8
    }

    override fun toString(): String = "ResumeConfiguration(linesPerWorkplace=$linesPerWorkplace)"
}
