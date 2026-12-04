package tallyvane.resume.application.usecase.build

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.types.shouldBeInstanceOf
import tallyvane.experience.contract.model.ExperienceFactView
import tallyvane.platform.kernel.TransactionRunnerFake
import tallyvane.resume.application.model.writing.ResumeRewritingRequest
import tallyvane.resume.application.model.writing.ResumeWritingOutcome
import tallyvane.resume.application.model.writing.ResumeWritingRequest
import tallyvane.resume.application.port.model.ResumeLineWriter
import tallyvane.resume.application.port.model.ResumeLineWriterFake
import tallyvane.resume.application.usecase.ResumeWorld
import tallyvane.resume.application.usecase.ResumeWorld.Companion.ADA
import tallyvane.resume.application.usecase.ResumeWorld.Companion.EVE
import tallyvane.resume.application.usecase.ResumeWorld.Companion.KOTLIN_FACT
import tallyvane.resume.application.usecase.ResumeWorld.Companion.LOOSE_FACT
import tallyvane.resume.application.usecase.ResumeWorld.Companion.NEW_WORKPLACE
import tallyvane.resume.application.usecase.ResumeWorld.Companion.NOW
import tallyvane.resume.application.usecase.ResumeWorld.Companion.VACANCY
import tallyvane.resume.application.usecase.ResumeWorld.Companion.scripted
import tallyvane.resume.domain.resume.Resume
import tallyvane.resume.domain.resume.ResumeContent
import tallyvane.resume.domain.resume.ResumeKey
import tallyvane.resume.domain.resume.ResumeTemplate
import kotlin.uuid.Uuid

private val RESUME_ID: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000e0")
private const val KOTLIN_LINE = "Built the billing service in Kotlin"
private val REQUEST = BuildResumeForVacancyRequest(ADA, VACANCY)
private val NOTHING_WRITTEN = ResumeWritingOutcome.Written(emptyList())

private fun committedCount(world: ResumeWorld): Int =
    world.transactions.endings.count { it == TransactionRunnerFake.Ending.Committed }

private fun linesOf(outcome: BuildResumeForVacancyOutcome) =
    outcome.shouldBeInstanceOf<BuildResumeForVacancyOutcome.Built>().screen.sections.first().lines

private fun kept(): Resume =
    Resume.built(ResumeKey(RESUME_ID, ADA, VACANCY), ResumeContent("Kept", emptyList(), emptyList()), NOW)

class BuildResumeForVacancySpec :
    StringSpec({
        "builds the resume from the model line and templated lines, newest workplace first" {
            val world = ResumeWorld()
            val outcome = world.buildUseCase(scripted(listOf(KOTLIN_FACT) to KOTLIN_LINE)).build(REQUEST)

            val screen = outcome.shouldBeInstanceOf<BuildResumeForVacancyOutcome.Built>().screen
            screen.headline shouldBe "Senior Developer"
            screen.skills shouldBe listOf("kotlin", "leadership")
            screen.sections.map { it.heading } shouldContainExactly
                listOf("Senior Developer, Globex", "Developer, Initech")
            screen.sections.map { it.period } shouldContainExactly listOf("Mar 2021 \u2013 Jun 2023", "2019")
            screen.sections.first().lines.map { it.text } shouldContainExactly
                listOf(KOTLIN_LINE, "Led a team of 4 engineers")
            screen.sections.first().lines.map { it.style } shouldContainExactly
                listOf("rewritten_by_model", "templated")
            screen.sections.last().lines.map { it.text } shouldContainExactly listOf("Maintained a Java monolith")
            screen.templates.single { it.chosen }.name shouldBe "plain"
            screen.frozen shouldBe false
            world.resumes.find(ADA, VACANCY) shouldNotBe null
            world.history.records shouldBe listOf(Triple(ADA, VACANCY, NOW))
            committedCount(world) shouldBe 1
        }

        "replaces a written line that names a technology its facts do not cite" {
            val world = ResumeWorld()
            val outcome = world.buildUseCase(scripted(listOf(KOTLIN_FACT) to "$KOTLIN_LINE and Java")).build(REQUEST)

            val lines = linesOf(outcome)
            lines.map { it.text } shouldContainExactly listOf(KOTLIN_LINE, "Led a team of 4 engineers")
            lines.map { it.style } shouldContainExactly listOf("templated", "templated")
        }

        "replaces a written line that has a number no cited fact gives" {
            val world = ResumeWorld()
            val outcome = world.buildUseCase(scripted(listOf(KOTLIN_FACT) to "Built a billing service for 500 users"))
                .build(REQUEST)

            val first = linesOf(outcome).first()
            first.text shouldBe KOTLIN_LINE
            first.style shouldBe "templated"
        }

        "gives a templated line to every fact the model did not cover" {
            val world = ResumeWorld()
            val outcome = world.buildUseCase(NOTHING_WRITTEN).build(REQUEST)

            val texts = outcome.shouldBeInstanceOf<BuildResumeForVacancyOutcome.Built>().screen.sections
                .flatMap { section -> section.lines.map { it.text } }
            texts shouldContainExactly listOf(KOTLIN_LINE, "Led a team of 4 engineers", "Maintained a Java monolith")
        }

        "keeps facts with no workplace in the last section, named Other" {
            val world = ResumeWorld()
            val loose = ExperienceFactView(
                LOOSE_FACT,
                null,
                "result",
                "Gave talks at meetups",
                listOf("gave talks"),
                emptyList(),
                emptyList(),
                emptyList(),
                NOW,
            )
            world.keepFacts(ResumeWorld.facts() + loose)

            val sections = world.buildUseCase(NOTHING_WRITTEN).build(REQUEST)
                .shouldBeInstanceOf<BuildResumeForVacancyOutcome.Built>().screen.sections
            sections.last().heading shouldBe "Other"
            sections.last().period shouldBe ""
            sections.last().lines.map { it.text } shouldContainExactly listOf("Gave talks at meetups")
        }

        "says the vacancy is unknown and asks the model nothing" {
            val world = ResumeWorld()
            world.vacancies.forget(ADA, VACANCY)
            val writer = ResumeLineWriterFake(NOTHING_WRITTEN)

            world.buildUseCase(writer).build(REQUEST) shouldBe BuildResumeForVacancyOutcome.Failed.UnknownVacancy()
            writer.writingRequests shouldBe emptyList()
        }

        "treats another account's vacancy as unknown and changes nothing of it" {
            val world = ResumeWorld()

            world.buildUseCase(NOTHING_WRITTEN).build(BuildResumeForVacancyRequest(EVE, VACANCY))
                .shouldBeInstanceOf<BuildResumeForVacancyOutcome.Failed.UnknownVacancy>()
            world.resumes.find(EVE, VACANCY) shouldBe null
            world.history.records shouldBe emptyList()
        }

        "asks for the open questions first when the comparison still has them" {
            val world = ResumeWorld()
            world.keepComparison(ResumeWorld.comparison(openQuestions = 2))

            world.buildUseCase(NOTHING_WRITTEN).build(REQUEST)
                .shouldBeInstanceOf<BuildResumeForVacancyOutcome.Failed.OpenQuestionsRemain>().count shouldBe 2
        }

        "refuses while there is no comparison yet, as not compared and not as open questions" {
            val world = ResumeWorld()
            world.forgetComparison()
            val writer = ResumeLineWriterFake(NOTHING_WRITTEN)

            world.buildUseCase(writer).build(REQUEST) shouldBe BuildResumeForVacancyOutcome.Failed.NotCompared()
            writer.writingRequests shouldBe emptyList()
        }

        "refuses an outdated comparison as not compared" {
            val world = ResumeWorld()
            world.keepComparison(ResumeWorld.comparison(openQuestions = 0, outdated = true))
            val writer = ResumeLineWriterFake(NOTHING_WRITTEN)

            world.buildUseCase(writer).build(REQUEST) shouldBe BuildResumeForVacancyOutcome.Failed.NotCompared()
            writer.writingRequests shouldBe emptyList()
        }

        "shows a workplace with no facts as a section with its heading and period and no lines" {
            val world = ResumeWorld()
            world.keepFacts(ResumeWorld.facts().filter { it.workplaceId == NEW_WORKPLACE })

            val sections = world.buildUseCase(NOTHING_WRITTEN).build(REQUEST)
                .shouldBeInstanceOf<BuildResumeForVacancyOutcome.Built>().screen.sections

            sections.map { it.heading } shouldContainExactly
                listOf("Senior Developer, Globex", "Developer, Initech")
            sections.map { it.period } shouldContainExactly listOf("Mar 2021 \u2013 Jun 2023", "2019")
            sections.last().lines shouldBe emptyList()
        }

        "drops a written line whose fact is gone while the model is asked, and keeps the other lines" {
            val world = ResumeWorld()
            val writer = object : ResumeLineWriter {
                override suspend fun writeLines(request: ResumeWritingRequest): ResumeWritingOutcome {
                    world.keepFacts(ResumeWorld.facts().filter { it.id != KOTLIN_FACT })
                    return scripted(listOf(KOTLIN_FACT) to KOTLIN_LINE)
                }

                override suspend fun rewriteLine(request: ResumeRewritingRequest): ResumeWritingOutcome =
                    ResumeWritingOutcome.Unavailable()
            }

            val outcome = world.buildUseCase(writer).build(REQUEST)

            val screen = outcome.shouldBeInstanceOf<BuildResumeForVacancyOutcome.Built>().screen
            screen.sections.map { it.heading } shouldContainExactly
                listOf("Senior Developer, Globex", "Developer, Initech")
            screen.sections.flatMap { section -> section.lines.map { it.text } } shouldContainExactly
                listOf("Led a team of 4 engineers", "Maintained a Java monolith")
            world.resumes.find(ADA, VACANCY) shouldNotBe null
            committedCount(world) shouldBe 1
        }

        "says there is nothing to show and keeps nothing when every fact is gone while the model is asked" {
            val world = ResumeWorld()
            val writer = object : ResumeLineWriter {
                override suspend fun writeLines(request: ResumeWritingRequest): ResumeWritingOutcome {
                    world.keepFacts(emptyList())
                    return scripted(listOf(KOTLIN_FACT) to KOTLIN_LINE)
                }

                override suspend fun rewriteLine(request: ResumeRewritingRequest): ResumeWritingOutcome =
                    ResumeWritingOutcome.Unavailable()
            }

            world.buildUseCase(writer).build(REQUEST) shouldBe BuildResumeForVacancyOutcome.Failed.NothingToShow()
            world.resumes.find(ADA, VACANCY) shouldBe null
            world.history.records shouldBe emptyList()
            committedCount(world) shouldBe 0
        }

        "says there is nothing to show when the experience holds only workplaces" {
            val world = ResumeWorld()
            val workplaceOnly = ExperienceFactView(
                LOOSE_FACT,
                NEW_WORKPLACE,
                "workplace",
                "Worked at Globex",
                listOf("worked at globex"),
                emptyList(),
                emptyList(),
                emptyList(),
                NOW,
            )
            world.keepFacts(listOf(workplaceOnly))

            world.buildUseCase(NOTHING_WRITTEN).build(REQUEST)
                .shouldBeInstanceOf<BuildResumeForVacancyOutcome.Failed.NothingToShow>()
        }

        "refuses a frozen resume and changes nothing of it" {
            val world = ResumeWorld()
            val frozen = kept().frozen(NOW)
            world.resumes.save(frozen)
            val writer = ResumeLineWriterFake(NOTHING_WRITTEN)

            world.buildUseCase(writer).build(REQUEST) shouldBe BuildResumeForVacancyOutcome.Failed.Frozen()
            writer.writingRequests shouldBe emptyList()
            world.resumes.find(ADA, VACANCY) shouldBe frozen
            world.history.records shouldBe emptyList()
        }

        "says the model is unavailable and keeps nothing" {
            val world = ResumeWorld()

            world.buildUseCase(ResumeWritingOutcome.Unavailable()).build(REQUEST) shouldBe
                BuildResumeForVacancyOutcome.Failed.ModelUnavailable()
            world.resumes.find(ADA, VACANCY) shouldBe null
            world.history.records shouldBe emptyList()
            committedCount(world) shouldBe 0
        }

        "says the budget is spent and keeps nothing" {
            val world = ResumeWorld()

            world.buildUseCase(ResumeWritingOutcome.OverBudget()).build(REQUEST) shouldBe
                BuildResumeForVacancyOutcome.Failed.BudgetSpent()
            world.resumes.find(ADA, VACANCY) shouldBe null
        }

        "keeps nothing when the vacancy is deleted while the model is asked" {
            val world = ResumeWorld()
            val writer = object : ResumeLineWriter {
                override suspend fun writeLines(request: ResumeWritingRequest): ResumeWritingOutcome {
                    world.vacancies.forget(ADA, VACANCY)
                    return NOTHING_WRITTEN
                }

                override suspend fun rewriteLine(request: ResumeRewritingRequest): ResumeWritingOutcome =
                    ResumeWritingOutcome.Unavailable()
            }

            world.buildUseCase(writer).build(REQUEST) shouldBe BuildResumeForVacancyOutcome.Failed.UnknownVacancy()
            world.resumes.find(ADA, VACANCY) shouldBe null
            world.history.records shouldBe emptyList()
            committedCount(world) shouldBe 0
        }

        "rebuilds an existing resume and keeps its template" {
            val world = ResumeWorld()
            world.resumes.save(checkNotNull(kept().templateChosen(ResumeTemplate.Accent)))

            val outcome = world.buildUseCase(NOTHING_WRITTEN).build(REQUEST)

            outcome.shouldBeInstanceOf<BuildResumeForVacancyOutcome.Built>().screen.templates
                .single { it.chosen }.name shouldBe "accent"
        }
    })
