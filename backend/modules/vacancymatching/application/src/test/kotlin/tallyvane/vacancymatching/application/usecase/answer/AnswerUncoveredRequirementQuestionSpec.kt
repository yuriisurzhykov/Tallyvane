package tallyvane.vacancymatching.application.usecase.answer

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import tallyvane.experience.contract.model.ExperienceRecordingDraftView
import tallyvane.platform.kernel.UntrustedText
import tallyvane.vacancymatching.application.model.evaluation.CoverageEvaluationOutcome
import tallyvane.vacancymatching.application.model.evaluation.CoverageEvaluationRequest
import tallyvane.vacancymatching.application.model.reading.VacancyExperienceComparisonReading
import tallyvane.vacancymatching.application.model.screen.ComparisonCountView
import tallyvane.vacancymatching.application.model.screen.FollowUpQuestionView
import tallyvane.vacancymatching.application.model.target.RequirementTarget
import tallyvane.vacancymatching.application.port.evaluation.RequirementCoverageEvaluator
import tallyvane.vacancymatching.application.port.evaluation.RequirementCoverageEvaluatorFake
import tallyvane.vacancymatching.application.usecase.ComparisonWorld
import tallyvane.vacancymatching.application.usecase.ComparisonWorld.Companion.ADA
import tallyvane.vacancymatching.application.usecase.ComparisonWorld.Companion.COMPANY
import tallyvane.vacancymatching.application.usecase.ComparisonWorld.Companion.DOCKER_REQUIREMENT_ID
import tallyvane.vacancymatching.application.usecase.ComparisonWorld.Companion.ENTRY_ID
import tallyvane.vacancymatching.application.usecase.ComparisonWorld.Companion.EVE
import tallyvane.vacancymatching.application.usecase.ComparisonWorld.Companion.KAFKA_FACT_ID
import tallyvane.vacancymatching.application.usecase.ComparisonWorld.Companion.KAFKA_REQUIREMENT_ID
import tallyvane.vacancymatching.application.usecase.ComparisonWorld.Companion.KOTLIN_FACT_ID
import tallyvane.vacancymatching.application.usecase.ComparisonWorld.Companion.KOTLIN_REQUIREMENT_ID
import tallyvane.vacancymatching.application.usecase.ComparisonWorld.Companion.POSITION
import tallyvane.vacancymatching.application.usecase.ComparisonWorld.Companion.UNKNOWN_REQUIREMENT_ID
import tallyvane.vacancymatching.application.usecase.ComparisonWorld.Companion.VACANCY
import tallyvane.vacancymatching.application.usecase.ComparisonWorld.Companion.WORDS
import tallyvane.vacancymatching.application.usecase.ComparisonWorld.Companion.WORKPLACE_ID
import tallyvane.vacancymatching.application.usecase.ComparisonWorld.Companion.draft
import tallyvane.vacancymatching.application.usecase.ComparisonWorld.Companion.experience
import tallyvane.vacancymatching.application.usecase.ComparisonWorld.Companion.fact
import tallyvane.vacancymatching.application.usecase.ComparisonWorld.Companion.proposal
import tallyvane.vacancymatching.application.usecase.ComparisonWorld.Companion.workplace
import tallyvane.vacancymatching.application.usecase.answer.AnswerUncoveredRequirementQuestionOutcome.Answered
import tallyvane.vacancymatching.application.usecase.answer.AnswerUncoveredRequirementQuestionOutcome.Failed
import tallyvane.vacancymatching.application.usecase.answer.AnswerUncoveredRequirementQuestionOutcome.Failed.BudgetSpent
import tallyvane.vacancymatching.application.usecase.answer.AnswerUncoveredRequirementQuestionOutcome.Failed.ModelUnavailable
import tallyvane.vacancymatching.domain.coverage.RequirementCoverageLevel
import kotlin.uuid.Uuid

class AnswerUncoveredRequirementQuestionSpec :
    StringSpec({
        "keeps the words, answers the requirement and reassesses the others in one write" {
            val world = ComparisonWorld().comparedWithKotlinOnly()
            val evaluator = RequirementCoverageEvaluatorFake(
                CoverageEvaluationOutcome.Evaluated(
                    listOf(
                        proposal(KAFKA_REQUIREMENT_ID, RequirementCoverageLevel.Present, listOf(KAFKA_FACT_ID)),
                        proposal(DOCKER_REQUIREMENT_ID, RequirementCoverageLevel.Partial, listOf(KAFKA_FACT_ID)),
                    ),
                ),
            )
            val words = draft(
                facts = listOf(fact(KAFKA_FACT_ID, listOf("kafka"), WORKPLACE_ID)),
                workplaces = listOf(workplace(WORKPLACE_ID, "2020-01", "2022-01")),
            )

            val outcome = world.answer(evaluator, words, kafkaRequest())

            val answered = outcome.shouldBeInstanceOf<Answered>()
            answered.screen.count shouldBe ComparisonCountView(COMPANY, POSITION, 2, 2, 0)
            answered.followUp shouldBe null
            evaluator.requests.single().requirements.map { it.id } shouldContainExactly
                listOf(KAFKA_REQUIREMENT_ID, DOCKER_REQUIREMENT_ID)
            evaluator.requests.single().facts.map { it.id } shouldContainExactly
                listOf(KOTLIN_FACT_ID, KAFKA_FACT_ID)
            val kafka = world.storedCoverages(ADA).first { it.requirementId == KAFKA_REQUIREMENT_ID }
            kafka.level shouldBe RequirementCoverageLevel.Present
            kafka.answered shouldBe true
            val docker = world.storedCoverages(ADA).first { it.requirementId == DOCKER_REQUIREMENT_ID }
            docker.level shouldBe RequirementCoverageLevel.Partial
            docker.answered shouldBe false
            val stored = storedReading(world)
            stored.outdated shouldBe false
            stored.stamp.experienceRevision shouldBe 2L
            stored.stamp.seenFactIds shouldBe setOf(KOTLIN_FACT_ID, KAFKA_FACT_ID)
            world.recording.keptDrafts.size shouldBe 1
            world.commits() shouldBe 2
        }

        "asks which company a new fact was at when it has no workplace, for the entry of the words" {
            val world = ComparisonWorld().comparedWithKotlinOnly()
            val evaluator = RequirementCoverageEvaluatorFake(
                CoverageEvaluationOutcome.Evaluated(
                    listOf(proposal(KAFKA_REQUIREMENT_ID, RequirementCoverageLevel.Present, listOf(KAFKA_FACT_ID))),
                ),
            )

            val outcome = world.answer(evaluator, kafkaFactDraft(), kafkaRequest())

            outcome.shouldBeInstanceOf<Answered>().followUp shouldBe
                FollowUpQuestionView("company", "Which company was this at?", ENTRY_ID)
        }

        "asks for the month and year when the workplace of a new fact has only a bare start year" {
            val world = ComparisonWorld().comparedWithKotlinOnly()
            val evaluator = RequirementCoverageEvaluatorFake(
                CoverageEvaluationOutcome.Evaluated(
                    listOf(proposal(KAFKA_REQUIREMENT_ID, RequirementCoverageLevel.Present, listOf(KAFKA_FACT_ID))),
                ),
            )
            val words = draft(
                facts = listOf(fact(KAFKA_FACT_ID, listOf("kafka"), WORKPLACE_ID)),
                workplaces = listOf(workplace(WORKPLACE_ID, "2020", null)),
            )

            val outcome = world.answer(evaluator, words, kafkaRequest())

            outcome.shouldBeInstanceOf<Answered>().followUp shouldBe FollowUpQuestionView(
                "period",
                "Which month and year did you start there, and when did you finish?",
                ENTRY_ID,
            )
        }

        "keeps the words and leaves the question open when the model fails, and returns the failure" {
            val world = ComparisonWorld().comparedWithKotlinOnly()
            val evaluator = RequirementCoverageEvaluatorFake(CoverageEvaluationOutcome.Unavailable())

            val outcome = world.answer(evaluator, kafkaFactDraft(), kafkaRequest())

            outcome shouldBe ModelUnavailable()
            world.recording.keptDrafts.size shouldBe 1
            world.experienceQuery.experienceOf(ADA).facts.map { it.id } shouldContainExactly
                listOf(KOTLIN_FACT_ID, KAFKA_FACT_ID)
            val kafka = world.storedCoverages(ADA).first { it.requirementId == KAFKA_REQUIREMENT_ID }
            kafka.level shouldBe RequirementCoverageLevel.Missing
            kafka.answered shouldBe false
            world.commits() shouldBe 2
        }

        "keeps the words and returns the budget failure when the model says the budget is spent" {
            val world = ComparisonWorld().comparedWithKotlinOnly()
            val evaluator = RequirementCoverageEvaluatorFake(CoverageEvaluationOutcome.OverBudget())

            val outcome = world.answer(evaluator, kafkaFactDraft(), kafkaRequest())

            outcome shouldBe BudgetSpent()
            world.recording.keptDrafts.size shouldBe 1
            world.commits() shouldBe 2
        }

        "does not ask the model when the draft says it was unavailable, and keeps the words" {
            val world = ComparisonWorld().comparedWithKotlinOnly()
            val evaluator = RequirementCoverageEvaluatorFake(CoverageEvaluationOutcome.Evaluated(emptyList()))
            val words = draft(facts = listOf(fact(KAFKA_FACT_ID, listOf("kafka"))), status = "unavailable")

            val outcome = world.answer(evaluator, words, kafkaRequest())

            outcome shouldBe ModelUnavailable()
            evaluator.requests.shouldBeEmpty()
            world.recording.keptDrafts.size shouldBe 1
        }

        "does not ask the model when the draft says the budget is spent, and returns that failure" {
            val world = ComparisonWorld().comparedWithKotlinOnly()
            val evaluator = RequirementCoverageEvaluatorFake(CoverageEvaluationOutcome.Evaluated(emptyList()))
            val words = draft(facts = listOf(fact(KAFKA_FACT_ID, listOf("kafka"))), status = "over_budget")

            val outcome = world.answer(evaluator, words, kafkaRequest())

            outcome shouldBe BudgetSpent()
            evaluator.requests.shouldBeEmpty()
            world.recording.keptDrafts.size shouldBe 1
        }

        "keeps the words and shows the question still open, without evaluating, when no fact came out" {
            val world = ComparisonWorld().comparedWithKotlinOnly()
            val evaluator = RequirementCoverageEvaluatorFake(CoverageEvaluationOutcome.Evaluated(emptyList()))

            val outcome = world.answer(evaluator, draft(), kafkaRequest())

            val answered = outcome.shouldBeInstanceOf<Answered>()
            answered.followUp shouldBe null
            answered.screen.nextQuestion?.requirementId shouldBe KAFKA_REQUIREMENT_ID
            evaluator.requests.shouldBeEmpty()
            world.recording.keptDrafts.size shouldBe 1
            world.storedCoverages(ADA).first { it.requirementId == KAFKA_REQUIREMENT_ID }.answered shouldBe false
            world.commits() shouldBe 2
        }

        "shows the closed requirement and writes nothing when the requirement is closed already" {
            val world = ComparisonWorld().comparedWithKotlinOnly()
            val evaluator = RequirementCoverageEvaluatorFake(CoverageEvaluationOutcome.Evaluated(emptyList()))
            val words = draft(facts = listOf(fact(KAFKA_FACT_ID, listOf("kafka"))))
            val request = AnswerUncoveredRequirementQuestionRequest(
                ADA,
                RequirementTarget(VACANCY, KOTLIN_REQUIREMENT_ID),
                WORDS,
                null,
            )

            val outcome = world.answer(evaluator, words, request)

            outcome.shouldBeInstanceOf<Answered>().screen.count shouldBe
                ComparisonCountView(COMPANY, POSITION, 1, 2, 1)
            world.recording.requests.shouldBeEmpty()
            world.recording.keptDrafts.shouldBeEmpty()
            evaluator.requests.shouldBeEmpty()
            world.commits() shouldBe 1
        }

        "stays outdated with its old stamp when the comparison was outdated before the answer" {
            val world = ComparisonWorld().comparedWithKotlinOnly()
            world.keepExperience(ADA, experience(listOf(fact(KOTLIN_FACT_ID, listOf("kotlin"))), revision = 2L))
            world.comparisonRepository.markOutdatedOf(ADA, 2L)
            val evaluator = RequirementCoverageEvaluatorFake(
                CoverageEvaluationOutcome.Evaluated(
                    listOf(proposal(KAFKA_REQUIREMENT_ID, RequirementCoverageLevel.Present, listOf(KAFKA_FACT_ID))),
                ),
            )

            val outcome = world.answer(evaluator, kafkaFactDraft(), kafkaRequest())

            outcome.shouldBeInstanceOf<Answered>().screen.outdated shouldBe true
            val stored = storedReading(world)
            stored.outdated shouldBe true
            stored.stamp.experienceRevision shouldBe 1L
            world.storedCoverages(ADA).first { it.requirementId == KAFKA_REQUIREMENT_ID }.answered shouldBe true
        }

        "drops fact ids the model invented and does not close the requirement on them" {
            val world = ComparisonWorld().comparedWithKotlinOnly()
            val invented = Uuid.parse("00000000-0000-7000-8000-0000000000f9")
            val evaluator = RequirementCoverageEvaluatorFake(
                CoverageEvaluationOutcome.Evaluated(
                    listOf(proposal(KAFKA_REQUIREMENT_ID, RequirementCoverageLevel.Present, listOf(invented))),
                ),
            )

            world.answer(evaluator, draft(facts = listOf(fact(KAFKA_FACT_ID, listOf("kafka")))), kafkaRequest())

            val kafka = world.storedCoverages(ADA).first { it.requirementId == KAFKA_REQUIREMENT_ID }
            kafka.level shouldBe RequirementCoverageLevel.Missing
            kafka.factIds.shouldBeEmpty()
            kafka.answered shouldBe true
        }

        "keeps the channel the person used" {
            val world = ComparisonWorld().comparedWithKotlinOnly()
            val evaluator = RequirementCoverageEvaluatorFake(CoverageEvaluationOutcome.Evaluated(emptyList()))

            world.answer(evaluator, draft(), kafkaRequest(channel = "voice"))

            world.recording.requests.single().channel shouldBe "voice"
        }

        "asks the recording with the summary of the requirement as its topic and no workplace" {
            val world = ComparisonWorld().comparedWithKotlinOnly()
            val evaluator = RequirementCoverageEvaluatorFake(CoverageEvaluationOutcome.Evaluated(emptyList()))

            world.answer(evaluator, draft(), kafkaRequest())

            val asked = world.recording.requests.single()
            asked.channel shouldBe "requirement_answer"
            asked.topic shouldBe "Kafka"
            asked.workplaceId shouldBe null
            asked.words.cleaned() shouldBe WORDS
        }

        "refuses blank words and keeps nothing" {
            val world = ComparisonWorld().comparedWithKotlinOnly()
            val evaluator = RequirementCoverageEvaluatorFake(CoverageEvaluationOutcome.Evaluated(emptyList()))

            val outcome = world.answer(evaluator, draft(), kafkaRequest(words = "  \u200B  "))

            outcome shouldBe Failed.EmptyWords()
            world.recording.requests.shouldBeEmpty()
            evaluator.requests.shouldBeEmpty()
            world.commits() shouldBe 1
        }

        "refuses words longer than the limit before they are read" {
            val world = ComparisonWorld().comparedWithKotlinOnly()
            val evaluator = RequirementCoverageEvaluatorFake(CoverageEvaluationOutcome.Evaluated(emptyList()))

            val outcome = world.answer(
                evaluator,
                draft(),
                kafkaRequest(words = "a".repeat(UntrustedText.LIMIT + 1)),
            )

            outcome shouldBe Failed.TooLongWords()
            world.recording.requests.shouldBeEmpty()
            world.commits() shouldBe 1
        }

        "refuses a way of sending words the module does not know" {
            val world = ComparisonWorld().comparedWithKotlinOnly()
            val evaluator = RequirementCoverageEvaluatorFake(CoverageEvaluationOutcome.Evaluated(emptyList()))

            val outcome = world.answer(evaluator, draft(), kafkaRequest(channel = "sms"))

            outcome shouldBe Failed.UnknownChannel()
            world.recording.requests.shouldBeEmpty()
            world.commits() shouldBe 1
        }

        "refuses a requirement the vacancy does not have, and keeps nothing" {
            val world = ComparisonWorld().comparedWithKotlinOnly()
            val evaluator = RequirementCoverageEvaluatorFake(CoverageEvaluationOutcome.Evaluated(emptyList()))
            val request = AnswerUncoveredRequirementQuestionRequest(
                ADA,
                RequirementTarget(VACANCY, UNKNOWN_REQUIREMENT_ID),
                WORDS,
                null,
            )

            val outcome = world.answer(evaluator, draft(), request)

            outcome shouldBe Failed.UnknownRequirement()
            world.recording.requests.shouldBeEmpty()
            evaluator.requests.shouldBeEmpty()
            world.commits() shouldBe 1
        }

        "refuses a requirement of another account's vacancy, and keeps nothing" {
            val world = ComparisonWorld().comparedWithKotlinOnly()
            val evaluator = RequirementCoverageEvaluatorFake(CoverageEvaluationOutcome.Evaluated(emptyList()))
            val request = AnswerUncoveredRequirementQuestionRequest(
                EVE,
                RequirementTarget(VACANCY, KAFKA_REQUIREMENT_ID),
                WORDS,
                null,
            )

            val outcome = world.answer(evaluator, draft(), request)

            outcome shouldBe Failed.UnknownRequirement()
            world.recording.requests.shouldBeEmpty()
            world.commits() shouldBe 1
        }

        "refuses a requirement of a vacancy that was never compared, and keeps nothing" {
            val world = ComparisonWorld()
            world.keepVacancy(ADA)
            val evaluator = RequirementCoverageEvaluatorFake(CoverageEvaluationOutcome.Evaluated(emptyList()))

            val outcome = world.answer(evaluator, draft(), kafkaRequest())

            outcome shouldBe Failed.UnknownRequirement()
            world.recording.requests.shouldBeEmpty()
            world.commits() shouldBe 0
        }

        "keeps nothing when the vacancy is gone before the words are written" {
            val world = ComparisonWorld().comparedWithKotlinOnly()
            val evaluator = VacancyForgettingEvaluator(world)

            val outcome = world.answer(evaluator, kafkaFactDraft(), kafkaRequest())

            outcome shouldBe Failed.UnknownRequirement()
            world.recording.keptDrafts.shouldBeEmpty()
            world.commits() shouldBe 1
        }
    })

private fun kafkaFactDraft(): ExperienceRecordingDraftView = draft(facts = listOf(fact(KAFKA_FACT_ID, listOf("kafka"))))

private fun kafkaRequest(words: String = WORDS, channel: String? = null): AnswerUncoveredRequirementQuestionRequest =
    AnswerUncoveredRequirementQuestionRequest(ADA, RequirementTarget(VACANCY, KAFKA_REQUIREMENT_ID), words, channel)

private suspend fun ComparisonWorld.answer(
    evaluator: RequirementCoverageEvaluator,
    words: ExperienceRecordingDraftView,
    request: AnswerUncoveredRequirementQuestionRequest,
): AnswerUncoveredRequirementQuestionOutcome = answerWith(evaluator, words).answer(request)

private fun storedReading(world: ComparisonWorld): VacancyExperienceComparisonReading =
    VacancyExperienceComparisonReading.of(checkNotNull(world.comparisonRepository.find(ADA, VACANCY)))

// Forgets the vacancy while the model is asked, as a deletion made meanwhile would.
private class VacancyForgettingEvaluator(private val world: ComparisonWorld) : RequirementCoverageEvaluator {
    override suspend fun evaluate(request: CoverageEvaluationRequest): CoverageEvaluationOutcome {
        world.vacancyQuery.forget(ADA, VACANCY)
        return CoverageEvaluationOutcome.Evaluated(emptyList())
    }
}
