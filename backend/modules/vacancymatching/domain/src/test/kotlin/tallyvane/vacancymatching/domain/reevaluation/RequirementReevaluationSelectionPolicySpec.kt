package tallyvane.vacancymatching.domain.reevaluation

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.shouldBe
import tallyvane.vacancymatching.domain.coverage.RequirementCoverage
import tallyvane.vacancymatching.domain.coverage.RequirementCoverageLevel
import tallyvane.vacancymatching.domain.coverage.RequirementCoveragePriority
import kotlin.uuid.Uuid

private val FIRST: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000a1")
private val SECOND: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000a2")
private val KNOWN_FACT: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000f1")
private val NEW_FACT: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000f2")
private val GONE_FACT: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000f3")

private fun coverage(id: Uuid, level: RequirementCoverageLevel, facts: List<Uuid> = emptyList()) =
    RequirementCoverage(id, RequirementCoveragePriority.Required, level, facts, null, false)

class RequirementReevaluationSelectionPolicySpec :
    StringSpec(
        {
            "selects nothing when no fact is new and no support is lost" {
                val policy = RequirementReevaluationSelectionPolicy()

                val selection = policy.select(
                    listOf(coverage(FIRST, RequirementCoverageLevel.Missing)),
                    setOf(KNOWN_FACT),
                    setOf(KNOWN_FACT),
                )

                selection.isEmpty() shouldBe true
            }

            "selects the requirements that are not present when a fact is new" {
                val policy = RequirementReevaluationSelectionPolicy()

                val selection = policy.select(
                    listOf(
                        coverage(FIRST, RequirementCoverageLevel.Missing),
                        coverage(SECOND, RequirementCoverageLevel.Present, listOf(KNOWN_FACT)),
                    ),
                    setOf(KNOWN_FACT, NEW_FACT),
                    setOf(KNOWN_FACT),
                )

                selection.requirementIds shouldContainExactly listOf(FIRST)
                selection.factIds shouldBe setOf(NEW_FACT)
            }

            "selects a present requirement that lost a supporting fact and offers every living fact" {
                val policy = RequirementReevaluationSelectionPolicy()

                val selection = policy.select(
                    listOf(coverage(FIRST, RequirementCoverageLevel.Present, listOf(GONE_FACT, KNOWN_FACT))),
                    setOf(KNOWN_FACT, NEW_FACT),
                    setOf(GONE_FACT, KNOWN_FACT),
                )

                selection.requirementIds shouldContainExactly listOf(FIRST)
                selection.factIds shouldBe setOf(KNOWN_FACT, NEW_FACT)
            }

            "selects a partial requirement that lost a supporting fact and offers every living fact" {
                val policy = RequirementReevaluationSelectionPolicy()

                val selection = policy.select(
                    listOf(
                        coverage(SECOND, RequirementCoverageLevel.Present, listOf(KNOWN_FACT)),
                        coverage(FIRST, RequirementCoverageLevel.Partial, listOf(GONE_FACT, KNOWN_FACT)),
                    ),
                    setOf(KNOWN_FACT),
                    setOf(GONE_FACT, KNOWN_FACT),
                )

                selection.requirementIds shouldContainExactly listOf(FIRST)
                selection.factIds shouldBe setOf(KNOWN_FACT)
            }

            "selects nothing for a new fact when every requirement is already present" {
                val policy = RequirementReevaluationSelectionPolicy()

                val selection = policy.select(
                    listOf(coverage(FIRST, RequirementCoverageLevel.Present, listOf(KNOWN_FACT))),
                    setOf(KNOWN_FACT, NEW_FACT),
                    setOf(KNOWN_FACT),
                )

                selection.isEmpty() shouldBe true
                selection.requirementIds.shouldBeEmpty()
            }

            "offers the new facts with the facts that already support the chosen requirements" {
                val policy = RequirementReevaluationSelectionPolicy()

                val selection = policy.select(
                    listOf(coverage(FIRST, RequirementCoverageLevel.Partial, listOf(KNOWN_FACT))),
                    setOf(KNOWN_FACT, NEW_FACT),
                    setOf(KNOWN_FACT),
                )

                selection.factIds shouldBe setOf(KNOWN_FACT, NEW_FACT)
            }
        },
    )
