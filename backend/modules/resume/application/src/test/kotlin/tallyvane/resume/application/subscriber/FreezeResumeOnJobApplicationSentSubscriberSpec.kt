package tallyvane.resume.application.subscriber

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import tallyvane.jobapplications.contract.event.JobApplicationSentEvent
import tallyvane.resume.application.port.storage.FrozenResumeSnapshotRepositoryFake
import tallyvane.resume.application.port.storage.ResumeRepositoryFake
import tallyvane.resume.domain.line.ResumeLine
import tallyvane.resume.domain.line.ResumeLineWritingStyle
import tallyvane.resume.domain.resume.Resume
import tallyvane.resume.domain.resume.ResumeContent
import tallyvane.resume.domain.resume.ResumeKey
import tallyvane.resume.domain.resume.ResumeSection
import tallyvane.resume.domain.resume.ResumeTemplate
import tallyvane.resume.domain.snapshot.FrozenResumeSnapshot
import tallyvane.resume.domain.snapshot.ResumeDocument
import tallyvane.resume.domain.snapshot.ResumeHeaderContacts
import tallyvane.resumecontacts.contract.model.ResumeContactDetailsView
import tallyvane.resumecontacts.contract.query.ResumeContactDetailsQuery
import kotlin.time.Instant
import kotlin.uuid.Uuid

private val ADA: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000a1")
private val EVE: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000a2")
private val VACANCY: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000b1")
private val OTHER_VACANCY: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000b2")
private val APPLICATION: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000c1")
private val RESUME: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000d1")
private val RESUME_EVE: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000d2")
private val SECTION: Uuid = Uuid.parse("00000000-0000-7000-8000-000000000051")
private val LINE: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000e1")
private val FACT: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000f1")
private val BUILT_AT: Instant = Instant.parse("2026-12-03T09:00:00Z")
private val SENT_AT: Instant = Instant.parse("2026-12-04T10:00:00Z")

class FreezeResumeOnJobApplicationSentSubscriberSpec : StringSpec() {
    init {
        "freezes the resume of the sent application and keeps a copy with the phone shown in the header" {
            val resumes = ResumeRepositoryFake()
            val snapshots = FrozenResumeSnapshotRepositoryFake()
            val built = resumeOf(RESUME, ADA, VACANCY, "Senior Developer")
            resumes.save(built)

            subscriber(resumes, snapshots).on(sentEvent(ADA, VACANCY))

            resumes.find(ADA, VACANCY) shouldBe built.frozen(SENT_AT)
            snapshots.find(ADA, VACANCY) shouldBe FrozenResumeSnapshot.made(
                ADA,
                VACANCY,
                ResumeDocument(
                    ResumeHeaderContacts(
                        "Ada Lovelace",
                        "ada@example.com",
                        "+1 206-555-0100",
                        "Seattle",
                        null,
                        null,
                        null,
                    ),
                    "Senior Developer",
                    listOf("Kotlin"),
                    sections(),
                    ResumeTemplate.Plain,
                ),
                SENT_AT,
            )
        }

        "keeps the copy kept before and does not overwrite it when the application is sent again" {
            val resumes = ResumeRepositoryFake()
            val snapshots = FrozenResumeSnapshotRepositoryFake()
            resumes.save(resumeOf(RESUME, ADA, VACANCY, "Senior Developer").frozen(BUILT_AT))
            val first = FrozenResumeSnapshot.made(ADA, VACANCY, documentWith("First copy"), BUILT_AT)
            snapshots.save(first)

            subscriber(resumes, snapshots).on(sentEvent(ADA, VACANCY))

            snapshots.find(ADA, VACANCY) shouldBe first
        }

        "does nothing when no resume was built for the vacancy" {
            val resumes = ResumeRepositoryFake()
            val snapshots = FrozenResumeSnapshotRepositoryFake()

            subscriber(resumes, snapshots).on(sentEvent(ADA, VACANCY))

            snapshots.find(ADA, VACANCY).shouldBeNull()
            resumes.ofAccount(ADA).isEmpty() shouldBe true
        }

        "freezes only the resume of the account that sent the application" {
            val resumes = ResumeRepositoryFake()
            val snapshots = FrozenResumeSnapshotRepositoryFake()
            val eves = resumeOf(RESUME_EVE, EVE, VACANCY, "Engineer")
            resumes.save(resumeOf(RESUME, ADA, VACANCY, "Senior Developer"))
            resumes.save(eves)

            subscriber(resumes, snapshots).on(sentEvent(ADA, VACANCY))

            resumes.find(EVE, VACANCY) shouldBe eves
            snapshots.find(EVE, VACANCY).shouldBeNull()
        }

        "freezes nothing for a vacancy that has no resume of the account" {
            val resumes = ResumeRepositoryFake()
            val snapshots = FrozenResumeSnapshotRepositoryFake()
            resumes.save(resumeOf(RESUME, ADA, VACANCY, "Senior Developer"))

            subscriber(resumes, snapshots).on(sentEvent(ADA, OTHER_VACANCY))

            snapshots.find(ADA, OTHER_VACANCY).shouldBeNull()
            resumes.find(ADA, VACANCY)?.isFrozen() shouldBe false
        }
    }

    private fun subscriber(
        resumes: ResumeRepositoryFake,
        snapshots: FrozenResumeSnapshotRepositoryFake,
    ): FreezeResumeOnJobApplicationSentSubscriber =
        FreezeResumeOnJobApplicationSentSubscriber(resumes, snapshots, contacts())

    private fun contacts(): ResumeContactDetailsQuery = object : ResumeContactDetailsQuery {
        override fun contactDetailsOf(account: Uuid): ResumeContactDetailsView = ResumeContactDetailsView(
            "Ada Lovelace",
            "ada@example.com",
            "+12065550100",
            "Seattle",
            null,
            null,
            null,
        )
    }

    private fun sentEvent(account: Uuid, vacancyId: Uuid): JobApplicationSentEvent =
        JobApplicationSentEvent(account, APPLICATION, vacancyId, SENT_AT)

    private fun resumeOf(id: Uuid, account: Uuid, vacancyId: Uuid, headline: String): Resume {
        val content = ResumeContent(headline, listOf("Kotlin"), sections())
        return Resume.built(ResumeKey(id, account, vacancyId), content, BUILT_AT)
    }

    private fun sections(): List<ResumeSection> = listOf(
        ResumeSection(
            SECTION,
            null,
            "Acme",
            "2021",
            listOf(ResumeLine(LINE, "Built payments", listOf(FACT), ResumeLineWritingStyle.Verbatim)),
        ),
    )

    private fun documentWith(headline: String): ResumeDocument = ResumeDocument(
        ResumeHeaderContacts(null, null, null, null, null, null, null),
        headline,
        emptyList(),
        emptyList(),
        ResumeTemplate.Plain,
    )
}
