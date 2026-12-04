package tallyvane.jobapplications.application.usecase

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import tallyvane.jobapplications.application.JobApplicationRepositoryFake
import tallyvane.jobapplications.application.usecase.list.ListJobApplicationsByActionGroupOutcome
import tallyvane.jobapplications.application.usecase.list.ListJobApplicationsByActionGroupRequest
import tallyvane.jobapplications.application.usecase.list.ListJobApplicationsByActionGroupUseCase
import tallyvane.jobapplications.domain.grouping.JobApplicationActionGroup
import tallyvane.jobapplications.domain.grouping.JobApplicationGroupingPolicy
import tallyvane.jobapplications.domain.tracking.JobApplication
import tallyvane.jobapplications.domain.tracking.JobApplicationChange
import tallyvane.jobapplications.domain.tracking.JobApplicationIdentity
import tallyvane.jobapplications.domain.tracking.JobApplicationStatus
import tallyvane.jobapplications.domain.tracking.SilentEmployerPolicy
import tallyvane.platform.kernel.ClockFake
import tallyvane.platform.kernel.TransactionRunnerFake
import kotlin.time.Duration.Companion.days
import kotlin.time.Instant
import kotlin.uuid.Uuid

private val ADA: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000a1")
private val GRACE: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000a2")
private val VACANCY: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000b1")
private val NOW: Instant = Instant.parse("2026-12-20T09:00:00Z")
private val OLD: Instant = Instant.parse("2026-12-01T09:00:00Z")

private fun application(
    number: Int,
    at: Instant,
    status: JobApplicationStatus,
    company: String? = null,
): JobApplication {
    val opened = JobApplication.opened(
        JobApplicationIdentity(Uuid.parse("00000000-0000-7000-8000-00000000000$number"), ADA, VACANCY),
        JobApplicationChange(at, Uuid.parse("00000000-0000-7000-8000-00000000010$number")),
    ).employerKnown(company, null)
    return if (status == JobApplicationStatus.NotSent) {
        opened
    } else {
        opened.movedTo(status, JobApplicationChange(at, Uuid.parse("00000000-0000-7000-8000-00000000020$number")))
    }
}

private suspend fun listing(
    applications: JobApplicationRepositoryFake,
    request: ListJobApplicationsByActionGroupRequest,
    transactions: TransactionRunnerFake = TransactionRunnerFake(),
): ListJobApplicationsByActionGroupOutcome = ListJobApplicationsByActionGroupUseCase.ListJobApplicationsByActionGroup(
    applications,
    transactions,
    ClockFake(NOW),
    SilentEmployerPolicy(),
    JobApplicationGroupingPolicy(),
).list(request)

class ListJobApplicationsByActionGroupSpec :
    StringSpec(
        {
            "a sent application silent for two weeks moves to needs action and the total is kept" {
                val applications = JobApplicationRepositoryFake()
                applications.save(application(1, OLD, JobApplicationStatus.Sent))
                applications.save(application(2, NOW - 1.days, JobApplicationStatus.Sent))

                val listed = listing(applications, ListJobApplicationsByActionGroupRequest(ADA, null, emptyMap()))
                    .shouldBeInstanceOf<ListJobApplicationsByActionGroupOutcome.Listed>().list

                val needs = listed.groups.single { it.group == JobApplicationActionGroup.NeedsAction }
                val awaiting = listed.groups.single { it.group == JobApplicationActionGroup.AwaitingReply }
                needs.total shouldBe 1
                awaiting.total shouldBe 1
                listed.groups.map { it.group } shouldBe JobApplicationActionGroup.entries
            }

            "only the requested number of each group is shown, and the default is five" {
                val applications = JobApplicationRepositoryFake()
                (1..7).forEach { applications.save(application(it, OLD, JobApplicationStatus.Rejected)) }

                val listed = listing(applications, ListJobApplicationsByActionGroupRequest(ADA, null, emptyMap()))
                    .shouldBeInstanceOf<ListJobApplicationsByActionGroupOutcome.Listed>().list
                val two = listing(
                    applications,
                    ListJobApplicationsByActionGroupRequest(ADA, null, mapOf(JobApplicationActionGroup.Closed to 2)),
                ).shouldBeInstanceOf<ListJobApplicationsByActionGroupOutcome.Listed>().list

                listed.groups.single { it.group == JobApplicationActionGroup.Closed }.let {
                    it.total shouldBe 7
                    it.items.size shouldBe 5
                }
                two.groups.single { it.group == JobApplicationActionGroup.Closed }.items.size shouldBe 2
            }

            "another account's applications are not listed, and the listing writes nothing" {
                val applications = JobApplicationRepositoryFake()
                applications.save(application(1, OLD, JobApplicationStatus.Sent))
                val transactions = TransactionRunnerFake()

                val listed = listing(
                    applications,
                    ListJobApplicationsByActionGroupRequest(GRACE, null, emptyMap()),
                    transactions,
                ).shouldBeInstanceOf<ListJobApplicationsByActionGroupOutcome.Listed>().list

                listed.groups.sumOf { it.total } shouldBe 0
                transactions.endings.count { it == TransactionRunnerFake.Ending.Committed } shouldBe 0
                applications.ofAccount(ADA, null).size shouldBe 1
            }

            "the company query finds the company by a part of its name, ignoring case" {
                val applications = JobApplicationRepositoryFake()
                applications.save(application(1, OLD, JobApplicationStatus.NotSent, "Acme Labs"))
                applications.save(application(2, OLD, JobApplicationStatus.NotSent, "Other"))

                val listed = listing(applications, ListJobApplicationsByActionGroupRequest(ADA, "ACME", emptyMap()))
                    .shouldBeInstanceOf<ListJobApplicationsByActionGroupOutcome.Listed>().list

                listed.groups.single { it.group == JobApplicationActionGroup.NeedsAction }.total shouldBe 1
            }
        },
    )
