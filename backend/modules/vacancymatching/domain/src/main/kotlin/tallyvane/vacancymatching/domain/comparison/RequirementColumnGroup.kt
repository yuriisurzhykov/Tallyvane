package tallyvane.vacancymatching.domain.comparison

/**
 * The column of the comparison screen a requirement is shown in: a required one is covered or missing, and a
 * nice-to-have one is listed apart.
 */
public enum class RequirementColumnGroup {
    RequiredCovered,
    RequiredMissing,
    NiceToHave,
}
