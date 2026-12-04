package tallyvane.resume.application.usecase.rewrite

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import tallyvane.catalog.contract.SkillCatalogFake
import tallyvane.experience.contract.model.ExperienceFactView
import tallyvane.platform.kernel.TransactionRunnerFake
import tallyvane.resume.application.flow.ResumeStateReader
import tallyvane.resume.application.model.writing.ResumeRewritingRequest
import tallyvane.resume.application.model.writing.ResumeWritingOutcome
import tallyvane.resume.application.model.writing.ResumeWritingRequest
import tallyvane.resume.application.port.model.ResumeLineWriter
import tallyvane.resume.application.port.model.ResumeLineWriterFake
import tallyvane.resume.application.usecase.ResumeWorld
import tallyvane.resume.application.usecase.ResumeWorld.Companion.ADA
import tallyvane.resume.application.usecase.ResumeWorld.Companion.EVE
import tallyvane.resume.application.usecase.ResumeWorld.Companion.KOTLIN_FACT
import tallyvane.resume.application.usecase.ResumeWorld.Companion.NEW_WORKPLACE
import tallyvane.resume.application.usecase.ResumeWorld.Companion.NOW
import tallyvane.resume.application.usecase.ResumeWorld.Companion.VACANCY
import tallyvane.resume.application.usecase.rewrite.RewriteResumeLineByInstructionOutcome.Failed
import tallyvane.resume.application.usecase.rewrite.RewriteResumeLineByInstructionOutcome.NeedsConfirmation
import tallyvane.resume.application.usecase.rewrite.RewriteResumeLineByInstructionOutcome.Saved
import tallyvane.resume.domain.line.ResumeLine
import tallyvane.resume.domain.line.ResumeLineWritingStyle
import tallyvane.resume.domain.resume.Resume
import tallyvane.resume.domain.resume.ResumeContent
import tallyvane.resume.domain.resume.ResumeKey
import tallyvane.resume.domain.resume.ResumeSection
import kotlin.uuid.Uuid

private val RESUME_ID: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000e0")
private val SECTION: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000c5")
private val LINE: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000e5")
private val MENTOR_FACT: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000f9")
private const val LINE_TEXT = "Built the billing service in Kotlin"
private const val INSTRUCTION = "Make it shorter"

class RewriteResumeLineByInstructionSpec :
    StringSpec({
        "rewrites the line and saves it as written by the model, citing the facts it had" {
            val world = worldWithLine()
            val writer =
                ResumeLineWriterFake(ResumeWorld.scripted(listOf(KOTLIN_FACT) to "Built billing in Kotlin"))

            val request = RewriteResumeLineByInstructionRequest(ADA, LINE, INSTRUCTION)

            val outcome = useCaseOf(world, writer).rewrite(request)

            outcome.shouldBeInstanceOf<Saved>().line.text shouldBe "Built billing in Kotlin"
            storedLine(world).style shouldBe ResumeLineWritingStyle.RewrittenByModel
            storedLine(world).factIds shouldBe listOf(KOTLIN_FACT)
            committedCount(world) shouldBe 1
            writer.rewritingRequests.single().lineText shouldBe LINE_TEXT
            writer.rewritingRequests.single().instruction shouldBe INSTRUCTION
            writer.rewritingRequests.single().facts.map { it.id } shouldBe listOf(KOTLIN_FACT)
        }

        "asks to confirm a number the model adds that no fact gives and saves nothing" {
            val world = worldWithLine()
            val writer = ResumeLineWriterFake(
                ResumeWorld.scripted(
                    listOf(KOTLIN_FACT) to "Built billing for 3 teams",
                ),
            )

            useCaseOf(world, writer).rewrite(RewriteResumeLineByInstructionRequest(ADA, LINE, INSTRUCTION)) shouldBe
                NeedsConfirmation(listOf("3"))
            storedLine(world).text shouldBe LINE_TEXT
            committedCount(world) shouldBe 0
        }

        "adds the fact that backs a known name the line did not cite" {
            val world = worldWithLine()
            world.keepFacts(ResumeWorld.facts() + mentorFact())
            val writer = ResumeLineWriterFake(
                ResumeWorld.scripted(listOf(KOTLIN_FACT) to "Built billing in Kotlin with Mentoring"),
            )

            useCaseOf(world, writer).rewrite(RewriteResumeLineByInstructionRequest(ADA, LINE, INSTRUCTION))
                .shouldBeInstanceOf<Saved>()
            storedLine(world).factIds shouldBe listOf(KOTLIN_FACT, MENTOR_FACT)
            committedCount(world) shouldBe 1
        }

        "refuses when the model is unavailable and saves nothing" {
            val world = worldWithLine()
            val writer = ResumeLineWriterFake(ResumeWritingOutcome.Unavailable())

            useCaseOf(world, writer).rewrite(RewriteResumeLineByInstructionRequest(ADA, LINE, INSTRUCTION)) shouldBe
                Failed.ModelUnavailable()
            storedLine(world).text shouldBe LINE_TEXT
            committedCount(world) shouldBe 0
        }

        "refuses when today's budget is spent and saves nothing" {
            val world = worldWithLine()
            val writer = ResumeLineWriterFake(ResumeWritingOutcome.OverBudget())

            useCaseOf(world, writer).rewrite(RewriteResumeLineByInstructionRequest(ADA, LINE, INSTRUCTION)) shouldBe
                Failed.BudgetSpent()
            storedLine(world).text shouldBe LINE_TEXT
            committedCount(world) shouldBe 0
        }

        "never saves a model line that is blank, too long or not exactly one" {
            val blank = ResumeLineWriterFake(ResumeWorld.scripted(listOf(KOTLIN_FACT) to "   "))
            val long = ResumeLineWriterFake(ResumeWorld.scripted(listOf(KOTLIN_FACT) to "x".repeat(251)))
            val two = ResumeLineWriterFake(
                ResumeWorld.scripted(listOf(KOTLIN_FACT) to "Built billing", listOf(KOTLIN_FACT) to "Led billing"),
            )
            listOf(blank, long, two).forEach { writer ->
                val world = worldWithLine()
                useCaseOf(
                    world,
                    writer,
                ).rewrite(RewriteResumeLineByInstructionRequest(ADA, LINE, INSTRUCTION)) shouldBe
                    Failed.ModelUnavailable()
                storedLine(world).text shouldBe LINE_TEXT
                committedCount(world) shouldBe 0
            }
        }

        "refuses a blank instruction before the model is asked" {
            val world = worldWithLine()
            val writer =
                ResumeLineWriterFake(ResumeWorld.scripted(listOf(KOTLIN_FACT) to "Built billing in Kotlin"))

            useCaseOf(world, writer).rewrite(RewriteResumeLineByInstructionRequest(ADA, LINE, "  ")) shouldBe
                Failed.EmptyText()
            writer.rewritingRequests.size shouldBe 0
        }

        "refuses an instruction longer than the limit before the model is asked" {
            val world = worldWithLine()
            val writer =
                ResumeLineWriterFake(ResumeWorld.scripted(listOf(KOTLIN_FACT) to "Built billing in Kotlin"))

            val request = RewriteResumeLineByInstructionRequest(ADA, LINE, "x".repeat(1001))

            useCaseOf(world, writer).rewrite(request) shouldBe Failed.TooLongText()
            writer.rewritingRequests.size shouldBe 0
        }

        "answers another account's line as not found and does not ask the model" {
            val world = worldWithLine()
            val writer =
                ResumeLineWriterFake(ResumeWorld.scripted(listOf(KOTLIN_FACT) to "Built billing in Kotlin"))

            useCaseOf(world, writer).rewrite(RewriteResumeLineByInstructionRequest(EVE, LINE, INSTRUCTION)) shouldBe
                Failed.UnknownLine()
            writer.rewritingRequests.size shouldBe 0
            storedLine(world).text shouldBe LINE_TEXT
        }

        "refuses a frozen resume without asking the model" {
            val world = worldWithLine(frozen = true)
            val writer =
                ResumeLineWriterFake(ResumeWorld.scripted(listOf(KOTLIN_FACT) to "Built billing in Kotlin"))

            useCaseOf(world, writer).rewrite(RewriteResumeLineByInstructionRequest(ADA, LINE, INSTRUCTION)) shouldBe
                Failed.Frozen()
            writer.rewritingRequests.size shouldBe 0
            committedCount(world) shouldBe 0
        }

        "writes nothing when the resume is gone while the model is asked" {
            val world = worldWithLine()
            val writer = object : ResumeLineWriter {
                override suspend fun writeLines(request: ResumeWritingRequest): ResumeWritingOutcome =
                    ResumeWritingOutcome.Unavailable()

                override suspend fun rewriteLine(request: ResumeRewritingRequest): ResumeWritingOutcome {
                    world.resumes.eraseOf(ADA)
                    return ResumeWorld.scripted(listOf(KOTLIN_FACT) to "Built billing in Kotlin")
                }
            }

            useCaseOf(world, writer).rewrite(RewriteResumeLineByInstructionRequest(ADA, LINE, INSTRUCTION)) shouldBe
                Failed.UnknownLine()
            committedCount(world) shouldBe 0
        }
    }) {
    private companion object {
        fun worldWithLine(frozen: Boolean = false): ResumeWorld {
            val world = ResumeWorld()
            val line = ResumeLine(LINE, LINE_TEXT, listOf(KOTLIN_FACT), ResumeLineWritingStyle.Templated)
            val section = ResumeSection(
                SECTION,
                NEW_WORKPLACE,
                "Senior Developer, Globex",
                "Mar 2021 – Jun 2023",
                listOf(line),
            )
            val content = ResumeContent("Senior Developer", emptyList(), listOf(section))
            val resume = Resume.built(ResumeKey(RESUME_ID, ADA, VACANCY), content, NOW)
            world.resumes.save(resume.takeIf { !frozen } ?: resume.frozen(NOW))
            return world
        }

        fun useCaseOf(
            world: ResumeWorld,
            writer: ResumeLineWriter,
        ): RewriteResumeLineByInstructionUseCase.RewriteResumeLineByInstruction =
            RewriteResumeLineByInstructionUseCase.RewriteResumeLineByInstruction(
                world.resumes,
                world.experience,
                writer,
                SkillCatalogFake(),
                world.transactions,
            )

        fun mentorFact(): ExperienceFactView = ExperienceFactView(
            MENTOR_FACT,
            NEW_WORKPLACE,
            "result",
            "Ran Mentoring sessions for juniors",
            listOf("ran mentoring sessions for juniors"),
            emptyList(),
            emptyList(),
            emptyList(),
            NOW,
        )

        fun storedLine(world: ResumeWorld): ResumeLine {
            val resume = checkNotNull(world.resumes.find(ADA, VACANCY)) { "The resume was saved in the test." }
            return ResumeStateReader().stateOf(resume).sections.flatMap { it.lines }.single { it.id == LINE }
        }

        fun committedCount(world: ResumeWorld): Int =
            world.transactions.endings.count { it == TransactionRunnerFake.Ending.Committed }
    }
}
