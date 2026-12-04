package tallyvane.vacancymatching.domain.coverage

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.shouldBe
import kotlin.uuid.Uuid

private val FIRST: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000a1")
private val SECOND: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000a2")
private val KNOWN_FACT: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000f1")
private val OTHER_FACT: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000f2")
private val FOREIGN_FACT: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000ff")
private val FACTS = setOf(KNOWN_FACT, OTHER_FACT)

private fun requirement(id: Uuid): RequirementToCover =
    RequirementToCover(id, "phrase", "summary", RequirementCoveragePriority.Required, emptyList())

private fun proposal(
    id: Uuid,
    level: RequirementCoverageLevel,
    facts: List<Uuid> = emptyList(),
    note: String? = null,
): ProposedRequirementCoverage = ProposedRequirementCoverage(id, level, facts, note)

class RequirementCoverageVerificationPolicySpec :
    StringSpec(
        {
            "gives one coverage per requirement in the order the requirements were given" {
                val policy = RequirementCoverageVerificationPolicy()

                val accepted = policy.accept(
                    listOf(requirement(SECOND), requirement(FIRST)),
                    listOf(proposal(FIRST, RequirementCoverageLevel.Missing)),
                    FACTS,
                )

                accepted.map { it.requirementId } shouldContainExactly listOf(SECOND, FIRST)
            }

            "drops a fact id that is not one of the living facts" {
                val policy = RequirementCoverageVerificationPolicy()

                val accepted = policy.accept(
                    listOf(requirement(FIRST)),
                    listOf(proposal(FIRST, RequirementCoverageLevel.Partial, listOf(KNOWN_FACT, FOREIGN_FACT))),
                    FACTS,
                )

                accepted.single().factIds shouldContainExactly listOf(KNOWN_FACT)
                accepted.single().level shouldBe RequirementCoverageLevel.Partial
            }

            "removes a repeated fact id" {
                val policy = RequirementCoverageVerificationPolicy()

                val accepted = policy.accept(
                    listOf(requirement(FIRST)),
                    listOf(proposal(FIRST, RequirementCoverageLevel.Partial, listOf(KNOWN_FACT, KNOWN_FACT))),
                    FACTS,
                )

                accepted.single().factIds shouldContainExactly listOf(KNOWN_FACT)
            }

            "lowers a present coverage whose facts are all unknown to missing" {
                val policy = RequirementCoverageVerificationPolicy()

                val accepted = policy.accept(
                    listOf(requirement(FIRST)),
                    listOf(proposal(FIRST, RequirementCoverageLevel.Present, listOf(FOREIGN_FACT))),
                    FACTS,
                )

                accepted.single().level shouldBe RequirementCoverageLevel.Missing
                accepted.single().factIds.shouldBeEmpty()
            }

            "keeps no fact ids when the resulting level is missing" {
                val policy = RequirementCoverageVerificationPolicy()

                val accepted = policy.accept(
                    listOf(requirement(FIRST)),
                    listOf(proposal(FIRST, RequirementCoverageLevel.Missing, listOf(KNOWN_FACT))),
                    FACTS,
                )

                accepted.single().level shouldBe RequirementCoverageLevel.Missing
                accepted.single().factIds.shouldBeEmpty()
            }

            "lowers a partial coverage without any facts to missing" {
                val policy = RequirementCoverageVerificationPolicy()

                val accepted = policy.accept(
                    listOf(requirement(FIRST)),
                    listOf(proposal(FIRST, RequirementCoverageLevel.Partial)),
                    FACTS,
                )

                accepted.single().level shouldBe RequirementCoverageLevel.Missing
            }

            "gives missing for a requirement the model did not mention" {
                val policy = RequirementCoverageVerificationPolicy()

                val accepted = policy.accept(listOf(requirement(FIRST)), emptyList(), FACTS)

                accepted.single().level shouldBe RequirementCoverageLevel.Missing
                accepted.single().answered shouldBe false
            }

            "turns a never-had proposal of the model into missing" {
                val policy = RequirementCoverageVerificationPolicy()

                val accepted = policy.accept(
                    listOf(requirement(FIRST)),
                    listOf(proposal(FIRST, RequirementCoverageLevel.NeverHad)),
                    FACTS,
                )

                accepted.single().level shouldBe RequirementCoverageLevel.Missing
            }

            "keeps the first of several proposals for the same requirement" {
                val policy = RequirementCoverageVerificationPolicy()

                val accepted = policy.accept(
                    listOf(requirement(FIRST)),
                    listOf(
                        proposal(FIRST, RequirementCoverageLevel.Missing, note = "first"),
                        proposal(FIRST, RequirementCoverageLevel.Present, listOf(KNOWN_FACT), "second"),
                    ),
                    FACTS,
                )

                accepted.single().level shouldBe RequirementCoverageLevel.Missing
                accepted.single().note shouldBe "first"
            }

            "cuts a note to two hundred characters" {
                val policy = RequirementCoverageVerificationPolicy()

                val accepted = policy.accept(
                    listOf(requirement(FIRST)),
                    listOf(proposal(FIRST, RequirementCoverageLevel.Missing, note = "a".repeat(250))),
                    FACTS,
                )

                accepted.single().note shouldBe "a".repeat(200)
            }

            "drops a trailing half of a surrogate pair when the note is cut" {
                val policy = RequirementCoverageVerificationPolicy()
                val note = "a".repeat(199) + "😀"

                val accepted = policy.accept(
                    listOf(requirement(FIRST)),
                    listOf(proposal(FIRST, RequirementCoverageLevel.Missing, note = note + "tail")),
                    FACTS,
                )

                accepted.single().note shouldBe "a".repeat(199)
            }

            "ignores a proposal for a requirement that is not in the vacancy" {
                val policy = RequirementCoverageVerificationPolicy()

                val accepted = policy.accept(
                    listOf(requirement(FIRST)),
                    listOf(proposal(SECOND, RequirementCoverageLevel.Present, listOf(KNOWN_FACT))),
                    FACTS,
                )

                accepted.map { it.requirementId } shouldContainExactly listOf(FIRST)
                accepted.single().level shouldBe RequirementCoverageLevel.Missing
            }

            "removes NUL and other control characters from a note" {
                val policy = RequirementCoverageVerificationPolicy()

                val accepted = policy.accept(
                    listOf(requirement(FIRST)),
                    listOf(proposal(FIRST, RequirementCoverageLevel.Missing, note = "a\u0000b\u0001c\u007fd\u009de")),
                    FACTS,
                )

                accepted.single().note shouldBe "abcde"
            }

            "keeps newline and tab in a note" {
                val policy = RequirementCoverageVerificationPolicy()

                val accepted = policy.accept(
                    listOf(requirement(FIRST)),
                    listOf(proposal(FIRST, RequirementCoverageLevel.Missing, note = "one\ntwo\tthree")),
                    FACTS,
                )

                accepted.single().note shouldBe "one\ntwo\tthree"
            }

            "removes a lone surrogate from a note" {
                val policy = RequirementCoverageVerificationPolicy()

                val accepted = policy.accept(
                    listOf(requirement(FIRST)),
                    listOf(
                        proposal(FIRST, RequirementCoverageLevel.Missing, note = "a\uD83Db\uDE00c"),
                    ),
                    FACTS,
                )

                accepted.single().note shouldBe "abc"
            }

            "keeps a valid surrogate pair in a note" {
                val policy = RequirementCoverageVerificationPolicy()

                val accepted = policy.accept(
                    listOf(requirement(FIRST)),
                    listOf(proposal(FIRST, RequirementCoverageLevel.Missing, note = "ok😀")),
                    FACTS,
                )

                accepted.single().note shouldBe "ok😀"
            }

            "gives a null note when only control characters remain" {
                val policy = RequirementCoverageVerificationPolicy()

                val accepted = policy.accept(
                    listOf(requirement(FIRST)),
                    listOf(proposal(FIRST, RequirementCoverageLevel.Missing, note = "\u0000\u0007\u001f")),
                    FACTS,
                )

                accepted.single().note shouldBe null
            }
        },
    )
