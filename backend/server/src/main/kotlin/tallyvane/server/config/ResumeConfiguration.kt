package tallyvane.server.config

/**
 * The résumé settings as the deploy wrote them, already checked by [EnvironmentConfiguration] at startup.
 *
 * @param linesPerWorkplace How many lines one workplace may hold in a résumé: a positive whole number.
 */
public class ResumeConfiguration(public val linesPerWorkplace: Int) {
    public companion object {
        /**
         * What a résumé holds for each workplace when the deploy says nothing.
         */
        public const val DEFAULT_LINES_PER_WORKPLACE: Int = 8
    }

    override fun toString(): String = "ResumeConfiguration(linesPerWorkplace=$linesPerWorkplace)"
}
