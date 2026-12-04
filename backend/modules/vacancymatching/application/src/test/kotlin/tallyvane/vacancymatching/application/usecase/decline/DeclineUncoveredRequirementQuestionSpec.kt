package tallyvane.vacancymatching.application.usecase.decline

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import tallyvane.vacancymatching.application.model.evaluation.CoverageEvaluationOutcome
import tallyvane.vacancymatching.application.model.reading.VacancyExperienceComparisonReading
import tallyvane.vacancymatching.application.model.target.RequirementTarget
import tallyvane.vacancymatching.application.port.evaluation.RequirementCoverageEvaluatorFake
import tallyvane.vacancymatching.application.usecase.ComparisonWorld
import tallyvane.vacancymatching.application.usecase.ComparisonWorld.Companion.ADA
import tallyvane.vacancymatching.application.usecase.ComparisonWorld.Companion.EVE
import tallyvane.vacancymatching.application.usecase.ComparisonWorld.Companion.KAFKA_REQUIREMENT_ID
import tallyvane.vacancymatching.application.usecase.ComparisonWorld.Companion.KOTLIN_FACT_ID
import tallyvane.vacancymatching.application.usecase.ComparisonWorld.Companion.KOTLIN_REQUIREMENT_ID
import tallyvane.vacancymatching.application.usecase.ComparisonWorld.Companion.REQUIREMENTS
import tallyvane.vacancymatching.application.usecase.ComparisonWorld.Companion.UNKNOWN_REQUIREMENT_ID
import tallyvane.vacancymatching.application.usecase.ComparisonWorld.Companion.VACANCY
import tallyvane.vacancymatching.application.usecase.ComparisonWorld.Companion.YEARS
import tallyvane.vacancymatching.application.usecase.ComparisonWorld.Companion.YEARS_REQUIREMENT_ID
import tallyvane.vacancymatching.application.usecase.ComparisonWorld.Companion.experience
import tallyvane.vacancymatching.application.usecase.ComparisonWorld.Companion.fact
import tallyvane.vacancymatching.application.usecase.compare.CompareVacancyWithExperienceRequest
import tallyvane.vacancymatching.application.usecase.decline.DeclineUncoveredRequirementQuestionOutcome.Declined
import tallyvane.vacancymatching.application.usecase.decline.DeclineUncoveredRequirementQuestionOutcome.Failed
import tallyvane.vacancymatching.domain.coverage.RequirementCoverageLevel

class DeclineUncoveredRequirementQuestionSpec :
    StringSpec({
        "declares the topic missing and marks the requirement never had and answered" {
            val world = ComparisonWorld().comparedWithKotlinOnly()

            val outcome = world.declineUseCase().decline(
                DeclineUncoveredRequirementQuestionRequest(ADA, RequirementTarget(VACANCY, KAFKA_REQUIREMENT_ID)),
            )

            val declined = outcome.shouldBeInstanceOf<Declined>()
            declined.screen.count.openQuestions shouldBe 0
            declined.screen.outdated shouldBe false
            world.declarations.topics shouldBe listOf("kafka")
            val kafka = world.storedCoverages(ADA).first { it.requirementId == KAFKA_REQUIREMENT_ID }
            kafka.level shouldBe RequirementCoverageLevel.NeverHad
            kafka.answered shouldBe true
            val stored = checkNotNull(world.comparisonRepository.find(ADA, VACANCY))
            VacancyExperienceComparisonReading.of(stored).outdated shouldBe false
            world.commits() shouldBe 2
        }

        "declares the phrase of a requirement that names no single skill" {
            val world = ComparisonWorld()
            world.keepVacancy(ADA, REQUIREMENTS + YEARS)
            world.keepExperience(ADA, experience(listOf(fact(KOTLIN_FACT_ID, listOf("kotlin"))), revision = 1L))
            val evaluator = RequirementCoverageEvaluatorFake(CoverageEvaluationOutcome.Evaluated(emptyList()))
            world.compareWith(evaluator).compare(CompareVacancyWithExperienceRequest(ADA, VACANCY))

            world.declineUseCase().decline(
                DeclineUncoveredRequirementQuestionRequest(ADA, RequirementTarget(VACANCY, YEARS_REQUIREMENT_ID)),
            )

            world.declarations.topics shouldBe listOf("5+ years of backend work")
        }

        "leaves a closed requirement as it is and writes nothing" {
            val world = ComparisonWorld().comparedWithKotlinOnly()

            val outcome = world.declineUseCase().decline(
                DeclineUncoveredRequirementQuestionRequest(ADA, RequirementTarget(VACANCY, KOTLIN_REQUIREMENT_ID)),
            )

            outcome.shouldBeInstanceOf<Declined>().screen.count.closed shouldBe 1
            world.declarations.topics.shouldBeEmpty()
            val kotlin = world.storedCoverages(ADA).first { it.requirementId == KOTLIN_REQUIREMENT_ID }
            kotlin.level shouldBe RequirementCoverageLevel.Present
            world.commits() shouldBe 1
        }

        "refuses a requirement the vacancy does not have, and declares nothing" {
            val world = ComparisonWorld().comparedWithKotlinOnly()

            val outcome = world.declineUseCase().decline(
                DeclineUncoveredRequirementQuestionRequest(ADA, RequirementTarget(VACANCY, UNKNOWN_REQUIREMENT_ID)),
            )

            outcome shouldBe Failed.UnknownRequirement()
            world.declarations.topics.shouldBeEmpty()
            world.commits() shouldBe 1
        }

        "refuses a requirement of another account's vacancy, and declares nothing" {
            val world = ComparisonWorld().comparedWithKotlinOnly()

            val outcome = world.declineUseCase().decline(
                DeclineUncoveredRequirementQuestionRequest(EVE, RequirementTarget(VACANCY, KAFKA_REQUIREMENT_ID)),
            )

            outcome shouldBe Failed.UnknownRequirement()
            world.declarations.topics.shouldBeEmpty()
            world.commits() shouldBe 1
        }

        "refuses a requirement of a vacancy that was never compared, and declares nothing" {
            val world = ComparisonWorld()
            world.keepVacancy(ADA)

            val outcome = world.declineUseCase().decline(
                DeclineUncoveredRequirementQuestionRequest(ADA, RequirementTarget(VACANCY, KAFKA_REQUIREMENT_ID)),
            )

            outcome shouldBe Failed.UnknownRequirement()
            world.declarations.topics.shouldBeEmpty()
            world.commits() shouldBe 0
        }

        "stays outdated with its old stamp when the comparison was outdated before the decline" {
            val world = ComparisonWorld().comparedWithKotlinOnly()
            world.keepExperience(ADA, experience(listOf(fact(KOTLIN_FACT_ID, listOf("kotlin"))), revision = 2L))
            world.comparisonRepository.markOutdatedOf(ADA, 2L)

            val outcome = world.declineUseCase().decline(
                DeclineUncoveredRequirementQuestionRequest(ADA, RequirementTarget(VACANCY, KAFKA_REQUIREMENT_ID)),
            )

            outcome.shouldBeInstanceOf<Declined>().screen.outdated shouldBe true
            val stored = checkNotNull(world.comparisonRepository.find(ADA, VACANCY))
            val reading = VacancyExperienceComparisonReading.of(stored)
            reading.outdated shouldBe true
            reading.stamp.experienceRevision shouldBe 1L
            val kafka = world.storedCoverages(ADA).first { it.requirementId == KAFKA_REQUIREMENT_ID }
            kafka.level shouldBe RequirementCoverageLevel.NeverHad
        }
    })
