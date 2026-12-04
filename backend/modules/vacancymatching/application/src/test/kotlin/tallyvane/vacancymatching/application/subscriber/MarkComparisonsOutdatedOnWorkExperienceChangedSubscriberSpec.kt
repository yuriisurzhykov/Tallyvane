package tallyvane.vacancymatching.application.subscriber

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import tallyvane.experience.contract.event.WorkExperienceChangedEvent
import tallyvane.vacancymatching.application.port.storage.VacancyExperienceComparisonRepositoryFake
import tallyvane.vacancymatching.domain.comparison.ComparisonKey
import tallyvane.vacancymatching.domain.comparison.ComparisonStamp
import tallyvane.vacancymatching.domain.comparison.VacancyExperienceComparison
import tallyvane.vacancymatching.domain.coverage.RequirementCoverage
import tallyvane.vacancymatching.domain.coverage.RequirementCoverageLevel
import tallyvane.vacancymatching.domain.coverage.RequirementCoveragePriority
import kotlin.time.Instant
import kotlin.uuid.Uuid

private val ADA: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000a1")
private val EVE: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000a2")
private val VACANCY: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000b1")
private val REQUIREMENT: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000c1")
private val AT: Instant = Instant.parse("2026-12-03T09:00:00Z")

private fun comparisonOf(account: Uuid, revision: Long): VacancyExperienceComparison =
    VacancyExperienceComparison.compared(
        ComparisonKey(account, VACANCY),
        listOf(
            RequirementCoverage(
                REQUIREMENT,
                RequirementCoveragePriority.Required,
                RequirementCoverageLevel.Missing,
                emptyList(),
                null,
                false,
            ),
        ),
        ComparisonStamp(revision, AT, emptySet()),
    )

class MarkComparisonsOutdatedOnWorkExperienceChangedSubscriberSpec :
    StringSpec({
        "marks outdated the account's comparisons made at an older revision, and nothing of another account" {
            val comparisons = VacancyExperienceComparisonRepositoryFake()
            comparisons.save(comparisonOf(ADA, 1L))
            comparisons.save(comparisonOf(EVE, 1L))

            MarkComparisonsOutdatedOnWorkExperienceChangedSubscriber(comparisons)
                .on(WorkExperienceChangedEvent(ADA, 2L, AT))

            comparisons.find(ADA, VACANCY) shouldBe comparisonOf(ADA, 1L).markedOutdated()
            comparisons.find(EVE, VACANCY) shouldBe comparisonOf(EVE, 1L)
        }

        "leaves a comparison made at the revision that changed alone" {
            val comparisons = VacancyExperienceComparisonRepositoryFake()
            comparisons.save(comparisonOf(ADA, 2L))

            MarkComparisonsOutdatedOnWorkExperienceChangedSubscriber(comparisons)
                .on(WorkExperienceChangedEvent(ADA, 2L, AT))

            comparisons.find(ADA, VACANCY) shouldBe comparisonOf(ADA, 2L)
        }

        "answers the work experience change event" {
            MarkComparisonsOutdatedOnWorkExperienceChangedSubscriber(VacancyExperienceComparisonRepositoryFake())
                .eventType shouldBe WorkExperienceChangedEvent::class
        }
    })
