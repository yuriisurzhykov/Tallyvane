package tallyvane.vacancymatching.application.usecase.compare

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.shouldBe
import tallyvane.vacancymatching.application.model.evaluation.CoverageEvaluationOutcome
import tallyvane.vacancymatching.application.model.evaluation.CoverageEvaluationRequest
import tallyvane.vacancymatching.application.model.reading.VacancyExperienceComparisonReading
import tallyvane.vacancymatching.application.model.screen.ComparisonCountView
import tallyvane.vacancymatching.application.port.evaluation.RequirementCoverageEvaluator
import tallyvane.vacancymatching.application.port.evaluation.RequirementCoverageEvaluatorFake
import tallyvane.vacancymatching.application.usecase.ComparisonWorld
import tallyvane.vacancymatching.application.usecase.ComparisonWorld.Companion.ADA
import tallyvane.vacancymatching.application.usecase.ComparisonWorld.Companion.COMPANY
import tallyvane.vacancymatching.application.usecase.ComparisonWorld.Companion.DOCKER_REQUIREMENT_ID
import tallyvane.vacancymatching.application.usecase.ComparisonWorld.Companion.EVE
import tallyvane.vacancymatching.application.usecase.ComparisonWorld.Companion.KAFKA_FACT_ID
import tallyvane.vacancymatching.application.usecase.ComparisonWorld.Companion.KAFKA_REQUIREMENT_ID
import tallyvane.vacancymatching.application.usecase.ComparisonWorld.Companion.KOTLIN_FACT_ID
import tallyvane.vacancymatching.application.usecase.ComparisonWorld.Companion.KOTLIN_REQUIREMENT_ID
import tallyvane.vacancymatching.application.usecase.ComparisonWorld.Companion.POSITION
import tallyvane.vacancymatching.application.usecase.ComparisonWorld.Companion.REQUIREMENTS
import tallyvane.vacancymatching.application.usecase.ComparisonWorld.Companion.VACANCY
import tallyvane.vacancymatching.application.usecase.ComparisonWorld.Companion.WORKPLACE_ID
import tallyvane.vacancymatching.application.usecase.ComparisonWorld.Companion.YEARS
import tallyvane.vacancymatching.application.usecase.ComparisonWorld.Companion.experience
import tallyvane.vacancymatching.application.usecase.ComparisonWorld.Companion.fact
import tallyvane.vacancymatching.application.usecase.ComparisonWorld.Companion.proposal
import tallyvane.vacancymatching.application.usecase.ComparisonWorld.Companion.workplace
import tallyvane.vacancymatching.application.usecase.compare.CompareVacancyWithExperienceOutcome.Compared
import tallyvane.vacancymatching.application.usecase.compare.CompareVacancyWithExperienceOutcome.Failed
import tallyvane.vacancymatching.domain.coverage.RequirementCoverageLevel
import kotlin.uuid.Uuid

class CompareVacancyWithExperienceSpec :
    StringSpec({
        "compares a vacancy for the first time, asking about every requirement and every fact, in one write" {
            val world = ComparisonWorld()
            world.keepVacancy(ADA)
            world.keepExperience(ADA, experience(listOf(fact(KOTLIN_FACT_ID, listOf("kotlin"))), revision = 1L))
            val evaluator = RequirementCoverageEvaluatorFake(
                CoverageEvaluationOutcome.Evaluated(
                    listOf(
                        proposal(KOTLIN_REQUIREMENT_ID, RequirementCoverageLevel.Present, listOf(KOTLIN_FACT_ID)),
                        proposal(KAFKA_REQUIREMENT_ID, RequirementCoverageLevel.Missing),
                        proposal(DOCKER_REQUIREMENT_ID, RequirementCoverageLevel.Partial, listOf(KOTLIN_FACT_ID)),
                    ),
                ),
            )

            val outcome = world.compareWith(evaluator).compare(CompareVacancyWithExperienceRequest(ADA, VACANCY))

            outcome shouldBe Compared(ComparisonCountView(COMPANY, POSITION, 1, 2, 1))
            evaluator.requests.single().requirements.map { it.id } shouldContainExactly
                listOf(KOTLIN_REQUIREMENT_ID, KAFKA_REQUIREMENT_ID, DOCKER_REQUIREMENT_ID)
            evaluator.requests.single().facts.map { it.id } shouldContainExactly listOf(KOTLIN_FACT_ID)
            world.storedCoverages(ADA).map { it.level } shouldContainExactly listOf(
                RequirementCoverageLevel.Present,
                RequirementCoverageLevel.Missing,
                RequirementCoverageLevel.Partial,
            )
            world.commits() shouldBe 1
        }

        "returns the stored comparison without calling the model or writing when nothing changed" {
            val world = ComparisonWorld()
            world.keepVacancy(ADA)
            world.keepExperience(ADA, experience(listOf(fact(KOTLIN_FACT_ID, listOf("kotlin"))), revision = 1L))
            val first = RequirementCoverageEvaluatorFake(CoverageEvaluationOutcome.Evaluated(emptyList()))
            val compared = world.compareWith(first).compare(CompareVacancyWithExperienceRequest(ADA, VACANCY))
            val again = RequirementCoverageEvaluatorFake(CoverageEvaluationOutcome.Unavailable())

            val outcome = world.compareWith(again).compare(CompareVacancyWithExperienceRequest(ADA, VACANCY))

            outcome shouldBe compared
            again.requests.shouldBeEmpty()
            world.commits() shouldBe 1
        }

        "asks only about what changed after a new fact, and keeps the requirement that was closed" {
            val world = ComparisonWorld()
            world.keepVacancy(ADA)
            world.keepExperience(ADA, experience(listOf(fact(KOTLIN_FACT_ID, listOf("kotlin"))), revision = 1L))
            world.compareWith(
                RequirementCoverageEvaluatorFake(
                    CoverageEvaluationOutcome.Evaluated(
                        listOf(
                            proposal(KOTLIN_REQUIREMENT_ID, RequirementCoverageLevel.Present, listOf(KOTLIN_FACT_ID)),
                            proposal(KAFKA_REQUIREMENT_ID, RequirementCoverageLevel.Missing),
                            proposal(DOCKER_REQUIREMENT_ID, RequirementCoverageLevel.Partial, listOf(KOTLIN_FACT_ID)),
                        ),
                    ),
                ),
            ).compare(CompareVacancyWithExperienceRequest(ADA, VACANCY))
            world.keepExperience(
                ADA,
                experience(
                    listOf(fact(KOTLIN_FACT_ID, listOf("kotlin")), fact(KAFKA_FACT_ID, listOf("kafka"))),
                    revision = 2L,
                ),
            )
            val evaluator = RequirementCoverageEvaluatorFake(
                CoverageEvaluationOutcome.Evaluated(
                    listOf(
                        proposal(KAFKA_REQUIREMENT_ID, RequirementCoverageLevel.Present, listOf(KAFKA_FACT_ID)),
                        proposal(DOCKER_REQUIREMENT_ID, RequirementCoverageLevel.Partial, listOf(KOTLIN_FACT_ID)),
                    ),
                ),
            )

            val outcome = world.compareWith(evaluator).compare(CompareVacancyWithExperienceRequest(ADA, VACANCY))

            outcome shouldBe Compared(ComparisonCountView(COMPANY, POSITION, 2, 2, 0))
            evaluator.requests.single().requirements.map { it.id } shouldContainExactly
                listOf(KAFKA_REQUIREMENT_ID, DOCKER_REQUIREMENT_ID)
            evaluator.requests.single().facts.map { it.id } shouldContainExactly
                listOf(KOTLIN_FACT_ID, KAFKA_FACT_ID)
            world.storedCoverages(ADA).first().level shouldBe RequirementCoverageLevel.Present
            world.commits() shouldBe 2
        }

        "recounts a closed years requirement by code after the dates changed, without calling the model" {
            val world = ComparisonWorld()
            world.keepVacancy(ADA, listOf(YEARS))
            world.keepExperience(
                ADA,
                experience(
                    listOf(fact(KOTLIN_FACT_ID, listOf("kotlin"), WORKPLACE_ID)),
                    revision = 1L,
                    workplaces = listOf(workplace(WORKPLACE_ID, "2015-01", "2021-12")),
                ),
            )
            val first = world.compareWith(
                RequirementCoverageEvaluatorFake(
                    CoverageEvaluationOutcome.Evaluated(listOf(proposal(YEARS.id, RequirementCoverageLevel.Missing))),
                ),
            ).compare(CompareVacancyWithExperienceRequest(ADA, VACANCY))
            world.keepExperience(
                ADA,
                experience(
                    listOf(fact(KOTLIN_FACT_ID, listOf("kotlin"), WORKPLACE_ID)),
                    revision = 2L,
                    workplaces = listOf(workplace(WORKPLACE_ID, "2015-01", "2016-12")),
                ),
            )
            val evaluator = RequirementCoverageEvaluatorFake(CoverageEvaluationOutcome.Unavailable())

            val second = world.compareWith(evaluator).compare(CompareVacancyWithExperienceRequest(ADA, VACANCY))

            first shouldBe Compared(ComparisonCountView(COMPANY, POSITION, 1, 1, 0))
            second shouldBe Compared(ComparisonCountView(COMPANY, POSITION, 0, 1, 1))
            world.storedCoverages(ADA).single().level shouldBe RequirementCoverageLevel.Partial
            evaluator.requests.shouldBeEmpty()
        }

        "keeps the previous comparison and writes nothing when the model is unavailable" {
            val world = ComparisonWorld()
            world.keepVacancy(ADA)
            world.keepExperience(ADA, experience(listOf(fact(KOTLIN_FACT_ID, listOf("kotlin"))), revision = 1L))
            world.compareWith(RequirementCoverageEvaluatorFake(CoverageEvaluationOutcome.Evaluated(emptyList())))
                .compare(CompareVacancyWithExperienceRequest(ADA, VACANCY))
            val previous = world.comparisonRepository.find(ADA, VACANCY)
            world.keepExperience(ADA, experience(listOf(fact(KAFKA_FACT_ID, listOf("kafka"))), revision = 2L))

            val outcome = world.compareWith(RequirementCoverageEvaluatorFake(CoverageEvaluationOutcome.Unavailable()))
                .compare(CompareVacancyWithExperienceRequest(ADA, VACANCY))

            outcome shouldBe Failed.ModelUnavailable()
            world.comparisonRepository.find(ADA, VACANCY) shouldBe previous
            world.commits() shouldBe 1
        }

        "refuses when the daily budget is spent, and writes nothing" {
            val world = ComparisonWorld()
            world.keepVacancy(ADA)
            world.keepExperience(ADA, experience(listOf(fact(KOTLIN_FACT_ID, listOf("kotlin"))), revision = 1L))

            val outcome = world.compareWith(RequirementCoverageEvaluatorFake(CoverageEvaluationOutcome.OverBudget()))
                .compare(CompareVacancyWithExperienceRequest(ADA, VACANCY))

            outcome shouldBe Failed.BudgetSpent()
            world.comparisonRepository.find(ADA, VACANCY) shouldBe null
            world.commits() shouldBe 0
        }

        "refuses an unknown vacancy without calling the model" {
            val world = ComparisonWorld()
            world.keepExperience(ADA, experience(listOf(fact(KOTLIN_FACT_ID, listOf("kotlin"))), revision = 1L))
            val evaluator = RequirementCoverageEvaluatorFake(CoverageEvaluationOutcome.Evaluated(emptyList()))

            val outcome = world.compareWith(evaluator).compare(CompareVacancyWithExperienceRequest(ADA, VACANCY))

            outcome shouldBe Failed.UnknownVacancy()
            evaluator.requests.shouldBeEmpty()
            world.commits() shouldBe 0
        }

        "refuses a vacancy with no requirements without calling the model" {
            val world = ComparisonWorld()
            world.keepVacancy(ADA, emptyList())
            world.keepExperience(ADA, experience(listOf(fact(KOTLIN_FACT_ID, listOf("kotlin"))), revision = 1L))
            val evaluator = RequirementCoverageEvaluatorFake(CoverageEvaluationOutcome.Evaluated(emptyList()))

            val outcome = world.compareWith(evaluator).compare(CompareVacancyWithExperienceRequest(ADA, VACANCY))

            outcome shouldBe Failed.NoRequirements()
            evaluator.requests.shouldBeEmpty()
            world.commits() shouldBe 0
        }

        "refuses an account with no facts about its work without calling the model" {
            val world = ComparisonWorld()
            world.keepVacancy(ADA)
            world.keepExperience(ADA, experience(emptyList(), revision = 1L))
            val evaluator = RequirementCoverageEvaluatorFake(CoverageEvaluationOutcome.Evaluated(emptyList()))

            val outcome = world.compareWith(evaluator).compare(CompareVacancyWithExperienceRequest(ADA, VACANCY))

            outcome shouldBe Failed.NoExperience()
            evaluator.requests.shouldBeEmpty()
            world.commits() shouldBe 0
        }

        "treats another account's vacancy as unknown and changes nothing of it" {
            val world = ComparisonWorld()
            world.keepVacancy(ADA)
            world.keepExperience(EVE, experience(listOf(fact(KOTLIN_FACT_ID, listOf("kotlin"))), revision = 1L))
            val evaluator = RequirementCoverageEvaluatorFake(CoverageEvaluationOutcome.Evaluated(emptyList()))

            val outcome = world.compareWith(evaluator).compare(CompareVacancyWithExperienceRequest(EVE, VACANCY))

            outcome shouldBe Failed.UnknownVacancy()
            evaluator.requests.shouldBeEmpty()
            world.comparisonRepository.find(EVE, VACANCY) shouldBe null
            world.commits() shouldBe 0
        }

        "saves the comparison as outdated when the experience changed during the model call" {
            val world = ComparisonWorld()
            world.keepVacancy(ADA)
            world.keepExperience(ADA, experience(listOf(fact(KOTLIN_FACT_ID, listOf("kotlin"))), revision = 1L))
            val revising = object : RequirementCoverageEvaluator {
                override suspend fun evaluate(request: CoverageEvaluationRequest): CoverageEvaluationOutcome {
                    world.keepExperience(ADA, experience(listOf(fact(KAFKA_FACT_ID, listOf("kafka"))), revision = 2L))
                    val level = RequirementCoverageLevel.Present
                    val present = proposal(KOTLIN_REQUIREMENT_ID, level, listOf(KOTLIN_FACT_ID))
                    return CoverageEvaluationOutcome.Evaluated(listOf(present))
                }
            }

            val outcome = world.compareWith(revising).compare(CompareVacancyWithExperienceRequest(ADA, VACANCY))

            outcome shouldBe Compared(ComparisonCountView(COMPANY, POSITION, 1, 2, 1))
            val saved = world.comparisonRepository.find(ADA, VACANCY)
            saved?.isOutdated() shouldBe true
            VacancyExperienceComparisonReading.of(checkNotNull(saved)).stamp.experienceRevision shouldBe 1L
            world.commits() shouldBe 1
        }

        "sends a fact without a quote with an empty quote, and does not drop it" {
            val world = ComparisonWorld()
            world.keepVacancy(ADA)
            world.keepExperience(
                ADA,
                experience(listOf(fact(KOTLIN_FACT_ID, listOf("kotlin"), quotes = emptyList())), revision = 1L),
            )
            val evaluator = RequirementCoverageEvaluatorFake(CoverageEvaluationOutcome.Evaluated(emptyList()))

            world.compareWith(evaluator).compare(CompareVacancyWithExperienceRequest(ADA, VACANCY))

            evaluator.requests.single().facts.single().quote shouldBe ""
        }

        "stores a coverage for every requirement in the vacancy's order, and nothing for another account" {
            val world = ComparisonWorld()
            world.keepVacancy(ADA)
            world.keepExperience(ADA, experience(listOf(fact(KOTLIN_FACT_ID, listOf("kotlin"))), revision = 1L))
            world.compareWith(RequirementCoverageEvaluatorFake(CoverageEvaluationOutcome.Evaluated(emptyList())))
                .compare(CompareVacancyWithExperienceRequest(ADA, VACANCY))

            world.storedCoverages(ADA).map { it.requirementId } shouldContainExactly
                REQUIREMENTS.map { it.id }
            world.comparisonRepository.ofAccount(EVE).shouldBeEmpty()
        }

        "saves nothing and refuses when the vacancy is deleted during the model call" {
            val world = ComparisonWorld()
            world.keepVacancy(ADA)
            world.keepExperience(ADA, experience(listOf(fact(KOTLIN_FACT_ID, listOf("kotlin"))), revision = 1L))
            val deleting = object : RequirementCoverageEvaluator {
                override suspend fun evaluate(request: CoverageEvaluationRequest): CoverageEvaluationOutcome {
                    world.vacancyQuery.forget(ADA, VACANCY)
                    val level = RequirementCoverageLevel.Present
                    val proposed = proposal(KOTLIN_REQUIREMENT_ID, level, listOf(KOTLIN_FACT_ID))
                    return CoverageEvaluationOutcome.Evaluated(listOf(proposed))
                }
            }

            val outcome = world.compareWith(deleting).compare(CompareVacancyWithExperienceRequest(ADA, VACANCY))

            outcome shouldBe Failed.UnknownVacancy()
            world.comparisonRepository.find(ADA, VACANCY) shouldBe null
            world.commits() shouldBe 0
        }

        "saves nothing and refuses when the experience is emptied during the model call" {
            val world = ComparisonWorld()
            world.keepVacancy(ADA)
            world.keepExperience(ADA, experience(listOf(fact(KOTLIN_FACT_ID, listOf("kotlin"))), revision = 1L))
            val emptying = object : RequirementCoverageEvaluator {
                override suspend fun evaluate(request: CoverageEvaluationRequest): CoverageEvaluationOutcome {
                    world.keepExperience(ADA, experience(emptyList(), revision = 2L))
                    val level = RequirementCoverageLevel.Present
                    val proposed = proposal(KOTLIN_REQUIREMENT_ID, level, listOf(KOTLIN_FACT_ID))
                    return CoverageEvaluationOutcome.Evaluated(listOf(proposed))
                }
            }

            val outcome = world.compareWith(emptying).compare(CompareVacancyWithExperienceRequest(ADA, VACANCY))

            outcome shouldBe Failed.NoExperience()
            world.comparisonRepository.find(ADA, VACANCY) shouldBe null
            world.commits() shouldBe 0
        }

        "keeps a requirement the model was not asked about when it is declined during the model call" {
            val world = ComparisonWorld()
            world.keepVacancy(ADA)
            world.keepExperience(ADA, experience(listOf(fact(KOTLIN_FACT_ID, listOf("kotlin"))), revision = 1L))
            world.compareWith(
                RequirementCoverageEvaluatorFake(
                    CoverageEvaluationOutcome.Evaluated(
                        listOf(
                            proposal(KOTLIN_REQUIREMENT_ID, RequirementCoverageLevel.Present, listOf(KOTLIN_FACT_ID)),
                            proposal(KAFKA_REQUIREMENT_ID, RequirementCoverageLevel.Missing),
                            proposal(DOCKER_REQUIREMENT_ID, RequirementCoverageLevel.Present, listOf(KOTLIN_FACT_ID)),
                        ),
                    ),
                ),
            ).compare(CompareVacancyWithExperienceRequest(ADA, VACANCY))
            world.keepExperience(
                ADA,
                experience(
                    listOf(fact(KOTLIN_FACT_ID, listOf("kotlin")), fact(KAFKA_FACT_ID, listOf("kafka"))),
                    revision = 2L,
                ),
            )
            val asked = mutableListOf<Uuid>()
            val declining = object : RequirementCoverageEvaluator {
                override suspend fun evaluate(request: CoverageEvaluationRequest): CoverageEvaluationOutcome {
                    asked += request.requirements.map { it.id }
                    val stored = checkNotNull(world.comparisonRepository.find(ADA, VACANCY))
                    val stamp = VacancyExperienceComparisonReading.of(stored).stamp
                    world.comparisonRepository.save(checkNotNull(stored.declining(DOCKER_REQUIREMENT_ID, stamp)))
                    val kafka = proposal(KAFKA_REQUIREMENT_ID, RequirementCoverageLevel.Present, listOf(KAFKA_FACT_ID))
                    return CoverageEvaluationOutcome.Evaluated(listOf(kafka))
                }
            }

            world.compareWith(declining).compare(CompareVacancyWithExperienceRequest(ADA, VACANCY))

            asked shouldContainExactly listOf(KAFKA_REQUIREMENT_ID)
            world.storedCoverages(ADA).single { it.requirementId == DOCKER_REQUIREMENT_ID }.level shouldBe
                RequirementCoverageLevel.NeverHad
        }
    })
