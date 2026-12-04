package tallyvane.resume.application.flow

import tallyvane.experience.contract.model.ExperienceRecordingDraftView
import tallyvane.experience.contract.model.ExperienceRecordingRequestView
import tallyvane.experience.contract.model.WorkExperienceView
import tallyvane.platform.kernel.UntrustedText
import tallyvane.resume.domain.line.ResumeLine
import tallyvane.resume.domain.line.ResumeLineWritingStyle
import tallyvane.resume.domain.resume.Resume
import kotlin.uuid.Uuid

/**
 * Plans what a person's words about one resume line become in the experience: the request that records them as an edit
 * of a line, and the line that results. The words are told to the experience in the workplace of the line's section,
 * so a new fact lands where the person already placed the line.
 */
public class ResumeLineExperienceFlow {
    /**
     * The request that records [words] of [account] as a change to a resume line, in [workplaceId] when the section of
     * the line has one.
     */
    public fun recordingOf(account: Uuid, words: UntrustedText, workplaceId: Uuid?): ExperienceRecordingRequestView =
        ExperienceRecordingRequestView(account, words, CHANNEL, null, workplaceId)

    /**
     * The workplace of the section that holds the line [lineId] in [resume], or null when that section has none.
     */
    public fun workplaceOf(resume: Resume, lineId: Uuid): Uuid? = ResumeStateReader().stateOf(resume).sections
        .firstOrNull { section -> section.lines.any { it.id == lineId } }
        ?.workplaceId

    /**
     * The ids of the facts [draft] heard that the experience holds once the draft is kept. A fact the experience
     * already had under another id is not in this list.
     */
    public fun newFactIds(draft: ExperienceRecordingDraftView, experience: WorkExperienceView): List<Uuid> {
        val held = experience.facts.map { it.id }.toSet()
        return draft.facts.map { it.id }.filter { it in held }
    }

    /**
     * The line [line] with [text] and the facts it already rests on, plus [newFactIds]. Written by the person, so its
     * style is [ResumeLineWritingStyle.EditedByPerson].
     */
    public fun editedLine(line: ResumeLine, text: String, newFactIds: List<Uuid>): ResumeLine =
        ResumeLine(line.id, text, (line.factIds + newFactIds).distinct(), ResumeLineWritingStyle.EditedByPerson)

    override fun toString(): String = "ResumeLineExperienceFlow"

    private companion object {
        const val CHANNEL = "resume_line_edit"
    }
}
