package tallyvane.vacancymatching.application.flow

import tallyvane.experience.contract.model.ExperienceFactView
import tallyvane.platform.kernel.Clock
import tallyvane.vacancies.contract.model.VacancyRequirementView
import tallyvane.vacancymatching.application.model.evaluation.CoverageEvaluationRequest
import tallyvane.vacancymatching.application.model.evaluation.EvidenceFactView
import tallyvane.vacancymatching.application.model.naming.RequirementCoveragePriorityNames
import tallyvane.vacancymatching.application.model.reading.ComparisonBasis
import tallyvane.vacancymatching.application.model.reading.VacancyExperienceComparisonReading
import tallyvane.vacancymatching.domain.coverage.ProposedRequirementCoverage
import tallyvane.vacancymatching.domain.coverage.RequirementCoverage
import tallyvane.vacancymatching.domain.coverage.RequirementToCover
import tallyvane.vacancymatching.domain.reevaluation.RequirementReevaluationSelection
import tallyvane.vacancymatching.domain.reevaluation.RequirementReevaluationSelectionPolicy
import kotlin.uuid.Uuid

/**
 * Plans what a comparison asks the model and turns the answer into coverages. The first comparison asks about every
 * requirement and every fact. A later one asks only about what changed, and every other requirement keeps its stored
 * coverage, with its years counted again by code.
 */
public class ComparisonEvaluationFlow(clock: Clock) {
    private val assessment = RequirementCoverageAssessmentFlow(clock)
    private val reevaluation = RequirementReevaluationSelectionPolicy()
    private val priorities = RequirementCoveragePriorityNames()

    /**
     * What the model is asked about for [basis]: every requirement and fact when there is no stored comparison,
     * otherwise the selection of what changed.
     */
    public fun selectionOf(basis: ComparisonBasis): RequirementReevaluationSelection {
        val factIds = basis.experience.facts.map { it.id }.toSet()
        val previous = basis.previous
        return if (previous == null) {
            RequirementReevaluationSelection(basis.vacancy.requirements.map { it.id }, factIds)
        } else {
            val reading = VacancyExperienceComparisonReading.of(previous)
            reevaluation.select(reading.coverages, factIds, reading.stamp.seenFactIds)
        }
    }

    /**
     * The request for the model about [selection] of [basis], made for [account]. A fact without a quote is sent with
     * an empty quote, so the model still sees it.
     */
    public fun requestOf(
        account: Uuid,
        basis: ComparisonBasis,
        selection: RequirementReevaluationSelection,
    ): CoverageEvaluationRequest = CoverageEvaluationRequest(
        account,
        askedOf(basis, selection),
        basis.experience.facts.filter { it.id in selection.factIds }.map { evidenceOf(it) },
        basis.experience.missingTopics,
    )

    /**
     * The coverages of the requirements the model was asked about, from its [proposed] answers checked against the
     * facts of [basis], in the order of the asked requirements.
     */
    public fun askedCoveragesOf(
        basis: ComparisonBasis,
        selection: RequirementReevaluationSelection,
        proposed: List<ProposedRequirementCoverage>,
    ): List<RequirementCoverage> = assessment.assess(askedOf(basis, selection), proposed, basis.experience)

    /**
     * The coverages of the requirements of [now] that are not in [asked]. Each keeps the coverage stored in [now] at
     * the moment of the write, so an answer or a decline made while the model was asked is not overwritten. Its years
     * are counted again from [now]'s experience.
     */
    public fun keptCoveragesOf(now: ComparisonBasis, asked: List<RequirementCoverage>): List<RequirementCoverage> {
        val askedIds = asked.map { it.requirementId }.toSet()
        val kept = now.vacancy.requirements.filter { it.id !in askedIds }.map { requirementOf(it) }
        return assessment.retained(kept, previousCoveragesOf(now), now.experience)
    }

    private fun askedOf(
        basis: ComparisonBasis,
        selection: RequirementReevaluationSelection,
    ): List<RequirementToCover> = basis.vacancy.requirements
        .filter { it.id in selection.requirementIds }
        .map { requirementOf(it) }

    private fun previousCoveragesOf(basis: ComparisonBasis): List<RequirementCoverage> =
        basis.previous?.let { VacancyExperienceComparisonReading.of(it).coverages }.orEmpty()

    /**
     * [requirement] of a vacancy as the comparison needs it, with its priority read by name.
     */
    public fun requirementOf(requirement: VacancyRequirementView): RequirementToCover = RequirementToCover(
        requirement.id,
        requirement.phrase,
        requirement.summary,
        checkNotNull(priorities.priorityNamed(requirement.priority)) { "A vacancy names a known priority." },
        requirement.skills,
    )

    private fun evidenceOf(fact: ExperienceFactView): EvidenceFactView = EvidenceFactView(
        fact.id,
        fact.category,
        fact.text,
        fact.quotes.firstOrNull().orEmpty(),
        fact.skills,
    )

    override fun toString(): String = "ComparisonEvaluationFlow"
}
