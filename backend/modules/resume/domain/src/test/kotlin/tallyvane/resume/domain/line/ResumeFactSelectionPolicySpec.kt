package tallyvane.resume.domain.line

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import kotlin.time.Instant
import kotlin.uuid.Uuid

private val WORKPLACE_ONE: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000d1")
private val WORKPLACE_TWO: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000d2")
private val SAYS_WORKED_AT: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000a0")
private val REQUIRED_SUPPORTED: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000a1")
private val REQUIRED_OTHER: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000a2")
private val WANTED_SUPPORTED: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000a3")
private val UNSUPPORTED_NEW: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000a4")
private val UNSUPPORTED_OLD: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000a5")
private val UNSUPPORTED_ELSEWHERE: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000a6")

private fun factOf(id: Uuid, workplaceId: Uuid?, category: String, saidAt: String): ResumeSourceFact =
    ResumeSourceFact(id, workplaceId, category, "text", "quote", emptyList(), emptyList(), Instant.parse(saidAt))

private val FACTS: List<ResumeSourceFact> = listOf(
    factOf(SAYS_WORKED_AT, WORKPLACE_ONE, "workplace", "2026-01-01T00:00:00Z"),
    factOf(REQUIRED_SUPPORTED, WORKPLACE_ONE, "result", "2024-01-01T00:00:00Z"),
    factOf(REQUIRED_OTHER, WORKPLACE_TWO, "project", "2022-01-01T00:00:00Z"),
    factOf(WANTED_SUPPORTED, WORKPLACE_ONE, "technology", "2025-01-01T00:00:00Z"),
    factOf(UNSUPPORTED_NEW, WORKPLACE_ONE, "result", "2023-01-01T00:00:00Z"),
    factOf(UNSUPPORTED_OLD, WORKPLACE_TWO, "result", "2020-01-01T00:00:00Z"),
    factOf(UNSUPPORTED_ELSEWHERE, null, "mentoring", "2021-01-01T00:00:00Z"),
)

private val SUPPORTS: List<ResumeRequirementSupport> = listOf(
    ResumeRequirementSupport(ResumeRequirementImportance.Required, listOf(REQUIRED_SUPPORTED, REQUIRED_OTHER)),
    ResumeRequirementSupport(ResumeRequirementImportance.NiceToHave, listOf(WANTED_SUPPORTED)),
)

class ResumeFactSelectionPolicySpec :
    StringSpec(
        {
            val policy = ResumeFactSelectionPolicy()

            "facts for required requirements come first, then nice to have, then the newest of the rest" {
                policy.select(SUPPORTS, FACTS, 8).map { it.id } shouldBe listOf(
                    REQUIRED_SUPPORTED,
                    REQUIRED_OTHER,
                    WANTED_SUPPORTED,
                    UNSUPPORTED_NEW,
                    UNSUPPORTED_ELSEWHERE,
                    UNSUPPORTED_OLD,
                )
            }

            "a fact that only says the person worked at a place is never chosen, even when it is the newest" {
                policy.select(emptyList(), FACTS, 8).none { it.id == SAYS_WORKED_AT } shouldBe true
            }

            "each workplace keeps at most the limit, and the ranked facts take the places" {
                policy.select(SUPPORTS, FACTS, 2).map { it.id } shouldBe listOf(
                    REQUIRED_SUPPORTED,
                    REQUIRED_OTHER,
                    WANTED_SUPPORTED,
                    UNSUPPORTED_ELSEWHERE,
                    UNSUPPORTED_OLD,
                )
            }

            "with a limit of one, each workplace keeps its newest fact and facts with no workplace form a group" {
                policy.select(emptyList(), FACTS, 1).map { it.id } shouldBe listOf(
                    WANTED_SUPPORTED,
                    REQUIRED_OTHER,
                    UNSUPPORTED_ELSEWHERE,
                )
            }

            "without supports the newest fact comes first" {
                policy.select(emptyList(), FACTS, 8).first().id shouldBe WANTED_SUPPORTED
            }

            "a limit of zero chooses nothing" {
                policy.select(SUPPORTS, FACTS, 0) shouldBe emptyList()
            }
        },
    )
