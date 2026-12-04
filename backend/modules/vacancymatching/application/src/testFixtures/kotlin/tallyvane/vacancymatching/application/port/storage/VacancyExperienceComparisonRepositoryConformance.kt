package tallyvane.vacancymatching.application.port.storage

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import tallyvane.platform.kernel.TransactionRunner
import tallyvane.platform.kernel.Verdict
import tallyvane.vacancymatching.domain.comparison.ComparisonKey
import tallyvane.vacancymatching.domain.comparison.ComparisonStamp
import tallyvane.vacancymatching.domain.comparison.VacancyExperienceComparison
import tallyvane.vacancymatching.domain.coverage.RequirementCoverage
import tallyvane.vacancymatching.domain.coverage.RequirementCoverageLevel
import tallyvane.vacancymatching.domain.coverage.RequirementCoveragePriority
import kotlin.time.Instant
import kotlin.uuid.Uuid

private val ADA: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000a1")
private val EVE: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000a2")
private val VACANCY: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000b1")
private val OTHER_VACANCY: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000b2")
private val REQUIREMENT: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000c1")
private val REQUIREMENT_TWO: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000c2")
private val REQUIREMENT_THREE: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000c3")
private val REQUIREMENT_FOUR: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000c4")
private val FACT: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000f1")
private val FACT_TWO: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000f2")
private val FACT_THREE: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000f3")
private val AT: Instant = Instant.parse("2026-12-03T09:00:00Z")

/**
 * What every implementation of [VacancyExperienceComparisonRepository] must do, in Postgres or in memory. Every method
 * is judged for its own account only.
 */
abstract class VacancyExperienceComparisonRepositoryConformance : StringSpec() {
    protected abstract suspend fun fresh(): Subject

    interface Subject {
        val comparisons: VacancyExperienceComparisonRepository
        val transactions: TransactionRunner
    }

    private suspend fun <T> Subject.inOwn(call: () -> T): T = transactions.inTransaction { Verdict.Commit(call()) }

    private fun comparisonOf(account: Uuid, vacancy: Uuid, revision: Long): VacancyExperienceComparison {
        val open = RequirementCoverage(
            REQUIREMENT,
            RequirementCoveragePriority.Required,
            RequirementCoverageLevel.Missing,
            emptyList(),
            null,
            false,
        )
        return VacancyExperienceComparison.compared(
            ComparisonKey(account, vacancy),
            listOf(open),
            ComparisonStamp(revision, AT, setOf(FACT)),
        )
    }

    init {
        "gives back what was saved, and nothing for another account or another vacancy" {
            val subject = fresh()
            val saved = comparisonOf(ADA, VACANCY, 1L)
            subject.inOwn { subject.comparisons.save(saved) }

            subject.inOwn { subject.comparisons.find(ADA, VACANCY) } shouldBe saved
            subject.inOwn { subject.comparisons.find(EVE, VACANCY) }.shouldBeNull()
            subject.inOwn { subject.comparisons.find(ADA, OTHER_VACANCY) }.shouldBeNull()
        }

        "keeps the newer comparison when the same vacancy is saved again" {
            val subject = fresh()
            subject.inOwn { subject.comparisons.save(comparisonOf(ADA, VACANCY, 1L)) }
            val newer = comparisonOf(ADA, VACANCY, 2L)

            subject.inOwn { subject.comparisons.save(newer) }

            subject.inOwn { subject.comparisons.find(ADA, VACANCY) } shouldBe newer
        }

        "lists only the comparisons of the account asked about" {
            val subject = fresh()
            val first = comparisonOf(ADA, VACANCY, 1L)
            val second = comparisonOf(ADA, OTHER_VACANCY, 1L)
            subject.inOwn {
                subject.comparisons.save(first)
                subject.comparisons.save(second)
                subject.comparisons.save(comparisonOf(EVE, VACANCY, 1L))
            }

            subject.inOwn { subject.comparisons.ofAccount(ADA) } shouldContainExactlyInAnyOrder listOf(first, second)
        }

        "marks outdated only the account's comparisons made at an older revision, and keeps their stamps" {
            val subject = fresh()
            val older = comparisonOf(ADA, VACANCY, 1L)
            val current = comparisonOf(ADA, OTHER_VACANCY, 5L)
            val theirs = comparisonOf(EVE, VACANCY, 1L)
            subject.inOwn {
                subject.comparisons.save(older)
                subject.comparisons.save(current)
                subject.comparisons.save(theirs)
            }

            subject.inOwn { subject.comparisons.markOutdatedOf(ADA, 3L) }

            subject.inOwn { subject.comparisons.find(ADA, VACANCY) } shouldBe older.markedOutdated()
            subject.inOwn { subject.comparisons.find(ADA, OTHER_VACANCY) } shouldBe current
            subject.inOwn { subject.comparisons.find(EVE, VACANCY) } shouldBe theirs
        }

        "keeps every field of a comparison, its coverage order, notes, answers, outdated flag and seen facts" {
            val subject = fresh()
            val comparison = VacancyExperienceComparison.compared(
                ComparisonKey(ADA, VACANCY),
                listOf(
                    RequirementCoverage(
                        REQUIREMENT_THREE,
                        RequirementCoveragePriority.Required,
                        RequirementCoverageLevel.Present,
                        listOf(FACT, FACT_TWO),
                        "line one\nsaid \"yes\"",
                        true,
                    ),
                    RequirementCoverage(
                        REQUIREMENT,
                        RequirementCoveragePriority.NiceToHave,
                        RequirementCoverageLevel.Partial,
                        listOf(FACT_THREE, FACT),
                        null,
                        false,
                    ),
                    RequirementCoverage(
                        REQUIREMENT_TWO,
                        RequirementCoveragePriority.Required,
                        RequirementCoverageLevel.Missing,
                        emptyList(),
                        null,
                        false,
                    ),
                ),
                ComparisonStamp(7L, AT, setOf(FACT, FACT_TWO, FACT_THREE)),
            ).markedOutdated()

            subject.inOwn { subject.comparisons.save(comparison) }

            subject.inOwn { subject.comparisons.find(ADA, VACANCY) } shouldBe comparison
        }

        "keeps every level and both priorities, and an empty set of seen facts" {
            val subject = fresh()
            val comparison = VacancyExperienceComparison.compared(
                ComparisonKey(ADA, OTHER_VACANCY),
                listOf(
                    RequirementCoverage(
                        REQUIREMENT_FOUR,
                        RequirementCoveragePriority.Required,
                        RequirementCoverageLevel.NeverHad,
                        emptyList(),
                        null,
                        true,
                    ),
                    RequirementCoverage(
                        REQUIREMENT_TWO,
                        RequirementCoveragePriority.NiceToHave,
                        RequirementCoverageLevel.Present,
                        listOf(FACT_TWO),
                        "a note",
                        false,
                    ),
                    RequirementCoverage(
                        REQUIREMENT,
                        RequirementCoveragePriority.NiceToHave,
                        RequirementCoverageLevel.Missing,
                        emptyList(),
                        null,
                        false,
                    ),
                    RequirementCoverage(
                        REQUIREMENT_THREE,
                        RequirementCoveragePriority.Required,
                        RequirementCoverageLevel.Partial,
                        listOf(FACT),
                        null,
                        true,
                    ),
                ),
                ComparisonStamp(1L, AT, emptySet()),
            )

            subject.inOwn { subject.comparisons.save(comparison) }

            subject.inOwn { subject.comparisons.find(ADA, OTHER_VACANCY) } shouldBe comparison
        }

        "saving again with fewer coverages leaves none of the old ones" {
            val subject = fresh()
            subject.inOwn {
                subject.comparisons.save(
                    VacancyExperienceComparison.compared(
                        ComparisonKey(ADA, VACANCY),
                        listOf(
                            RequirementCoverage(
                                REQUIREMENT_TWO,
                                RequirementCoveragePriority.Required,
                                RequirementCoverageLevel.Missing,
                                emptyList(),
                                null,
                                false,
                            ),
                            RequirementCoverage(
                                REQUIREMENT_THREE,
                                RequirementCoveragePriority.Required,
                                RequirementCoverageLevel.Present,
                                listOf(FACT),
                                null,
                                false,
                            ),
                        ),
                        ComparisonStamp(1L, AT, setOf(FACT)),
                    ),
                )
            }
            val smaller = comparisonOf(ADA, VACANCY, 2L)

            subject.inOwn { subject.comparisons.save(smaller) }

            subject.inOwn { subject.comparisons.find(ADA, VACANCY) } shouldBe smaller
        }

        "erases only the comparisons of the account it is told" {
            val subject = fresh()
            val theirs = comparisonOf(EVE, VACANCY, 1L)
            subject.inOwn {
                subject.comparisons.save(comparisonOf(ADA, VACANCY, 1L))
                subject.comparisons.save(theirs)
            }

            subject.inOwn { subject.comparisons.eraseOf(ADA) }

            subject.inOwn { subject.comparisons.ofAccount(ADA) }.shouldBeEmpty()
            subject.inOwn { subject.comparisons.find(EVE, VACANCY) } shouldBe theirs
        }
    }
}
