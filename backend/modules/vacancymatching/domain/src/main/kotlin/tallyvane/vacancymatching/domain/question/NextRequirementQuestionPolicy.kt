package tallyvane.vacancymatching.domain.question

import tallyvane.vacancymatching.domain.comparison.ComparisonKey
import tallyvane.vacancymatching.domain.comparison.ComparisonStamp
import tallyvane.vacancymatching.domain.comparison.VacancyExperienceComparison
import tallyvane.vacancymatching.domain.coverage.RequirementCoverage
import tallyvane.vacancymatching.domain.coverage.RequirementCoveragePriority

/**
 * Chooses the question a person is asked next: the first required requirement, in the vacancy's order, that still owes
 * one. Its number counts the questions already answered, and its total counts every required question of the vacancy.
 */
public class NextRequirementQuestionPolicy {
    /**
     * The position of the next question of [comparison], or null when no required requirement owes one.
     */
    public fun next(comparison: VacancyExperienceComparison): RequirementQuestionPosition? {
        val collector = CoverageCollector()
        comparison.writeTo(collector)
        val required = collector.coverages.filter { it.priority == RequirementCoveragePriority.Required }
        val first = required.firstOrNull { it.needsQuestion() } ?: return null
        val answered = required.count { it.answered }
        val total = required.count { it.answered || it.needsQuestion() }
        return RequirementQuestionPosition(first.requirementId, answered + 1, total)
    }

    override fun toString(): String = "NextRequirementQuestionPolicy"

    /**
     * Keeps the coverages of a comparison in the order they are written, so the policy can scan them.
     */
    private class CoverageCollector : VacancyExperienceComparison.Record {
        public val coverages = mutableListOf<RequirementCoverage>()

        override fun comparison(key: ComparisonKey, stamp: ComparisonStamp, outdated: Boolean) = Unit

        override fun coverage(ordinal: Int, coverage: RequirementCoverage) {
            coverages += coverage
        }
    }
}
