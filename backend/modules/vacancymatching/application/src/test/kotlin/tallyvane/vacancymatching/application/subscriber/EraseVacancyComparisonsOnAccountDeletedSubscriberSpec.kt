package tallyvane.vacancymatching.application.subscriber

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.shouldBe
import tallyvane.identity.contract.AccountDeleted
import tallyvane.identity.contract.AccountId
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

private fun comparisonOf(account: Uuid): VacancyExperienceComparison = VacancyExperienceComparison.compared(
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
    ComparisonStamp(1L, AT, emptySet()),
)

class EraseVacancyComparisonsOnAccountDeletedSubscriberSpec :
    StringSpec({
        "erases the comparisons of the deleted account and nothing of another account" {
            val comparisons = VacancyExperienceComparisonRepositoryFake()
            comparisons.save(comparisonOf(ADA))
            comparisons.save(comparisonOf(EVE))

            EraseVacancyComparisonsOnAccountDeletedSubscriber(comparisons).on(AccountDeleted(AccountId(ADA), AT))

            comparisons.ofAccount(ADA).shouldBeEmpty()
            comparisons.find(EVE, VACANCY) shouldBe comparisonOf(EVE)
        }

        "answers the account deletion event" {
            EraseVacancyComparisonsOnAccountDeletedSubscriber(VacancyExperienceComparisonRepositoryFake())
                .eventType shouldBe AccountDeleted::class
        }
    })
