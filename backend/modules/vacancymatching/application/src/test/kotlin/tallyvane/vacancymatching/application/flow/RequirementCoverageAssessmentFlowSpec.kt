package tallyvane.vacancymatching.application.flow

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.shouldBe
import tallyvane.experience.contract.model.ExperienceFactView
import tallyvane.experience.contract.model.WorkExperienceView
import tallyvane.experience.contract.model.WorkplaceView
import tallyvane.platform.kernel.ClockFake
import tallyvane.vacancymatching.domain.coverage.ProposedRequirementCoverage
import tallyvane.vacancymatching.domain.coverage.RequirementCoverage
import tallyvane.vacancymatching.domain.coverage.RequirementCoverageLevel
import tallyvane.vacancymatching.domain.coverage.RequirementCoveragePriority
import tallyvane.vacancymatching.domain.coverage.RequirementToCover
import kotlin.time.Instant
import kotlin.uuid.Uuid

private val NOW: Instant = Instant.parse("2026-12-04T09:00:00Z")
private val EARLIER: Instant = Instant.parse("2026-06-10T09:00:00Z")
private val FIRST: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000c1")
private val SECOND: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000c2")
private val FACT: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000f1")
private val KAFKA_FACT: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000f2")
private val OLD_WORKPLACE: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000e1")
private val NEW_WORKPLACE: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000e2")
private val OVERLAP_FIRST: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000e3")
private val OVERLAP_SECOND: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000e4")

private fun requirement(id: Uuid, summary: String, skills: List<String> = emptyList()) =
    RequirementToCover(id, summary, summary, RequirementCoveragePriority.Required, skills)

private fun proposal(
    id: Uuid,
    level: RequirementCoverageLevel,
    facts: List<Uuid> = emptyList(),
    note: String? = null,
) = ProposedRequirementCoverage(id, level, facts, note)

private fun workplace(id: Uuid, started: String?, ended: String?) = WorkplaceView(id, "Acme", null, started, ended)

private fun fact(id: Uuid, workplaceId: Uuid?, skills: List<String>) = ExperienceFactView(
    id,
    workplaceId,
    "result",
    "text",
    listOf("quote"),
    emptyList(),
    emptyList(),
    skills,
    NOW,
)

private fun experience(
    workplaces: List<WorkplaceView> = emptyList(),
    facts: List<ExperienceFactView> = emptyList(),
    missingTopics: List<String> = emptyList(),
) = WorkExperienceView(workplaces, facts, missingTopics, 1)

private fun flowAt(instant: Instant) = RequirementCoverageAssessmentFlow(ClockFake(instant))

class RequirementCoverageAssessmentFlowSpec :
    StringSpec({
        "keeps the level the model proposed for a requirement that asks for no years, with its facts and note" {
            val coverages = flowAt(NOW).assess(
                listOf(requirement(FIRST, "Kotlin in production")),
                listOf(proposal(FIRST, RequirementCoverageLevel.Partial, listOf(FACT), "a note")),
                experience(facts = listOf(fact(FACT, null, emptyList()))),
            )

            coverages shouldBe listOf(
                RequirementCoverage(
                    FIRST,
                    RequirementCoveragePriority.Required,
                    RequirementCoverageLevel.Partial,
                    listOf(FACT),
                    "a note",
                    false,
                ),
            )
        }

        "gives coverages in the order of the requirements" {
            val coverages = flowAt(NOW).assess(
                listOf(requirement(SECOND, "Kotlin"), requirement(FIRST, "Kafka")),
                emptyList(),
                experience(),
            )

            coverages.map { it.requirementId } shouldContainExactly listOf(SECOND, FIRST)
        }

        "counts the years by code and counts overlapping periods once" {
            val workplaces = listOf(
                workplace(OVERLAP_FIRST, "2019-01", "2021-06"),
                workplace(OVERLAP_SECOND, "2020-01", "2022-12"),
            )

            val coverages = flowAt(NOW).assess(
                listOf(requirement(FIRST, "4+ years of backend work"), requirement(SECOND, "5+ years of backend work")),
                listOf(
                    proposal(FIRST, RequirementCoverageLevel.Missing),
                    proposal(SECOND, RequirementCoverageLevel.Present),
                ),
                experience(workplaces = workplaces),
            )

            coverages.map { it.level } shouldContainExactly listOf(
                RequirementCoverageLevel.Present,
                RequirementCoverageLevel.Partial,
            )
        }

        "counts a workplace with no end until the current month" {
            val workplaces = listOf(workplace(OLD_WORKPLACE, "2021-01", null))

            val coverages = flowAt(NOW).assess(
                listOf(requirement(FIRST, "6+ years of work"), requirement(SECOND, "7+ years of work")),
                emptyList(),
                experience(workplaces = workplaces),
            )

            coverages.map { it.level } shouldContainExactly listOf(
                RequirementCoverageLevel.Present,
                RequirementCoverageLevel.Partial,
            )
        }

        "counts only the workplaces with a fact of the named skill when the requirement names skills" {
            val workplaces = listOf(
                workplace(OLD_WORKPLACE, "2015-01", "2019-12"),
                workplace(NEW_WORKPLACE, "2020-01", "2024-12"),
            )
            val facts = listOf(
                fact(KAFKA_FACT, OLD_WORKPLACE, listOf("Kafka")),
                fact(FACT, NEW_WORKPLACE, listOf("Java")),
            )

            val coverages = flowAt(NOW).assess(
                listOf(
                    requirement(FIRST, "7+ years of Kafka work", listOf("Kafka")),
                    requirement(SECOND, "7+ years of work"),
                ),
                listOf(
                    proposal(FIRST, RequirementCoverageLevel.Present, listOf(KAFKA_FACT)),
                    proposal(SECOND, RequirementCoverageLevel.Present, listOf(FACT)),
                ),
                experience(workplaces = workplaces, facts = facts),
            )

            coverages[0].level shouldBe RequirementCoverageLevel.Partial
            coverages[0].factIds shouldBe listOf(KAFKA_FACT)
            coverages[1].level shouldBe RequirementCoverageLevel.Present
        }

        "counts a bare year start from December and a whole month end, in a mix" {
            val workplaces = listOf(workplace(OLD_WORKPLACE, "2020", "2023-06"))

            val coverages = flowAt(NOW).assess(
                listOf(requirement(FIRST, "2+ years of work"), requirement(SECOND, "3+ years of work")),
                emptyList(),
                experience(workplaces = workplaces),
            )

            coverages.map { it.level } shouldContainExactly listOf(
                RequirementCoverageLevel.Present,
                RequirementCoverageLevel.Partial,
            )
        }

        "counts a bare year in the current year nothing while its December is still in the future" {
            val workplaces = listOf(workplace(OLD_WORKPLACE, "2026", null))

            val coverage = flowAt(EARLIER).assess(
                listOf(requirement(FIRST, "1+ years of work")),
                listOf(proposal(FIRST, RequirementCoverageLevel.Present, listOf(FACT))),
                experience(workplaces = workplaces, facts = listOf(fact(FACT, null, emptyList()))),
            ).single()

            coverage.level shouldBe RequirementCoverageLevel.Missing
            coverage.factIds shouldBe emptyList()
        }

        "a years level counted as missing keeps no fact ids and keeps the note" {
            val coverage = flowAt(NOW).assess(
                listOf(requirement(FIRST, "5+ years of work")),
                listOf(proposal(FIRST, RequirementCoverageLevel.Present, listOf(FACT), "a note")),
                experience(facts = listOf(fact(FACT, null, emptyList()))),
            ).single()

            coverage shouldBe RequirementCoverage(
                FIRST,
                RequirementCoveragePriority.Required,
                RequirementCoverageLevel.Missing,
                emptyList(),
                "a note",
                false,
            )
        }

        "turns a missing requirement that a remembered topic covers into answered never had, with no evidence" {
            val coverage = flowAt(NOW).assess(
                listOf(requirement(FIRST, "Kubernetes", listOf("Kubernetes"))),
                listOf(proposal(FIRST, RequirementCoverageLevel.Missing, emptyList(), "a note")),
                experience(missingTopics = listOf("  kubernetes ")),
            ).single()

            coverage shouldBe RequirementCoverage(
                FIRST,
                RequirementCoveragePriority.Required,
                RequirementCoverageLevel.NeverHad,
                emptyList(),
                null,
                true,
            )
        }

        "keeps a requirement with evidence when a remembered topic names it, and never makes it never had" {
            val coverage = flowAt(NOW).assess(
                listOf(requirement(FIRST, "Kubernetes", listOf("Kubernetes"))),
                listOf(proposal(FIRST, RequirementCoverageLevel.Present, listOf(FACT))),
                experience(
                    facts = listOf(fact(FACT, null, listOf("Kubernetes"))),
                    missingTopics = listOf("Kubernetes"),
                ),
            ).single()

            coverage.level shouldBe RequirementCoverageLevel.Present
            coverage.factIds shouldBe listOf(FACT)
            coverage.answered shouldBe false
        }

        "does not accept a never-had proposed by the model without a remembered topic" {
            val coverage = flowAt(NOW).assess(
                listOf(requirement(FIRST, "Kubernetes")),
                listOf(proposal(FIRST, RequirementCoverageLevel.NeverHad)),
                experience(),
            ).single()

            coverage.level shouldBe RequirementCoverageLevel.Missing
            coverage.answered shouldBe false
        }

        "keeps the previous coverage of a requirement not asked about, and counts its years again" {
            val previous = listOf(
                RequirementCoverage(
                    FIRST,
                    RequirementCoveragePriority.Required,
                    RequirementCoverageLevel.Present,
                    listOf(FACT),
                    "a note",
                    true,
                ),
            )
            val workplaces = listOf(workplace(OLD_WORKPLACE, "2016-01", "2016-12"))

            val coverage = flowAt(NOW).retained(
                listOf(requirement(FIRST, "5+ years of work")),
                previous,
                experience(workplaces = workplaces, facts = listOf(fact(FACT, null, emptyList()))),
            ).single()

            coverage shouldBe RequirementCoverage(
                FIRST,
                RequirementCoveragePriority.Required,
                RequirementCoverageLevel.Partial,
                listOf(FACT),
                "a note",
                true,
            )
        }

        "keeps a never-had of a requirement not asked about, answered" {
            val previous = listOf(
                RequirementCoverage(
                    FIRST,
                    RequirementCoveragePriority.Required,
                    RequirementCoverageLevel.NeverHad,
                    emptyList(),
                    null,
                    true,
                ),
            )

            val coverage = flowAt(NOW).retained(
                listOf(requirement(FIRST, "Kubernetes", listOf("Kubernetes"))),
                previous,
                experience(missingTopics = listOf("Kubernetes")),
            ).single()

            coverage shouldBe previous.single()
        }

        "turns a missing requirement not asked about into never had when a remembered topic covers it" {
            val previous = listOf(
                RequirementCoverage(
                    FIRST,
                    RequirementCoveragePriority.Required,
                    RequirementCoverageLevel.Missing,
                    emptyList(),
                    null,
                    false,
                ),
            )

            val coverage = flowAt(NOW).retained(
                listOf(requirement(FIRST, "Kubernetes", listOf("Kubernetes"))),
                previous,
                experience(missingTopics = listOf("kubernetes")),
            ).single()

            coverage.level shouldBe RequirementCoverageLevel.NeverHad
            coverage.answered shouldBe true
        }

        "gives no coverage for a requirement that has no previous coverage" {
            flowAt(NOW).retained(listOf(requirement(FIRST, "Kafka")), emptyList(), experience()) shouldBe emptyList()
        }
    })
