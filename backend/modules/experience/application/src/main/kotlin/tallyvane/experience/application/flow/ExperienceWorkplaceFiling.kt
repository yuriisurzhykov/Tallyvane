package tallyvane.experience.application.flow

import tallyvane.experience.application.model.ExperienceExtractionOutcome
import tallyvane.experience.application.model.ExperienceRecordingPlacement
import tallyvane.experience.application.model.HeardExperienceWorkplace
import tallyvane.experience.application.model.WorkplaceSnapshot
import tallyvane.experience.application.port.storage.WorkplaceRepository
import tallyvane.experience.domain.followup.MissingExperienceDetailKind
import tallyvane.experience.domain.workplace.MatchingWorkplacePolicy
import tallyvane.experience.domain.workplace.WorkPeriod
import tallyvane.experience.domain.workplace.Workplace
import tallyvane.platform.kernel.IdGenerator
import kotlin.uuid.Uuid

/**
 * Sorts what the model heard into the workplaces of an account, inside the caller's transaction. A place the words
 * name wins over the open one; a place nobody named is never created.
 */
internal class ExperienceWorkplaceFiling(private val workplaces: WorkplaceRepository, private val ids: IdGenerator) {
    private val matching = MatchingWorkplacePolicy()

    /**
     * The workplace of [account] that [heard] speaks of ([chosen] if given, found or created otherwise), filled with
     * what [heard] adds to it and saved.
     */
    fun filed(account: Uuid, heard: HeardExperienceWorkplace, chosen: Workplace?): Workplace {
        val known = chosen ?: matching.latestMatch(workplaces.ofAccount(account), heard.company, heard.position)
        val target = known ?: Workplace.restore(ids.next(), account, null, null, WorkPeriod(null, null))
        val said = Workplace.restore(target.id(), account, heard.company, heard.position, heard.period)
        val filled = target.filledFrom(said)
        if (filled != known) workplaces.save(filled)
        return filled
    }

    fun filedRecording(
        account: Uuid,
        extraction: ExperienceExtractionOutcome.Extracted,
        placement: ExperienceRecordingPlacement,
    ): FiledExperienceWorkplaces {
        val before = workplaces.ofAccount(account).toSet()
        val open = placement.openWorkplaceId?.let { workplaces.find(it) }?.takeIf { it.isOf(account) }
        val (named, unnamed) = extraction.workplaces.partition { it.company != null || it.position != null }
        val companyAnswered = open?.takeIf { asksCompanyOfPosition(it, placement) }
        val onlyCompany = named.singleOrNull { it.company != null }
        val placed = named.map { heard ->
            val chosen = companyAnswered?.takeIf { heard === onlyCompany }?.let { workplaces.find(it.id()) }
            filed(account, heard, chosen) to heard
        }
        val isAnswer = placement.answeringDetail != null || placement.answeringEntryId != null
        if (isAnswer && open != null) fillDates(account, open.id(), unnamed)
        val namedProposals = placed.flatMap { (workplace, heard) -> heard.facts.map { it to workplace.id() } }
        val unnamedProposals = (extraction.factsWithoutWorkplace + unnamed.flatMap { it.facts })
            .map { it to open?.id() }
        val namedIds = placed.map { (workplace, _) -> workplace.id() }.distinct()
        val mentioned = (listOfNotNull(open?.id()) + namedIds).distinct().mapNotNull { workplaces.find(it) }
        val changed = workplaces.ofAccount(account).toSet() != before
        return FiledExperienceWorkplaces(namedProposals + unnamedProposals, namedIds, mentioned, changed)
    }

    // The question about the company of a place known only by its position fills that place.
    private fun asksCompanyOfPosition(open: Workplace, placement: ExperienceRecordingPlacement): Boolean =
        placement.answeringDetail == MissingExperienceDetailKind.Company &&
            WorkplaceSnapshot.of(open).company == null

    // Dates heard with no place named answer for the workplace the question was about.
    private fun fillDates(account: Uuid, openId: Uuid, unnamed: List<HeardExperienceWorkplace>) {
        val open = checkNotNull(workplaces.find(openId)) { "The open workplace was found a moment ago." }
        val filled = unnamed.fold(open) { workplace, heard ->
            workplace.filledFrom(Workplace.restore(openId, account, null, null, heard.period))
        }
        if (filled != open) workplaces.save(filled)
    }

    override fun toString(): String = "ExperienceWorkplaceFiling"
}
