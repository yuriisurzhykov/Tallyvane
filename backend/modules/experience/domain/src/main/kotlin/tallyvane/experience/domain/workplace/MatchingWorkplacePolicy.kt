package tallyvane.experience.domain.workplace

import java.time.YearMonth
import kotlin.uuid.Uuid

/**
 * Chooses which of a person's workplaces words speak of, where more than one [Workplace.matches] them: the one that
 * started last, one with no known start after all the others.
 */
public class MatchingWorkplacePolicy {
    /**
     * The workplace among [workplaces] that words naming [company] and [position] speak of; null when none matches.
     */
    public fun latestMatch(workplaces: List<Workplace>, company: String?, position: String?): Workplace? = workplaces
        .filter { it.matches(company, position) }
        .sortedWith(
            compareByDescending<Workplace, YearMonth?>(nullsFirst()) {
                startOf(it)
            }.thenBy { it.id().toString() },
        )
        .firstOrNull()

    private fun startOf(workplace: Workplace): YearMonth? {
        val starts = mutableListOf<YearMonth>()
        workplace.writeTo { _: Uuid, _, _, _, period -> starts.addAll(listOfNotNull(period.startSortKey())) }
        return starts.firstOrNull()
    }

    override fun toString(): String = "MatchingWorkplacePolicy"
}
