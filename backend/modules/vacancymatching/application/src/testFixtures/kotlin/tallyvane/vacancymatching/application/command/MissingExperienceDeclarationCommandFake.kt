package tallyvane.vacancymatching.application.command

import tallyvane.experience.contract.command.MissingExperienceDeclarationCommand
import tallyvane.experience.contract.model.WorkExperienceView
import tallyvane.vacancymatching.application.port.storage.VacancyExperienceComparisonRepositoryFake
import tallyvane.vacancymatching.application.query.WorkExperienceQueryFake
import kotlin.uuid.Uuid

/**
 * A [MissingExperienceDeclarationCommand] that records each topic. A declared topic joins the missing topics of its
 * account and bumps the revision, and the comparisons of that account are marked outdated, as the real command does
 * inside the same transaction.
 */
class MissingExperienceDeclarationCommandFake(
    private val experiences: WorkExperienceQueryFake,
    private val comparisons: VacancyExperienceComparisonRepositoryFake,
) : MissingExperienceDeclarationCommand {
    private val declared = mutableListOf<Pair<Uuid, String>>()

    /**
     * The topics declared so far, in order.
     */
    val topics: List<String> get() = declared.map { it.second }

    override fun declareMissing(account: Uuid, topic: String) {
        declared += account to topic
        val current = experiences.experienceOf(account)
        val revision = current.revision + 1
        experiences.keep(
            account,
            WorkExperienceView(current.workplaces, current.facts, current.missingTopics + topic, revision),
        )
        comparisons.markOutdatedOf(account, revision)
    }

    override fun toString(): String = "MissingExperienceDeclarationCommandFake(${declared.size})"
}
