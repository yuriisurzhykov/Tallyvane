package tallyvane.resume.application.subscriber

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import tallyvane.jobapplications.contract.event.JobApplicationReturnedToNotSentEvent
import tallyvane.resume.application.port.storage.FrozenResumeSnapshotRepositoryFake
import tallyvane.resume.application.port.storage.ResumeRepositoryFake
import tallyvane.resume.domain.resume.Resume
import tallyvane.resume.domain.resume.ResumeContent
import tallyvane.resume.domain.resume.ResumeKey
import tallyvane.resume.domain.resume.ResumeTemplate
import tallyvane.resume.domain.snapshot.FrozenResumeSnapshot
import tallyvane.resume.domain.snapshot.ResumeDocument
import tallyvane.resume.domain.snapshot.ResumeHeaderContacts
import kotlin.time.Instant
import kotlin.uuid.Uuid

private val ADA: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000a1")
private val EVE: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000a2")
private val VACANCY: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000b1")
private val OTHER_VACANCY: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000b2")
private val APPLICATION: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000c1")
private val RESUME: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000d1")
private val BUILT_AT: Instant = Instant.parse("2026-12-03T09:00:00Z")
private val RETURNED_AT: Instant = Instant.parse("2026-12-04T10:00:00Z")

class UnfreezeResumeOnJobApplicationReturnedToNotSentSubscriberSpec : StringSpec() {
    init {
        "deletes the copy of the resume and lifts the freeze so that the resume can be edited again" {
            val resumes = ResumeRepositoryFake()
            val snapshots = FrozenResumeSnapshotRepositoryFake()
            val built = resumeOf(ADA, VACANCY)
            resumes.save(built.frozen(RETURNED_AT))
            snapshots.save(copyOf(ADA, VACANCY))

            subscriber(resumes, snapshots).on(returnedEvent(ADA, VACANCY))

            snapshots.find(ADA, VACANCY).shouldBeNull()
            resumes.find(ADA, VACANCY) shouldBe built
            resumes.find(ADA, VACANCY)?.isFrozen() shouldBe false
        }

        "keeps the copies of the other applications of the account" {
            val resumes = ResumeRepositoryFake()
            val snapshots = FrozenResumeSnapshotRepositoryFake()
            resumes.save(resumeOf(ADA, VACANCY).frozen(RETURNED_AT))
            val other = copyOf(ADA, OTHER_VACANCY)
            snapshots.save(copyOf(ADA, VACANCY))
            snapshots.save(other)

            subscriber(resumes, snapshots).on(returnedEvent(ADA, VACANCY))

            snapshots.find(ADA, OTHER_VACANCY) shouldBe other
        }

        "keeps the copies and the resumes of the other accounts" {
            val resumes = ResumeRepositoryFake()
            val snapshots = FrozenResumeSnapshotRepositoryFake()
            val eves = resumeOf(EVE, VACANCY).frozen(RETURNED_AT)
            resumes.save(resumeOf(ADA, VACANCY).frozen(RETURNED_AT))
            resumes.save(eves)
            snapshots.save(copyOf(ADA, VACANCY))
            snapshots.save(copyOf(EVE, VACANCY))

            subscriber(resumes, snapshots).on(returnedEvent(ADA, VACANCY))

            snapshots.find(EVE, VACANCY) shouldBe copyOf(EVE, VACANCY)
            resumes.find(EVE, VACANCY) shouldBe eves
        }

        "does nothing and fails nothing when no resume was built for the vacancy" {
            val resumes = ResumeRepositoryFake()
            val snapshots = FrozenResumeSnapshotRepositoryFake()

            subscriber(resumes, snapshots).on(returnedEvent(ADA, VACANCY))

            snapshots.find(ADA, VACANCY).shouldBeNull()
            resumes.ofAccount(ADA).isEmpty() shouldBe true
        }
    }

    private fun subscriber(
        resumes: ResumeRepositoryFake,
        snapshots: FrozenResumeSnapshotRepositoryFake,
    ): UnfreezeResumeOnJobApplicationReturnedToNotSentSubscriber =
        UnfreezeResumeOnJobApplicationReturnedToNotSentSubscriber(resumes, snapshots)

    private fun returnedEvent(account: Uuid, vacancyId: Uuid): JobApplicationReturnedToNotSentEvent =
        JobApplicationReturnedToNotSentEvent(account, APPLICATION, vacancyId, RETURNED_AT)

    private fun resumeOf(account: Uuid, vacancyId: Uuid): Resume = Resume.built(
        ResumeKey(RESUME, account, vacancyId),
        ResumeContent("Senior Developer", emptyList(), emptyList()),
        BUILT_AT,
    )

    private fun copyOf(account: Uuid, vacancyId: Uuid): FrozenResumeSnapshot = FrozenResumeSnapshot.made(
        account,
        vacancyId,
        ResumeDocument(
            ResumeHeaderContacts(null, null, null, null, null, null, null),
            "Senior Developer",
            emptyList(),
            emptyList(),
            ResumeTemplate.Plain,
        ),
        RETURNED_AT,
    )
}
