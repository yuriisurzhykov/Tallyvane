package tallyvane.resume.application.flow

import tallyvane.experience.contract.model.WorkExperienceView
import tallyvane.resume.domain.line.ResumeSourceFact
import tallyvane.vacancies.contract.model.VacancyView

/**
 * What a build of a resume rests on, as it was read before the model was asked: the vacancy, the experience and the
 * facts the model is asked to write from.
 */
public class ResumeBuildBasis(
    public val vacancy: VacancyView,
    public val experience: WorkExperienceView,
    public val selected: List<ResumeSourceFact>,
) {
    override fun equals(other: Any?): Boolean = other is ResumeBuildBasis &&
        other.vacancy == vacancy &&
        other.experience == experience &&
        other.selected == selected

    override fun hashCode(): Int = listOf(vacancy, experience, selected).hashCode()

    override fun toString(): String = "ResumeBuildBasis(${selected.size} facts)"
}
