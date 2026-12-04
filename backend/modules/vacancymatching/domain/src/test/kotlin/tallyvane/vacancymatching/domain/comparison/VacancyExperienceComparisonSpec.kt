package tallyvane.vacancymatching.domain.comparison

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import tallyvane.vacancymatching.domain.coverage.RequirementCoverage
import tallyvane.vacancymatching.domain.coverage.RequirementCoverageLevel
import tallyvane.vacancymatching.domain.coverage.RequirementCoveragePriority
import kotlin.time.Instant
import kotlin.uuid.Uuid

private val ACCOUNT: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000a0")
private val VACANCY: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000b0")
private val FIRST: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000a1")
private val SECOND: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000a2")
private val THIRD: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000a3")
private val KNOWN_FACT: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000f1")
private val NEW_FACT: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000f2")
private val OLD_STAMP_AT: Instant = Instant.parse("2026-12-01T09:00:00Z")
private val NEW_STAMP_AT: Instant = Instant.parse("2026-12-04T09:00:00Z")
private val OLD_STAMP = ComparisonStamp(1L, OLD_STAMP_AT, setOf(KNOWN_FACT))
private val NEW_STAMP = ComparisonStamp(2L, NEW_STAMP_AT, setOf(KNOWN_FACT, NEW_FACT))
private val KEY = ComparisonKey(ACCOUNT, VACANCY)

private fun coverage(
    id: Uuid,
    level: RequirementCoverageLevel = RequirementCoverageLevel.Missing,
    priority: RequirementCoveragePriority = RequirementCoveragePriority.Required,
    facts: List<Uuid> = emptyList(),
    answered: Boolean = false,
) = RequirementCoverage(id, priority, level, facts, null, answered)

private fun comparisonWith(vararg coverages: RequirementCoverage): VacancyExperienceComparison =
    VacancyExperienceComparison.compared(KEY, coverages.toList(), OLD_STAMP)

private fun coveragesOf(comparison: VacancyExperienceComparison): List<RequirementCoverage> {
    val found = mutableListOf<RequirementCoverage>()
    comparison.writeTo(
        object : VacancyExperienceComparison.Record {
            override fun comparison(key: ComparisonKey, stamp: ComparisonStamp, outdated: Boolean) = Unit

            override fun coverage(ordinal: Int, coverage: RequirementCoverage) {
                found += coverage
            }
        },
    )
    return found
}

private fun stampOf(comparison: VacancyExperienceComparison): ComparisonStamp {
    val found = mutableListOf<ComparisonStamp>()
    comparison.writeTo(
        object : VacancyExperienceComparison.Record {
            override fun comparison(key: ComparisonKey, stamp: ComparisonStamp, outdated: Boolean) {
                found += stamp
            }

            override fun coverage(ordinal: Int, coverage: RequirementCoverage) = Unit
        },
    )
    return found.single()
}

class VacancyExperienceComparisonSpec :
    StringSpec(
        {
            "recomparing keeps the answer the person gave" {
                val answered = comparisonWith(
                    coverage(FIRST, RequirementCoverageLevel.Partial, facts = listOf(KNOWN_FACT), answered = true),
                )

                val recompared = answered.recomparedWith(
                    listOf(coverage(FIRST, RequirementCoverageLevel.Missing)),
                    NEW_STAMP,
                )

                recompared.coverageOf(FIRST).shouldNotBeNull().answered shouldBe true
                recompared.openQuestionCount() shouldBe 0
            }

            "recomparing replaces only the requirements it was given and keeps the others" {
                val comparison = comparisonWith(coverage(FIRST), coverage(SECOND))

                val recompared = comparison.recomparedWith(
                    listOf(coverage(SECOND, RequirementCoverageLevel.Partial, facts = listOf(KNOWN_FACT))),
                    NEW_STAMP,
                )

                coveragesOf(recompared).map { it.level } shouldContainExactly listOf(
                    RequirementCoverageLevel.Missing,
                    RequirementCoverageLevel.Partial,
                )
            }

            "recomparing appends a coverage of an unknown requirement at the end" {
                val comparison = comparisonWith(coverage(FIRST))

                val recompared = comparison.recomparedWith(listOf(coverage(THIRD)), NEW_STAMP)

                coveragesOf(recompared).map { it.requirementId } shouldContainExactly listOf(FIRST, THIRD)
            }

            "recomparing keeps a never-had coverage when the new evidence has no facts" {
                val declined = comparisonWith(coverage(FIRST)).declining(FIRST, OLD_STAMP).shouldNotBeNull()

                val recompared = declined.recomparedWith(
                    listOf(coverage(FIRST, RequirementCoverageLevel.Partial)),
                    NEW_STAMP,
                )

                recompared.coverageOf(FIRST).shouldNotBeNull().level shouldBe RequirementCoverageLevel.NeverHad
            }

            "recomparing replaces a never-had coverage when present facts prove the requirement" {
                val declined = comparisonWith(coverage(FIRST)).declining(FIRST, OLD_STAMP).shouldNotBeNull()

                val recompared = declined.recomparedWith(
                    listOf(coverage(FIRST, RequirementCoverageLevel.Present, facts = listOf(KNOWN_FACT))),
                    NEW_STAMP,
                )

                recompared.coverageOf(FIRST).shouldNotBeNull().level shouldBe RequirementCoverageLevel.Present
            }

            "recomparing clears the outdated flag and takes the new stamp" {
                val outdated = comparisonWith(coverage(FIRST)).markedOutdated()

                val recompared = outdated.recomparedWith(listOf(coverage(FIRST)), NEW_STAMP)

                recompared.isOutdated() shouldBe false
                stampOf(recompared) shouldBe NEW_STAMP
            }

            "answering an outdated comparison keeps it outdated and keeps its old stamp" {
                val outdated = comparisonWith(coverage(FIRST)).markedOutdated()

                val answered = outdated.answering(
                    coverage(FIRST, RequirementCoverageLevel.Present, facts = listOf(KNOWN_FACT)),
                    NEW_STAMP,
                ).shouldNotBeNull()

                answered.isOutdated() shouldBe true
                stampOf(answered) shouldBe OLD_STAMP
            }

            "answering a fresh comparison stays fresh and takes the new stamp" {
                val comparison = comparisonWith(coverage(FIRST))

                val answered = comparison.answering(
                    coverage(FIRST, RequirementCoverageLevel.Partial, facts = listOf(KNOWN_FACT)),
                    NEW_STAMP,
                ).shouldNotBeNull()

                answered.isOutdated() shouldBe false
                stampOf(answered) shouldBe NEW_STAMP
                answered.coverageOf(FIRST).shouldNotBeNull().answered shouldBe true
            }

            "reassessing an outdated comparison stays outdated and keeps its old stamp" {
                val outdated = comparisonWith(coverage(FIRST)).markedOutdated()

                val reassessed = outdated.reassessing(
                    listOf(coverage(FIRST, RequirementCoverageLevel.Partial, facts = listOf(KNOWN_FACT))),
                    NEW_STAMP,
                )

                reassessed.isOutdated() shouldBe true
                stampOf(reassessed) shouldBe OLD_STAMP
                coveragesOf(reassessed).single().level shouldBe RequirementCoverageLevel.Partial
            }

            "reassessing a fresh comparison takes the new stamp and merges like recomparing" {
                val comparison = comparisonWith(coverage(FIRST), coverage(SECOND))
                val fresh = listOf(coverage(SECOND, RequirementCoverageLevel.Partial, facts = listOf(KNOWN_FACT)))

                val reassessed = comparison.reassessing(fresh, NEW_STAMP)

                reassessed.isOutdated() shouldBe false
                stampOf(reassessed) shouldBe NEW_STAMP
                reassessed shouldBe comparison.recomparedWith(fresh, NEW_STAMP)
            }

            "reassessing an outdated comparison keeps the answer the person gave" {
                val answered = comparisonWith(
                    coverage(FIRST, RequirementCoverageLevel.Partial, facts = listOf(KNOWN_FACT), answered = true),
                ).markedOutdated()

                val reassessed = answered.reassessing(listOf(coverage(FIRST)), NEW_STAMP)

                reassessed.coverageOf(FIRST).shouldNotBeNull().answered shouldBe true
                reassessed.isOutdated() shouldBe true
            }

            "answering with no facts keeps a never-had requirement never had, and answers it" {
                val declined = comparisonWith(coverage(FIRST)).declining(FIRST, OLD_STAMP).shouldNotBeNull()

                val answered = declined.answering(coverage(FIRST), NEW_STAMP).shouldNotBeNull()

                val stored = answered.coverageOf(FIRST).shouldNotBeNull()
                stored.level shouldBe RequirementCoverageLevel.NeverHad
                stored.answered shouldBe true
            }

            "answering a never-had requirement with present facts replaces it" {
                val declined = comparisonWith(coverage(FIRST)).declining(FIRST, OLD_STAMP).shouldNotBeNull()

                val answered = declined.answering(
                    coverage(FIRST, RequirementCoverageLevel.Present, facts = listOf(KNOWN_FACT)),
                    NEW_STAMP,
                ).shouldNotBeNull()

                answered.coverageOf(FIRST).shouldNotBeNull().level shouldBe RequirementCoverageLevel.Present
            }

            "answering an unknown requirement gives nothing" {
                val comparison = comparisonWith(coverage(FIRST))

                comparison.answering(coverage(THIRD, RequirementCoverageLevel.Present), NEW_STAMP).shouldBeNull()
            }

            "declining a requirement records it as never had and answered" {
                val comparison = comparisonWith(coverage(FIRST, facts = listOf(KNOWN_FACT)))

                val declined = comparison.declining(FIRST, NEW_STAMP).shouldNotBeNull()

                val stored = declined.coverageOf(FIRST).shouldNotBeNull()
                stored.level shouldBe RequirementCoverageLevel.NeverHad
                stored.answered shouldBe true
                stored.factIds shouldBe emptyList()
            }

            "declining an unknown requirement gives nothing" {
                comparisonWith(coverage(FIRST)).declining(THIRD, NEW_STAMP).shouldBeNull()
            }

            "counts open questions among required requirements only" {
                val comparison = comparisonWith(
                    coverage(FIRST),
                    coverage(SECOND, priority = RequirementCoveragePriority.NiceToHave),
                    coverage(THIRD, answered = true),
                )

                comparison.openQuestionCount() shouldBe 1
            }

            "counts closed and total requirements among required ones only" {
                val comparison = comparisonWith(
                    coverage(FIRST, RequirementCoverageLevel.Present, facts = listOf(KNOWN_FACT)),
                    coverage(SECOND),
                    coverage(THIRD, priority = RequirementCoveragePriority.NiceToHave),
                )

                comparison.requiredClosed() shouldBe 1
                comparison.requiredTotal() shouldBe 2
            }

            "belongs only to its own account" {
                val comparison = comparisonWith(coverage(FIRST))

                comparison.isOf(ACCOUNT) shouldBe true
                comparison.isOf(VACANCY) shouldBe false
            }

            "writes the comparison and then every coverage in the vacancy's order" {
                val comparison = comparisonWith(coverage(SECOND), coverage(FIRST))

                coveragesOf(comparison).map { it.requirementId } shouldContainExactly listOf(SECOND, FIRST)
                stampOf(comparison) shouldBe OLD_STAMP
            }
        },
    )
