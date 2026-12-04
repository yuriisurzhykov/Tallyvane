package tallyvane.vacancymatching.application.port.evaluation

import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.shouldBe
import tallyvane.vacancymatching.application.model.evaluation.CoverageEvaluationOutcome
import tallyvane.vacancymatching.application.model.evaluation.CoverageEvaluationRequest
import kotlin.uuid.Uuid

private val ADA: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000a1")

class RequirementCoverageEvaluatorFakeSpec : RequirementCoverageEvaluatorConformance() {
    override suspend fun fresh(): RequirementCoverageEvaluator = RequirementCoverageEvaluatorFake(
        CoverageEvaluationOutcome.Evaluated(emptyList()),
    )

    init {
        "gives back the configured outcome and keeps every request it was asked" {
            val evaluator = RequirementCoverageEvaluatorFake(CoverageEvaluationOutcome.OverBudget())
            val request = CoverageEvaluationRequest(ADA, emptyList(), emptyList(), emptyList())

            evaluator.evaluate(request) shouldBe CoverageEvaluationOutcome.OverBudget()
            evaluator.requests shouldHaveSize 1
        }
    }
}
