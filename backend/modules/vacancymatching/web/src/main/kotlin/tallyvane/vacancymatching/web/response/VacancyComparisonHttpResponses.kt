package tallyvane.vacancymatching.web.response

import tallyvane.vacancymatching.application.model.screen.ComparisonCountView
import tallyvane.vacancymatching.application.model.screen.ComparisonRowView
import tallyvane.vacancymatching.application.model.screen.FollowUpQuestionView
import tallyvane.vacancymatching.application.model.screen.RequirementQuestionView
import tallyvane.vacancymatching.application.model.screen.VacancyComparisonScreenView

/**
 * Turns the views of `vacancymatching` into the bodies the routes answer with.
 */
internal class VacancyComparisonHttpResponses {
    fun count(count: ComparisonCountView): VacancyComparisonCountHttpResponse = VacancyComparisonCountHttpResponse(
        company = count.company,
        position = count.position,
        closed = count.closed,
        total = count.total,
        openQuestions = count.openQuestions,
    )

    fun screen(
        screen: VacancyComparisonScreenView,
        question: FollowUpQuestionView? = null,
    ): VacancyComparisonScreenHttpResponse = VacancyComparisonScreenHttpResponse(
        company = screen.count.company,
        position = screen.count.position,
        closed = screen.count.closed,
        total = screen.count.total,
        openQuestions = screen.count.openQuestions,
        outdated = screen.outdated,
        rows = screen.rows.map(::row),
        nextQuestion = screen.nextQuestion?.let(::nextQuestion),
        question = question?.let(::followUp),
    )

    private fun row(row: ComparisonRowView): ComparisonRowHttpResponse = ComparisonRowHttpResponse(
        requirementId = row.requirementId.toString(),
        column = row.column,
        summary = row.summary,
        level = row.level,
        evidence = row.evidence,
        start = row.start,
        end = row.end,
    )

    private fun nextQuestion(question: RequirementQuestionView): RequirementQuestionHttpResponse =
        RequirementQuestionHttpResponse(
            requirementId = question.requirementId.toString(),
            phrase = question.phrase,
            number = question.number,
            total = question.total,
        )

    private fun followUp(question: FollowUpQuestionView): FollowUpQuestionHttpResponse = FollowUpQuestionHttpResponse(
        detail = question.detail,
        text = question.text,
        entryId = question.entryId.toString(),
    )

    override fun toString(): String = "VacancyComparisonHttpResponses"
}
