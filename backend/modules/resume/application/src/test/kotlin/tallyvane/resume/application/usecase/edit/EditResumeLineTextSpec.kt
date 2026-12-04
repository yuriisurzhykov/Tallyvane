package tallyvane.resume.application.usecase.edit

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import tallyvane.catalog.contract.SkillCatalogFake
import tallyvane.experience.contract.model.ExperienceFactView
import tallyvane.platform.kernel.TransactionRunnerFake
import tallyvane.resume.application.flow.ResumeStateReader
import tallyvane.resume.application.usecase.ResumeWorld
import tallyvane.resume.application.usecase.ResumeWorld.Companion.ADA
import tallyvane.resume.application.usecase.ResumeWorld.Companion.EVE
import tallyvane.resume.application.usecase.ResumeWorld.Companion.KOTLIN_FACT
import tallyvane.resume.application.usecase.ResumeWorld.Companion.NEW_WORKPLACE
import tallyvane.resume.application.usecase.ResumeWorld.Companion.NOW
import tallyvane.resume.application.usecase.ResumeWorld.Companion.VACANCY
import tallyvane.resume.application.usecase.edit.EditResumeLineTextOutcome.Failed
import tallyvane.resume.application.usecase.edit.EditResumeLineTextOutcome.NeedsConfirmation
import tallyvane.resume.application.usecase.edit.EditResumeLineTextOutcome.Saved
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
private val SCALE_FACT: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000f8")
private const val LINE_TEXT = "Built the billing service in Kotlin"

class EditResumeLineTextSpec :
    StringSpec({
        "saves a text the facts back and keeps the facts the line had" {
            val world = worldWithLine()

            val outcome = useCaseOf(world).edit(EditResumeLineTextRequest(ADA, LINE, "Built billing in Kotlin"))

            outcome.shouldBeInstanceOf<Saved>().line.text shouldBe "Built billing in Kotlin"
            storedLine(world).style shouldBe ResumeLineWritingStyle.EditedByPerson
            storedLine(world).factIds shouldBe listOf(KOTLIN_FACT)
            committedCount(world) shouldBe 1
        }

        "adds the fact that backs a number the line did not cite and saves once" {
            val world = worldWithLine()
            world.keepFacts(ResumeWorld.facts() + scaleFact())

            val outcome = useCaseOf(world).edit(EditResumeLineTextRequest(ADA, LINE, "Scaled the queue to 40 workers"))

            outcome.shouldBeInstanceOf<Saved>()
            storedLine(world).factIds shouldBe listOf(KOTLIN_FACT, SCALE_FACT)
            committedCount(world) shouldBe 1
        }

        "asks to confirm a number no fact gives and saves nothing" {
            val world = worldWithLine()

            val outcome = useCaseOf(world).edit(EditResumeLineTextRequest(ADA, LINE, "Scaled the queue to 45 workers"))

            outcome shouldBe NeedsConfirmation(listOf("45"))
            storedLine(world).text shouldBe LINE_TEXT
            committedCount(world) shouldBe 0
        }

        "asks to confirm a known name no fact gives and saves nothing" {
            val world = worldWithLine()

            val outcome = useCaseOf(world).edit(
                EditResumeLineTextRequest(ADA, LINE, "Designed the Architecture of the billing service"),
            )

            outcome shouldBe NeedsConfirmation(listOf("Architecture"))
            storedLine(world).text shouldBe LINE_TEXT
            committedCount(world) shouldBe 0
        }

        "refuses blank text and saves nothing" {
            val world = worldWithLine()

            useCaseOf(world).edit(EditResumeLineTextRequest(ADA, LINE, "   ")) shouldBe Failed.EmptyText()
            committedCount(world) shouldBe 0
        }

        "refuses text longer than a line and saves nothing" {
            val world = worldWithLine()

            useCaseOf(world).edit(EditResumeLineTextRequest(ADA, LINE, "x".repeat(251))) shouldBe
                Failed.TooLongText()
            committedCount(world) shouldBe 0
        }

        "answers another account's line as not found and changes nothing of it" {
            val world = worldWithLine()

            useCaseOf(world).edit(EditResumeLineTextRequest(EVE, LINE, "Built billing in Kotlin")) shouldBe
                Failed.UnknownLine()
            storedLine(world).text shouldBe LINE_TEXT
            committedCount(world) shouldBe 0
        }

        "refuses a frozen resume and changes nothing" {
            val world = worldWithLine(frozen = true)

            useCaseOf(world).edit(EditResumeLineTextRequest(ADA, LINE, "Built billing in Kotlin")) shouldBe
                Failed.Frozen()
            storedLine(world).text shouldBe LINE_TEXT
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

        fun useCaseOf(world: ResumeWorld): EditResumeLineTextUseCase.EditResumeLineText =
            EditResumeLineTextUseCase.EditResumeLineText(
                world.resumes,
                world.experience,
                SkillCatalogFake(),
                world.transactions,
            )

        fun scaleFact(): ExperienceFactView = ExperienceFactView(
            SCALE_FACT,
            NEW_WORKPLACE,
            "result",
            "Scaled the queue to 40 workers",
            listOf("scaled the queue to 40 workers"),
            emptyList(),
            listOf(40.0),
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
