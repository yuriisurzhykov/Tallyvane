package tallyvane.interviewpreparation.domain.briefing

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import kotlin.uuid.Uuid

private val FACT: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000f1")
private val UNKNOWN_FACT: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000f2")
private val OPEN_REQUIREMENT: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000c1")
private val CLOSED_REQUIREMENT: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000c2")
private val UNKNOWN_REQUIREMENT: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000d1")
private val KNOWN: BriefingGrounds = BriefingGrounds(
    factIds = setOf(FACT),
    requirementIds = setOf(OPEN_REQUIREMENT, CLOSED_REQUIREMENT),
    openRequirementIds = setOf(OPEN_REQUIREMENT),
)

class InterviewBriefingGroundingPolicySpec :
    StringSpec(
        {
            fun point(text: String, facts: List<Uuid> = emptyList(), requirements: List<Uuid> = emptyList()) =
                InterviewBriefingPoint(text, facts, requirements)

            fun sections(
                aboutYou: List<InterviewBriefingPoint> = emptyList(),
                aboutCompany: List<InterviewBriefingPoint> = emptyList(),
                toClose: List<InterviewBriefingPoint> = emptyList(),
                question: String? = null,
            ): InterviewBriefingSections = InterviewBriefingSections(aboutYou, aboutCompany, toClose, question)

            "a point about the person stays only when it rests on a known fact" {
                val policy = InterviewBriefingGroundingPolicy()
                val grounded = point("Led the team", facts = listOf(FACT))
                val invented = point("Ran a marathon", facts = listOf(UNKNOWN_FACT))

                val accepted = policy.accept(sections(aboutYou = listOf(invented, grounded)), KNOWN)

                accepted.aboutYou shouldBe listOf(grounded)
            }

            "a point about the company stays only when it names a known requirement" {
                val policy = InterviewBriefingGroundingPolicy()
                val grounded = point("They use Kotlin", requirements = listOf(OPEN_REQUIREMENT))
                val invented = point("They sell cars", requirements = listOf(UNKNOWN_REQUIREMENT))

                val accepted = policy.accept(sections(aboutCompany = listOf(invented, grounded)), KNOWN)

                accepted.aboutCompany shouldBe listOf(grounded)
            }

            "a point to close stays only for a requirement that is still open" {
                val policy = InterviewBriefingGroundingPolicy()
                val open = point("Show Kubernetes work", requirements = listOf(OPEN_REQUIREMENT))
                val closed = point("Show Terraform work", requirements = listOf(CLOSED_REQUIREMENT))

                val accepted = policy.accept(sections(toClose = listOf(closed, open)), KNOWN)

                accepted.toClose shouldBe listOf(open)
            }

            "references that do not exist are removed from a point that keeps others" {
                val policy = InterviewBriefingGroundingPolicy()
                val mixed = point("Led the team", facts = listOf(UNKNOWN_FACT, FACT))

                val accepted = policy.accept(sections(aboutYou = listOf(mixed)), KNOWN)

                accepted.aboutYou shouldBe listOf(point("Led the team", facts = listOf(FACT)))
            }

            "blank points and points longer than 300 characters are dropped" {
                val policy = InterviewBriefingGroundingPolicy()
                val blank = point("   ", facts = listOf(FACT))
                val tooLong = point("x".repeat(301), facts = listOf(FACT))
                val longest = point("x".repeat(300), facts = listOf(FACT))

                val accepted = policy.accept(sections(aboutYou = listOf(blank, tooLong, longest)), KNOWN)

                accepted.aboutYou shouldBe listOf(longest)
            }

            "each list keeps at most five points, the first five in their original order" {
                val policy = InterviewBriefingGroundingPolicy()
                val points = (1..7).map { number -> point("point $number", facts = listOf(FACT)) }

                val accepted = policy.accept(sections(aboutYou = points), KNOWN)

                accepted.aboutYou shouldBe points.take(5)
            }

            "the question to ask is kept as it is" {
                val policy = InterviewBriefingGroundingPolicy()

                val accepted = policy.accept(sections(question = "What is the on-call rota?"), KNOWN)

                accepted.questionToAsk shouldBe "What is the on-call rota?"
            }

            "a briefing with nothing grounded has no points left to show" {
                val policy = InterviewBriefingGroundingPolicy()
                val invented = point("Ran a marathon", facts = listOf(UNKNOWN_FACT))

                val accepted = policy.accept(sections(aboutYou = listOf(invented), question = "Why?"), KNOWN)

                accepted.hasAnyPoint() shouldBe false
            }
        },
    )
