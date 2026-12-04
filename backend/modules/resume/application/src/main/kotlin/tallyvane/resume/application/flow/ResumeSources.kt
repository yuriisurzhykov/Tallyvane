package tallyvane.resume.application.flow

import tallyvane.experience.contract.query.WorkExperienceQuery
import tallyvane.resumecontacts.contract.query.ResumeContactDetailsQuery
import tallyvane.vacancies.contract.query.VacancyQuery
import tallyvane.vacancymatching.contract.query.VacancyComparisonQuery

/**
 * The readings the resume use cases need from the neighbouring modules: the vacancies, the comparisons with the
 * experience, the experience itself and the contact details. Grouped so a use case takes one collaborator for all four.
 */
public class ResumeSources(
    public val vacancies: VacancyQuery,
    public val comparisons: VacancyComparisonQuery,
    public val experience: WorkExperienceQuery,
    public val contacts: ResumeContactDetailsQuery,
) {
    override fun toString(): String = "ResumeSources"
}
