package tallyvane.vacancymatching.application.usecase.show

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import tallyvane.vacancymatching.application.model.evaluation.CoverageEvaluationOutcome
import tallyvane.vacancymatching.application.model.screen.ComparisonCountView
import tallyvane.vacancymatching.application.port.evaluation.RequirementCoverageEvaluatorFake
import tallyvane.vacancymatching.application.usecase.ComparisonWorld
import tallyvane.vacancymatching.application.usecase.ComparisonWorld.Companion.ADA
import tallyvane.vacancymatching.application.usecase.ComparisonWorld.Companion.COMPANY
import tallyvane.vacancymatching.application.usecase.ComparisonWorld.Companion.DOCKER_REQUIREMENT_ID
import tallyvane.vacancymatching.application.usecase.ComparisonWorld.Companion.EVE
import tallyvane.vacancymatching.application.usecase.ComparisonWorld.Companion.KAFKA_REQUIREMENT_ID
import tallyvane.vacancymatching.application.usecase.ComparisonWorld.Companion.KOTLIN_FACT_ID
import tallyvane.vacancymatching.application.usecase.ComparisonWorld.Companion.KOTLIN_QUOTE
import tallyvane.vacancymatching.application.usecase.ComparisonWorld.Companion.KOTLIN_REQUIREMENT_ID
import tallyvane.vacancymatching.application.usecase.ComparisonWorld.Companion.POSITION
import tallyvane.vacancymatching.application.usecase.ComparisonWorld.Companion.VACANCY
import tallyvane.vacancymatching.application.usecase.ComparisonWorld.Companion.experience
import tallyvane.vacancymatching.application.usecase.ComparisonWorld.Companion.fact
import tallyvane.vacancymatching.application.usecase.ComparisonWorld.Companion.proposal
import tallyvane.vacancymatching.application.usecase.compare.CompareVacancyWithExperienceRequest
import tallyvane.vacancymatching.application.usecase.show.ShowVacancyComparisonOutcome.Failed
import tallyvane.vacancymatching.application.usecase.show.ShowVacancyComparisonOutcome.Shown
import tallyvane.vacancymatching.domain.coverage.RequirementCoverageLevel

class ShowVacancyComparisonSpec :
    StringSpec({
        "shows the count, the rows in order with their evidence, and the next question" {
            val world = ComparisonWorld()
            world.keepVacancy(ADA)
            world.keepExperience(ADA, experience(listOf(fact(KOTLIN_FACT_ID, listOf("kotlin"))), revision = 1L))
            world.compareWith(
                RequirementCoverageEvaluatorFake(
                    CoverageEvaluationOutcome.Evaluated(
                        listOf(
                            proposal(KOTLIN_REQUIREMENT_ID, RequirementCoverageLevel.Present, listOf(KOTLIN_FACT_ID)),
                            proposal(KAFKA_REQUIREMENT_ID, RequirementCoverageLevel.Missing),
                        ),
                    ),
                ),
            ).compare(CompareVacancyWithExperienceRequest(ADA, VACANCY))

            val screen = world.showUseCase().show(ShowVacancyComparisonRequest(ADA, VACANCY))
                .shouldBeInstanceOf<Shown>().screen

            screen.count shouldBe ComparisonCountView(COMPANY, POSITION, 1, 2, 1)
            screen.rows.map { it.requirementId } shouldContainExactly
                listOf(KOTLIN_REQUIREMENT_ID, KAFKA_REQUIREMENT_ID, DOCKER_REQUIREMENT_ID)
            screen.rows.map { it.level } shouldContainExactly listOf("present", "missing", "missing")
            screen.rows.first().evidence shouldBe KOTLIN_QUOTE
            screen.nextQuestion?.requirementId shouldBe KAFKA_REQUIREMENT_ID
            screen.outdated shouldBe false
        }

        "says the vacancy has not been compared yet" {
            val world = ComparisonWorld()
            world.keepVacancy(ADA)
            world.keepExperience(ADA, experience(listOf(fact(KOTLIN_FACT_ID, listOf("kotlin"))), revision = 1L))

            world.showUseCase().show(ShowVacancyComparisonRequest(ADA, VACANCY)) shouldBe Failed.NotComparedYet()
        }

        "says the vacancy is unknown when there is no such vacancy" {
            val world = ComparisonWorld()

            world.showUseCase().show(ShowVacancyComparisonRequest(ADA, VACANCY)) shouldBe Failed.UnknownVacancy()
        }

        "treats another account's vacancy as unknown, even when it was compared" {
            val world = ComparisonWorld()
            world.keepVacancy(ADA)
            world.keepExperience(ADA, experience(listOf(fact(KOTLIN_FACT_ID, listOf("kotlin"))), revision = 1L))
            world.compareWith(RequirementCoverageEvaluatorFake(CoverageEvaluationOutcome.Evaluated(emptyList())))
                .compare(CompareVacancyWithExperienceRequest(ADA, VACANCY))

            world.showUseCase().show(ShowVacancyComparisonRequest(EVE, VACANCY)) shouldBe Failed.UnknownVacancy()
        }

        "only reads: it writes nothing and shows an outdated comparison as outdated" {
            val world = ComparisonWorld()
            world.keepVacancy(ADA)
            world.keepExperience(ADA, experience(listOf(fact(KOTLIN_FACT_ID, listOf("kotlin"))), revision = 1L))
            world.compareWith(RequirementCoverageEvaluatorFake(CoverageEvaluationOutcome.Evaluated(emptyList())))
                .compare(CompareVacancyWithExperienceRequest(ADA, VACANCY))
            val stored = checkNotNull(world.comparisonRepository.find(ADA, VACANCY))
            world.comparisonRepository.save(stored.markedOutdated())
            val commits = world.commits()

            val screen = world.showUseCase().show(ShowVacancyComparisonRequest(ADA, VACANCY))
                .shouldBeInstanceOf<Shown>().screen

            screen.outdated shouldBe true
            world.commits() shouldBe commits
        }
    })
