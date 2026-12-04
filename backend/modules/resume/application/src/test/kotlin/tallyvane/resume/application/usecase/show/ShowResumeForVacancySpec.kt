package tallyvane.resume.application.usecase.show

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import tallyvane.platform.kernel.TransactionRunnerFake
import tallyvane.resume.application.model.screen.ResumeLineSourceView
import tallyvane.resume.application.model.writing.ResumeWritingOutcome
import tallyvane.resume.application.usecase.ResumeWorld
import tallyvane.resume.application.usecase.ResumeWorld.Companion.ADA
import tallyvane.resume.application.usecase.ResumeWorld.Companion.EVE
import tallyvane.resume.application.usecase.ResumeWorld.Companion.KOTLIN_FACT
import tallyvane.resume.application.usecase.ResumeWorld.Companion.KOTLIN_QUOTE
import tallyvane.resume.application.usecase.ResumeWorld.Companion.NOW
import tallyvane.resume.application.usecase.ResumeWorld.Companion.VACANCY
import tallyvane.resume.application.usecase.ResumeWorld.Companion.scripted
import tallyvane.resume.application.usecase.build.BuildResumeForVacancyRequest
import tallyvane.resume.domain.resume.Resume
import tallyvane.resume.domain.resume.ResumeContent
import tallyvane.resume.domain.resume.ResumeKey
import kotlin.time.Instant
import kotlin.uuid.Uuid

private val RESUME_ID: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000e0")
private val REQUEST = ShowResumeForVacancyRequest(ADA, VACANCY)
private val NOTHING_WRITTEN = ResumeWritingOutcome.Written(emptyList())

private suspend fun shownOf(world: ResumeWorld) =
    world.showUseCase().show(REQUEST).shouldBeInstanceOf<ShowResumeForVacancyOutcome.Shown>().screen

class ShowResumeForVacancySpec :
    StringSpec({
        fun committedCount(world: ResumeWorld): Int =
            world.transactions.endings.count { it == TransactionRunnerFake.Ending.Committed }

        "shows the built resume with the quote and the moment of the fact behind each line" {
            val world = ResumeWorld()
            world.buildUseCase(scripted(listOf(KOTLIN_FACT) to "Built the billing service in Kotlin"))
                .build(BuildResumeForVacancyRequest(ADA, VACANCY))

            val screen = shownOf(world)

            screen.headline shouldBe "Senior Developer"
            screen.frozen shouldBe false
            screen.sections.first().lines.first().sources shouldBe
                listOf(ResumeLineSourceView(KOTLIN_QUOTE, Instant.parse("2021-06-01T00:00:00Z")))
        }

        "says the resume is not built yet when none was built" {
            val world = ResumeWorld()

            world.showUseCase().show(REQUEST) shouldBe ShowResumeForVacancyOutcome.Failed.NotBuiltYet()
        }

        "treats another account's resume as not built yet" {
            val world = ResumeWorld()
            world.buildUseCase(NOTHING_WRITTEN).build(BuildResumeForVacancyRequest(ADA, VACANCY))

            world.showUseCase().show(ShowResumeForVacancyRequest(EVE, VACANCY)) shouldBe
                ShowResumeForVacancyOutcome.Failed.NotBuiltYet()
        }

        "shows a frozen resume as frozen" {
            val world = ResumeWorld()
            world.resumes.save(
                Resume.built(ResumeKey(RESUME_ID, ADA, VACANCY), ResumeContent("Kept", emptyList(), emptyList()), NOW)
                    .frozen(NOW),
            )

            val screen = shownOf(world)

            screen.frozen shouldBe true
            screen.headline shouldBe "Kept"
        }

        "only reads: it commits nothing" {
            val world = ResumeWorld()
            world.buildUseCase(NOTHING_WRITTEN).build(BuildResumeForVacancyRequest(ADA, VACANCY))
            val commits = committedCount(world)

            world.showUseCase().show(REQUEST)

            committedCount(world) shouldBe commits
        }
    })
