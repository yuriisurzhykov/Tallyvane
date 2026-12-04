package tallyvane.nextstep.application.flow

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import tallyvane.experience.contract.model.ExperienceFactView
import tallyvane.experience.contract.model.WorkExperienceView
import tallyvane.jobapplications.contract.model.JobApplicationView
import tallyvane.nextstep.application.query.JobApplicationQueryFake
import tallyvane.nextstep.application.query.VacancyComparisonQueryFake
import tallyvane.nextstep.application.query.WorkExperienceQueryFake
import tallyvane.nextstep.domain.step.HomeScreenNextStep
import tallyvane.vacancymatching.contract.model.VacancyComparisonSummaryView
import java.time.ZoneId
import java.time.ZoneOffset
import kotlin.time.Instant
import kotlin.uuid.Uuid

private val ADA: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000a1")
private val APPLICATION: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000b1")
private val VACANCY: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000c1")
private val OTHER_VACANCY: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000c2")
private val FACT: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000d1")
private val NOW: Instant = Instant.parse("2026-12-04T08:00:00Z")
private val NOON: Instant = Instant.parse("2026-12-04T12:00:00Z")
private val LATE_IN_UTC: Instant = Instant.parse("2026-12-04T23:30:00Z")
private val KYIV: ZoneId = ZoneId.of("Europe/Kyiv")

/**
 * The steps the rules choose from what a person has done, and the reminder steps of the same person.
 */
class NextStepFlowSpec : StringSpec() {
    private var experience = WorkExperienceQueryFake()
    private var applications = JobApplicationQueryFake()
    private var comparisons = VacancyComparisonQueryFake()
    private var flow = NextStepFlow(experience, applications, comparisons)

    init {
        beforeTest {
            experience = WorkExperienceQueryFake()
            applications = JobApplicationQueryFake()
            comparisons = VacancyComparisonQueryFake()
            flow = NextStepFlow(experience, applications, comparisons)
        }

        "offers an interview of today before open questions" {
            experience.keep(ADA, EXPERIENCE)
            applications.keep(ADA, listOf(application(VACANCY, NOON, "interview")))
            comparisons.keep(ADA, listOf(questions(2)))
            flow.currentStepOf(ADA, NOW, ZoneOffset.UTC).shouldBeInstanceOf<HomeScreenNextStep.InterviewToday>()
        }

        "counts an interview by the day in the zone of the person" {
            experience.keep(ADA, EXPERIENCE)
            applications.keep(ADA, listOf(application(VACANCY, LATE_IN_UTC, "interview")))
            flow.currentStepOf(ADA, NOW, KYIV).shouldBeInstanceOf<HomeScreenNextStep.NothingUrgent>()
        }

        "welcomes a person who has neither experience nor applications" {
            flow.currentStepOf(ADA, NOW, ZoneOffset.UTC).shouldBeInstanceOf<HomeScreenNextStep.FirstVisit>()
        }

        "leaves out the questions of a sent vacancy from the reminder steps" {
            experience.keep(ADA, EXPERIENCE)
            applications.keep(ADA, listOf(application(VACANCY, null, "sent")))
            comparisons.keep(ADA, listOf(questions(2)))
            flow.currentStepOf(ADA, NOW, ZoneOffset.UTC).shouldBeInstanceOf<HomeScreenNextStep.OpenVacancyQuestions>()
            flow.reminderStepsOf(ADA, NOW, ZoneOffset.UTC) shouldBe emptyList()
        }

        "keeps the interview and the question of a not sent vacancy apart as reminder steps" {
            experience.keep(ADA, EXPERIENCE)
            applications.keep(
                ADA,
                listOf(application(OTHER_VACANCY, NOON, "interview"), application(VACANCY, null, "not_sent")),
            )
            comparisons.keep(ADA, listOf(questions(2)))
            flow.reminderStepsOf(ADA, NOW, ZoneOffset.UTC).size shouldBe 2
        }
    }

    private fun application(vacancy: Uuid, interviewAt: Instant?, status: String): JobApplicationView =
        JobApplicationView(APPLICATION, vacancy, "Acme", "Engineer", status, status, interviewAt, null, NOW)

    private fun questions(openQuestions: Int): VacancyComparisonSummaryView =
        VacancyComparisonSummaryView(VACANCY, openQuestions, NOW)

    private companion object {
        val EXPERIENCE = WorkExperienceView(
            emptyList(),
            listOf(
                ExperienceFactView(
                    FACT,
                    null,
                    "work",
                    "built APIs",
                    emptyList(),
                    emptyList(),
                    emptyList(),
                    emptyList(),
                    NOW,
                ),
            ),
            emptyList(),
            1L,
        )
    }
}
