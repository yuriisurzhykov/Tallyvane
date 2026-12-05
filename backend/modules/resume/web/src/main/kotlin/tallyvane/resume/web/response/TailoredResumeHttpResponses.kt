package tallyvane.resume.web.response

import tallyvane.resume.application.model.screen.ResumeLineSourceView
import tallyvane.resume.application.model.screen.ResumeLineView
import tallyvane.resume.application.model.screen.ResumeScreenView
import tallyvane.resume.application.model.screen.ResumeSectionView
import tallyvane.resume.application.model.screen.ResumeTemplateChoiceView

/**
 * Turns what the resume use cases answer into the bodies of the routes. Every body is built here and nowhere else, so a
 * field is named once.
 */
internal class TailoredResumeHttpResponses {
    /**
     * The resume screen, as `GET /tailored-resume/{vacancy}` and the build of a resume answer it.
     */
    fun of(screen: ResumeScreenView): TailoredResumeHttpResponse = TailoredResumeHttpResponse(
        headline = screen.headline,
        skills = screen.skills,
        sections = screen.sections.map(::sectionOf),
        templates = screen.templates.map(::templateOf),
        frozen = screen.frozen,
    )

    /**
     * The answer to a line that was kept, with the line as it is now.
     */
    fun saved(line: ResumeLineView): TailoredResumeLineChangeHttpResponse =
        TailoredResumeLineChangeHttpResponse(saved = true, line = lineOf(line), unconfirmed = emptyList())

    /**
     * The answer to a line whose text was not kept, because the numbers and names in [unconfirmed] must be confirmed.
     */
    fun needsConfirmation(unconfirmed: List<String>): TailoredResumeLineChangeHttpResponse =
        TailoredResumeLineChangeHttpResponse(saved = false, unconfirmed = unconfirmed)

    /**
     * The answer to a template that was chosen, named by its [key].
     */
    fun chosen(key: String): TailoredResumeChosenTemplateHttpResponse = TailoredResumeChosenTemplateHttpResponse(key)

    private fun sectionOf(section: ResumeSectionView): TailoredResumeSectionHttpResponse =
        TailoredResumeSectionHttpResponse(
            id = section.id.toString(),
            heading = section.heading,
            period = section.period,
            lines = section.lines.map(::lineOf),
        )

    private fun lineOf(line: ResumeLineView): TailoredResumeLineHttpResponse = TailoredResumeLineHttpResponse(
        id = line.id.toString(),
        text = line.text,
        style = line.style,
        sources = line.sources.map(::sourceOf),
    )

    private fun sourceOf(source: ResumeLineSourceView): TailoredResumeSourceHttpResponse =
        TailoredResumeSourceHttpResponse(quote = source.quote, saidAt = source.saidAt.toString())

    private fun templateOf(template: ResumeTemplateChoiceView): TailoredResumeTemplateChoiceHttpResponse =
        TailoredResumeTemplateChoiceHttpResponse(template.name, template.suitsAts, template.chosen)

    override fun toString(): String = "TailoredResumeHttpResponses"
}
