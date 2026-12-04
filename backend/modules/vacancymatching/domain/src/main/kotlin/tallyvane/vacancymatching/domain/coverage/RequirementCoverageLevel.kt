package tallyvane.vacancymatching.domain.coverage

/**
 * How well a requirement is covered by a person's experience: proven by facts, partly proven, not shown, or declared
 * by the person to have never been had.
 */
public enum class RequirementCoverageLevel {
    Present,
    Partial,
    Missing,
    NeverHad,
}
