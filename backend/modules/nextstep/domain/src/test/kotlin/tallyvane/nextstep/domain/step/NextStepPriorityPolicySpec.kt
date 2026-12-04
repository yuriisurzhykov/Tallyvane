package tallyvane.nextstep.domain.step

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant
import kotlin.uuid.Uuid

private val EARLY_APPLICATION_ID: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000b1")
private val LATE_APPLICATION_ID: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000b2")
private val OLDER_VACANCY_ID: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000c1")
private val NEWER_VACANCY_ID: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000c2")
private val AT_FIFTEEN: Instant = Instant.parse("2026-12-04T13:00:00Z")
private val AT_SIXTEEN: Instant = Instant.parse("2026-12-04T14:00:00Z")
private val COMPARED_MORNING: Instant = Instant.parse("2026-12-03T08:00:00Z")
private val COMPARED_EVENING: Instant = Instant.parse("2026-12-04T08:00:00Z")
private val BEFORE_INTERVIEWS: Instant = Instant.parse("2026-12-04T12:00:00Z")

private fun candidates(
    hasExperience: Boolean = true,
    hasApplications: Boolean = true,
    interviews: List<HomeScreenNextStep.InterviewToday> = emptyList(),
    questions: List<VacancyWithOpenQuestions> = emptyList(),
) = NextStepCandidates(hasExperience, hasApplications, interviews, questions)

class NextStepPriorityPolicySpec :
    StringSpec(
        {
            "shows the first visit when there is no experience and no application" {
                val step = NextStepPriorityPolicy().choose(
                    candidates(hasExperience = false, hasApplications = false),
                    BEFORE_INTERVIEWS,
                )

                step shouldBe HomeScreenNextStep.FirstVisit()
            }

            "shows an interview of today even when the person has no experience yet" {
                val interview = HomeScreenNextStep.InterviewToday(EARLY_APPLICATION_ID, "Acme", AT_FIFTEEN)

                val step = NextStepPriorityPolicy().choose(
                    candidates(hasExperience = false, interviews = listOf(interview)),
                    BEFORE_INTERVIEWS,
                )

                step shouldBe interview
            }

            "shows the earliest interview of today" {
                val later = HomeScreenNextStep.InterviewToday(LATE_APPLICATION_ID, null, AT_SIXTEEN)
                val earlier = HomeScreenNextStep.InterviewToday(EARLY_APPLICATION_ID, "Acme", AT_FIFTEEN)

                val step = NextStepPriorityPolicy().choose(
                    candidates(interviews = listOf(later, earlier)),
                    BEFORE_INTERVIEWS,
                )

                step shouldBe earlier
            }

            "shows an interview ahead of open questions" {
                val interview = HomeScreenNextStep.InterviewToday(EARLY_APPLICATION_ID, "Acme", AT_FIFTEEN)
                val questions = VacancyWithOpenQuestions(NEWER_VACANCY_ID, "Beta", 2, COMPARED_EVENING)

                val step = NextStepPriorityPolicy().choose(
                    candidates(interviews = listOf(interview), questions = listOf(questions)),
                    BEFORE_INTERVIEWS,
                )

                step shouldBe interview
            }

            "shows an interview 59 minutes after it started" {
                val interview = HomeScreenNextStep.InterviewToday(EARLY_APPLICATION_ID, "Acme", AT_FIFTEEN)

                val step = NextStepPriorityPolicy().choose(
                    candidates(interviews = listOf(interview)),
                    AT_FIFTEEN + 59.minutes,
                )

                step shouldBe interview
            }

            "still shows an interview exactly one hour after it started" {
                val interview = HomeScreenNextStep.InterviewToday(EARLY_APPLICATION_ID, "Acme", AT_FIFTEEN)

                val step = NextStepPriorityPolicy().choose(
                    candidates(interviews = listOf(interview)),
                    AT_FIFTEEN + 60.minutes,
                )

                step shouldBe interview
            }

            "stops showing an interview 61 minutes after it started" {
                val interview = HomeScreenNextStep.InterviewToday(EARLY_APPLICATION_ID, "Acme", AT_FIFTEEN)

                val step = NextStepPriorityPolicy().choose(
                    candidates(interviews = listOf(interview)),
                    AT_FIFTEEN + 61.minutes,
                )

                step shouldBe HomeScreenNextStep.NothingUrgent()
            }

            "shows open questions once an interview is no longer shown" {
                val interview = HomeScreenNextStep.InterviewToday(EARLY_APPLICATION_ID, "Acme", AT_FIFTEEN)
                val questions = VacancyWithOpenQuestions(NEWER_VACANCY_ID, "Beta", 2, COMPARED_EVENING)

                val step = NextStepPriorityPolicy().choose(
                    candidates(interviews = listOf(interview), questions = listOf(questions)),
                    AT_FIFTEEN + 61.minutes,
                )

                step.shouldBeInstanceOf<HomeScreenNextStep.OpenVacancyQuestions>()
                step.vacancyId shouldBe NEWER_VACANCY_ID
            }

            "shows the vacancy with open questions that was compared most recently" {
                val older = VacancyWithOpenQuestions(OLDER_VACANCY_ID, null, 1, COMPARED_MORNING)
                val newer = VacancyWithOpenQuestions(NEWER_VACANCY_ID, "Beta", 3, COMPARED_EVENING)

                val step = NextStepPriorityPolicy().choose(
                    candidates(questions = listOf(older, newer)),
                    BEFORE_INTERVIEWS,
                )

                step.shouldBeInstanceOf<HomeScreenNextStep.OpenVacancyQuestions>()
                step.vacancyId shouldBe NEWER_VACANCY_ID
                step.company shouldBe "Beta"
                step.questionCount shouldBe 3
            }

            "shows nothing urgent when there is no interview and no open question" {
                val step = NextStepPriorityPolicy().choose(candidates(), BEFORE_INTERVIEWS)

                step shouldBe HomeScreenNextStep.NothingUrgent()
            }
        },
    )
