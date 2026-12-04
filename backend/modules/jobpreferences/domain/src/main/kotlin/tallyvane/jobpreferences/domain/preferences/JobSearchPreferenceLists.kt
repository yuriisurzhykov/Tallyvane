package tallyvane.jobpreferences.domain.preferences

/**
 * The regions and the positions a person names, as they were typed. [JobSearchPreferences.of] tidies them; this
 * holder keeps nothing of its own.
 */
public class JobSearchPreferenceLists(public val regions: List<String>, public val positions: List<String>) {
    override fun equals(other: Any?): Boolean =
        other is JobSearchPreferenceLists && other.regions == regions && other.positions == positions

    override fun hashCode(): Int = listOf(regions, positions).hashCode()

    override fun toString(): String = "JobSearchPreferenceLists(${regions.size} regions, ${positions.size} positions)"
}
