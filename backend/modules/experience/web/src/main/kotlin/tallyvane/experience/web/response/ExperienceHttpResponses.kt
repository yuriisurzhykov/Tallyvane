package tallyvane.experience.web.response

import tallyvane.experience.application.model.ExperienceEntryTextView
import tallyvane.experience.application.model.FactOverviewView
import tallyvane.experience.application.model.FollowUpQuestionView
import tallyvane.experience.application.model.WorkExperienceOverviewView
import tallyvane.experience.application.model.WorkplaceOverviewView

/**
 * Turns the views of experience into the bodies the routes answer with.
 */
internal class ExperienceHttpResponses {
    fun fact(fact: FactOverviewView): ExperienceFactHttpResponse = ExperienceFactHttpResponse(
        fact.id.toString(),
        fact.category,
        fact.quote,
        fact.saidAt.toString(),
        fact.channel,
    )

    fun recorded(
        addedFacts: List<FactOverviewView>,
        question: FollowUpQuestionView?,
    ): RecordedWorkExperienceHttpResponse = RecordedWorkExperienceHttpResponse(
        addedFacts.map(::fact),
        question?.let {
            FollowUpQuestionHttpResponse(it.detail, it.text, it.entryId.toString(), it.workplaceId?.toString())
        },
    )

    fun overview(overview: WorkExperienceOverviewView): WorkExperienceHttpResponse = WorkExperienceHttpResponse(
        overview.workplaces.map(::workplace),
        overview.withoutWorkplace.map(::fact),
    )

    fun entries(entries: List<ExperienceEntryTextView>): WorkplaceExperienceHttpResponse =
        WorkplaceExperienceHttpResponse(
            entries.map { entry ->
                ExperienceEntryHttpResponse(
                    entry.id.toString(),
                    entry.saidAt.toString(),
                    entry.channel,
                    entry.words,
                    entry.highlights.map { TextHighlightHttpResponse(it.start, it.end) },
                )
            },
        )

    private fun workplace(workplace: WorkplaceOverviewView): WorkplaceHttpResponse = WorkplaceHttpResponse(
        workplace.id.toString(),
        workplace.company,
        workplace.position,
        workplace.startedMonth,
        workplace.endedMonth,
        workplace.facts.map(::fact),
    )

    override fun toString(): String = "ExperienceHttpResponses"
}
