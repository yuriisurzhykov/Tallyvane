package tallyvane.vacancymatching.application.query

import tallyvane.experience.contract.model.WorkExperienceView
import tallyvane.experience.contract.query.WorkExperienceQuery
import kotlin.uuid.Uuid

/**
 * An in-memory [WorkExperienceQuery] that answers with the experience it was given for each account. An account given
 * nothing has no experience and revision zero.
 */
class WorkExperienceQueryFake : WorkExperienceQuery {
    private val kept = mutableMapOf<Uuid, WorkExperienceView>()

    /**
     * Keeps [experience] as the experience of [account], replacing what was kept before.
     */
    fun keep(account: Uuid, experience: WorkExperienceView) {
        kept[account] = experience
    }

    override fun experienceOf(account: Uuid): WorkExperienceView =
        kept[account] ?: WorkExperienceView(emptyList(), emptyList(), emptyList(), 0L)

    override fun revisionOf(account: Uuid): Long = experienceOf(account).revision

    override fun toString(): String = "WorkExperienceQueryFake(${kept.size})"
}
