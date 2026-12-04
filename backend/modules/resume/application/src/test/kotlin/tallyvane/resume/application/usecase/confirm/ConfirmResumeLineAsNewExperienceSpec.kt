package tallyvane.resume.application.usecase.confirm

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import tallyvane.experience.contract.model.ExperienceFactView
import tallyvane.platform.kernel.TransactionRunnerFake
import tallyvane.resume.application.command.WorkExperienceRecordingCommandFake
import tallyvane.resume.application.flow.ResumeStateReader
import tallyvane.resume.application.usecase.ResumeWorld
import tallyvane.resume.application.usecase.ResumeWorld.Companion.ADA
import tallyvane.resume.application.usecase.ResumeWorld.Companion.EVE
import tallyvane.resume.application.usecase.ResumeWorld.Companion.KOTLIN_FACT
import tallyvane.resume.application.usecase.ResumeWorld.Companion.NEW_WORKPLACE
import tallyvane.resume.application.usecase.ResumeWorld.Companion.NOW
import tallyvane.resume.application.usecase.ResumeWorld.Companion.VACANCY
import tallyvane.resume.application.usecase.confirm.ConfirmResumeLineAsNewExperienceOutcome.Failed
import tallyvane.resume.application.usecase.confirm.ConfirmResumeLineAsNewExperienceOutcome.Saved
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
private val NEW_FACT: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000f7")
private const val LINE_TEXT = "Built the billing service in Kotlin"
private const val NEW_TEXT = "Ran the payments pipeline in Kotlin"

class ConfirmResumeLineAsNewExperienceSpec : StringSpec() {
    init {
        "keeps the words as new experience and saves the line with the facts they gave" {
            val world = worldWithLine()
            val command = commandOf(world, listOf(newFact()), "heard")

            val request = ConfirmResumeLineAsNewExperienceRequest(ADA, LINE, NEW_TEXT)
            val outcome = useCaseOf(world, command).confirm(request)

            outcome.shouldBeInstanceOf<Saved>().line.text shouldBe NEW_TEXT
            storedLine(world).text shouldBe NEW_TEXT
            storedLine(world).style shouldBe ResumeLineWritingStyle.EditedByPerson
            storedLine(world).factIds shouldBe listOf(KOTLIN_FACT, NEW_FACT)
            command.keptCount shouldBe 1
            committedCount(world) shouldBe 1
        }

        "answers another account's line as not found and reads nothing of it" {
            val world = worldWithLine()
            val command = commandOf(world, listOf(newFact()), "heard")

            useCaseOf(world, command).confirm(ConfirmResumeLineAsNewExperienceRequest(EVE, LINE, NEW_TEXT)) shouldBe
                Failed.UnknownLine()
            command.askedCount shouldBe 0
            command.keptCount shouldBe 0
        }

        "refuses a frozen resume and writes nothing" {
            val world = worldWithLine(frozen = true)
            val command = commandOf(world, listOf(newFact()), "heard")

            useCaseOf(world, command).confirm(ConfirmResumeLineAsNewExperienceRequest(ADA, LINE, NEW_TEXT)) shouldBe
                Failed.Frozen()
            command.askedCount shouldBe 0
            committedCount(world) shouldBe 0
        }

        "says nothing new was found and keeps nothing when the words hold no fact" {
            val world = worldWithLine()
            val command = commandOf(world, emptyList(), "heard")

            useCaseOf(world, command).confirm(ConfirmResumeLineAsNewExperienceRequest(ADA, LINE, NEW_TEXT)) shouldBe
                Failed.NothingToRecord()
            command.keptCount shouldBe 0
            storedLine(world).text shouldBe LINE_TEXT
        }

        "keeps the words as not yet read when the model is unavailable and leaves the line as it was" {
            val world = worldWithLine()
            val command = commandOf(world, emptyList(), "unavailable")

            useCaseOf(world, command).confirm(ConfirmResumeLineAsNewExperienceRequest(ADA, LINE, NEW_TEXT)) shouldBe
                Failed.ModelUnavailable()
            command.keptCount shouldBe 1
            storedLine(world).text shouldBe LINE_TEXT
            committedCount(world) shouldBe 1
        }

        "keeps the words as not yet read when today's budget is spent and leaves the line as it was" {
            val world = worldWithLine()
            val command = commandOf(world, emptyList(), "over_budget")

            useCaseOf(world, command).confirm(ConfirmResumeLineAsNewExperienceRequest(ADA, LINE, NEW_TEXT)) shouldBe
                Failed.BudgetSpent()
            command.keptCount shouldBe 1
            storedLine(world).text shouldBe LINE_TEXT
        }

        "refuses blank text before anything is asked" {
            val world = worldWithLine()
            val command = commandOf(world, listOf(newFact()), "heard")

            useCaseOf(world, command).confirm(ConfirmResumeLineAsNewExperienceRequest(ADA, LINE, "   ")) shouldBe
                Failed.EmptyText()
            command.askedCount shouldBe 0
        }

        "refuses text longer than a line before anything is asked" {
            val world = worldWithLine()
            val command = commandOf(world, listOf(newFact()), "heard")

            val request = ConfirmResumeLineAsNewExperienceRequest(ADA, LINE, "x".repeat(251))

            useCaseOf(world, command).confirm(request) shouldBe Failed.TooLongText()
            command.askedCount shouldBe 0
        }

        "writes nothing when the resume is gone while the model is asked" {
            val world = worldWithLine()
            val command = WorkExperienceRecordingCommandFake(world.experience, listOf(newFact()), "heard") {
                world.resumes.eraseOf(ADA)
            }

            useCaseOf(world, command).confirm(ConfirmResumeLineAsNewExperienceRequest(ADA, LINE, NEW_TEXT)) shouldBe
                Failed.UnknownLine()
            command.keptCount shouldBe 0
            committedCount(world) shouldBe 0
        }
    }

    private fun worldWithLine(frozen: Boolean = false): ResumeWorld {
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
        world.resumes.save(if (frozen) resume.frozen(NOW) else resume)
        return world
    }

    private fun commandOf(
        world: ResumeWorld,
        facts: List<ExperienceFactView>,
        status: String,
    ): WorkExperienceRecordingCommandFake = WorkExperienceRecordingCommandFake(world.experience, facts, status)

    private fun useCaseOf(
        world: ResumeWorld,
        command: WorkExperienceRecordingCommandFake,
    ): ConfirmResumeLineAsNewExperienceUseCase.ConfirmResumeLineAsNewExperience =
        ConfirmResumeLineAsNewExperienceUseCase.ConfirmResumeLineAsNewExperience(
            world.resumes,
            world.experience,
            command,
            world.transactions,
        )

    private fun newFact() = ResumeWorld.fact(NEW_FACT, NEW_WORKPLACE, NEW_TEXT, "2023-02")

    private fun storedLine(world: ResumeWorld): ResumeLine {
        val resume = checkNotNull(world.resumes.find(ADA, VACANCY)) { "The resume was saved in the test." }
        return ResumeStateReader().stateOf(resume).sections.flatMap { it.lines }.single { it.id == LINE }
    }

    private fun committedCount(world: ResumeWorld): Int =
        world.transactions.endings.count { it == TransactionRunnerFake.Ending.Committed }
}
