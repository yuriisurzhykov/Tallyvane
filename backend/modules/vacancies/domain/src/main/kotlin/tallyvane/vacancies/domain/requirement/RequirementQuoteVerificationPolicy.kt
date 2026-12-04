package tallyvane.vacancies.domain.requirement

/**
 * Decides which proposed requirements the backend keeps. The model translates; this policy decides what holds.
 *
 * A phrase is kept only when it is found word for word in the text, at the first place it appears. A phrase that
 * overlaps an earlier kept one is dropped, so the first one stays. The kept list is in text order and holds at most
 * [MAXIMUM] requirements. A summary longer than [SUMMARY_LENGTH] is cut, and a skill the catalog does not list is
 * removed.
 */
public class RequirementQuoteVerificationPolicy {
    /**
     * The requirements of [proposed] that hold in [text], with their positions and ids taken from [context].
     */
    public fun accept(
        text: String,
        proposed: List<ProposedVacancyRequirement>,
        context: RequirementContext,
    ): List<VacancyRequirement> {
        val located = proposed
            .filter { it.phrase.isNotBlank() }
            .mapNotNull { candidate ->
                text.indexOf(candidate.phrase).takeIf { it >= 0 }?.let { Located(candidate, it) }
            }
            .sortedBy { it.start }
        return withoutOverlaps(located).take(MAXIMUM).map { found ->
            VacancyRequirement(
                id = context.ids.next(),
                phrase = found.candidate.phrase,
                start = found.start,
                end = found.end,
                summary = found.candidate.summary.take(SUMMARY_LENGTH),
                priority = found.candidate.priority,
                skills = found.candidate.skills.filter { it in context.knownSkills },
            )
        }
    }

    override fun toString(): String = "RequirementQuoteVerificationPolicy"

    /**
     * Keeps each phrase that does not start before the end of the one kept just before it, so a repeat is dropped.
     */
    private fun withoutOverlaps(sorted: List<Located>): List<Located> {
        val kept = mutableListOf<Located>()
        for (next in sorted) {
            val overlaps = kept.lastOrNull()?.let { next.start < it.end } ?: false
            if (!overlaps) kept += next
        }
        return kept
    }

    /**
     * A proposed requirement together with where its phrase starts and ends in the text.
     */
    private class Located(val candidate: ProposedVacancyRequirement, val start: Int) {
        val end: Int = start + candidate.phrase.length
    }

    private companion object {
        const val MAXIMUM = 40
        const val SUMMARY_LENGTH = 200
    }
}
