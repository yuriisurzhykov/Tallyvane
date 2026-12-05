package tallyvane.resume.application.subscriber

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import tallyvane.identity.contract.AccountDeleted
import tallyvane.identity.contract.AccountId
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
private val EVE: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000e1")
private val VACANCY: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000b1")
private val ADA_RESUME: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000e0")
private val EVE_RESUME: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000e2")
private val AT: Instant = Instant.parse("2026-12-04T10:00:00Z")

class EraseResumesOnAccountDeletedSubscriberSpec : StringSpec() {
    init {
        "forgets the resumes of the deleted account and keeps the others" {
            val resumes = ResumeRepositoryFake()
            resumes.save(resumeOf(ADA_RESUME, ADA))
            resumes.save(resumeOf(EVE_RESUME, EVE))

            subscriber(resumes, FrozenResumeSnapshotRepositoryFake()).on(AccountDeleted(AccountId(ADA), AT))

            resumes.ofAccount(ADA).shouldBeEmpty()
            resumes.ofAccount(EVE).shouldHaveSize(1)
        }

        "forgets the sent copies of the deleted account and keeps the copies of the others" {
            val resumes = ResumeRepositoryFake()
            val snapshots = FrozenResumeSnapshotRepositoryFake()
            val eves = copyOf(EVE)
            snapshots.save(copyOf(ADA))
            snapshots.save(eves)

            subscriber(resumes, snapshots).on(AccountDeleted(AccountId(ADA), AT))

            snapshots.find(ADA, VACANCY).shouldBeNull()
            snapshots.find(EVE, VACANCY) shouldBe eves
        }
    }

    private fun subscriber(
        resumes: ResumeRepositoryFake,
        snapshots: FrozenResumeSnapshotRepositoryFake,
    ): EraseResumesOnAccountDeletedSubscriber = EraseResumesOnAccountDeletedSubscriber(resumes, snapshots)

    private fun resumeOf(id: Uuid, account: Uuid): Resume {
        val content = ResumeContent("Senior Developer", emptyList(), emptyList())
        return Resume.built(ResumeKey(id, account, VACANCY), content, AT)
    }

    private fun copyOf(account: Uuid): FrozenResumeSnapshot = FrozenResumeSnapshot.made(
        account,
        VACANCY,
        ResumeDocument(
            ResumeHeaderContacts(null, null, null, null, null, null, null),
            "Senior Developer",
            emptyList(),
            emptyList(),
            ResumeTemplate.Plain,
        ),
        AT,
    )
}
