package tallyvane.vacancies.domain.requirement

import tallyvane.platform.kernel.IdGenerator

/**
 * What a requirement is checked against: the skill slugs the catalog lists, and the source of ids for the requirements
 * that pass.
 */
public class RequirementContext(public val knownSkills: Set<String>, public val ids: IdGenerator) {
    override fun toString(): String = "RequirementContext(${knownSkills.size} skills)"
}
