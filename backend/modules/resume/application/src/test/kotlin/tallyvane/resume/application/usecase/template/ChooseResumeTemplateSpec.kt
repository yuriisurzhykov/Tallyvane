package tallyvane.resume.application.usecase.template

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import tallyvane.platform.kernel.TransactionRunnerFake
import tallyvane.resume.application.flow.ResumeStateReader
import tallyvane.resume.application.usecase.ResumeWorld
import tallyvane.resume.application.usecase.ResumeWorld.Companion.ADA
import tallyvane.resume.application.usecase.ResumeWorld.Companion.EVE
import tallyvane.resume.application.usecase.ResumeWorld.Companion.NOW
import tallyvane.resume.application.usecase.ResumeWorld.Companion.VACANCY
import tallyvane.resume.application.usecase.template.ChooseResumeTemplateOutcome.Chosen
import tallyvane.resume.application.usecase.template.ChooseResumeTemplateOutcome.Failed
import tallyvane.resume.domain.resume.Resume
import tallyvane.resume.domain.resume.ResumeContent
import tallyvane.resume.domain.resume.ResumeKey
import tallyvane.resume.domain.resume.ResumeTemplate
import kotlin.uuid.Uuid

private val RESUME_ID: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000e0")

class ChooseResumeTemplateSpec : StringSpec() {
    init {
        "saves the template the person chose for the resume" {
            val world = worldWithResume()

            useCaseOf(world).choose(ChooseResumeTemplateRequest(ADA, VACANCY, "compact")) shouldBe
                Chosen(ResumeTemplate.Compact)
            templateOf(world, ADA) shouldBe ResumeTemplate.Compact
            committedCount(world) shouldBe 1
        }

        "refuses a template that no template has and keeps the one there was" {
            val world = worldWithResume()

            useCaseOf(world).choose(ChooseResumeTemplateRequest(ADA, VACANCY, "neon")) shouldBe
                Failed.UnknownTemplate()
            templateOf(world, ADA) shouldBe ResumeTemplate.Plain
            committedCount(world) shouldBe 0
        }

        "says there is no resume yet when none was built for the vacancy" {
            val world = ResumeWorld()

            useCaseOf(world).choose(ChooseResumeTemplateRequest(ADA, VACANCY, "accent")) shouldBe
                Failed.NotBuiltYet()
            committedCount(world) shouldBe 0
        }

        "refuses a frozen resume and keeps its template" {
            val world = ResumeWorld()
            world.resumes.save(built().frozen(NOW))

            useCaseOf(world).choose(ChooseResumeTemplateRequest(ADA, VACANCY, "accent")) shouldBe Failed.Frozen()
            templateOf(world, ADA) shouldBe ResumeTemplate.Plain
            committedCount(world) shouldBe 0
        }

        "treats another account's resume as not built yet and does not change it" {
            val world = worldWithResume()

            useCaseOf(world).choose(ChooseResumeTemplateRequest(EVE, VACANCY, "accent")) shouldBe
                Failed.NotBuiltYet()
            templateOf(world, ADA) shouldBe ResumeTemplate.Plain
        }
    }

    private fun worldWithResume(): ResumeWorld {
        val world = ResumeWorld()
        world.resumes.save(built())
        return world
    }

    private fun built(): Resume {
        val content = ResumeContent("Senior Developer", emptyList(), emptyList())
        return Resume.built(ResumeKey(RESUME_ID, ADA, VACANCY), content, NOW)
    }

    private fun useCaseOf(world: ResumeWorld): ChooseResumeTemplateUseCase.ChooseResumeTemplate =
        ChooseResumeTemplateUseCase.ChooseResumeTemplate(world.resumes, world.transactions)

    private fun templateOf(world: ResumeWorld, account: Uuid): ResumeTemplate {
        val resume = checkNotNull(world.resumes.find(account, VACANCY)) { "The resume was saved in the test." }
        return ResumeStateReader().stateOf(resume).template
    }

    private fun committedCount(world: ResumeWorld): Int =
        world.transactions.endings.count { it == TransactionRunnerFake.Ending.Committed }
}
