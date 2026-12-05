package tallyvane.resume.application.port.storage

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import tallyvane.platform.kernel.TransactionRunner
import tallyvane.platform.kernel.Verdict
import tallyvane.resume.domain.line.ResumeLine
import tallyvane.resume.domain.line.ResumeLineWritingStyle
import tallyvane.resume.domain.resume.ResumeSection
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
private val ACME: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000c1")
private val SECTION_ONE: Uuid = Uuid.parse("00000000-0000-7000-8000-000000000051")
private val FACT_ONE: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000f1")
private val FACT_TWO: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000f2")
private val AT: Instant = Instant.parse("2026-12-03T09:00:00Z")
private const val RICH_TEXT = "Built “payments”\nsecond line, \"quoted\", café"

/**
 * What every implementation of [FrozenResumeSnapshotRepository] must do, in Postgres or in memory. Every answer and
 * every removal concerns the account and vacancy asked about only.
 */
abstract class FrozenResumeSnapshotRepositoryConformance : StringSpec() {
    protected abstract suspend fun fresh(): Subject

    interface Subject {
        val snapshots: FrozenResumeSnapshotRepository
        val transactions: TransactionRunner
    }

    private suspend fun <T> Subject.inOwn(call: () -> T): T = transactions.inTransaction { Verdict.Commit(call()) }

    private fun headerOf(name: String?): ResumeHeaderContacts =
        ResumeHeaderContacts(name, "ada@example.com", "+1 206-555-0100", null, null, null, null)

    private fun documentOf(name: String?, lines: List<String>): ResumeDocument {
        val section = ResumeSection(
            SECTION_ONE,
            ACME,
            "Engineer, Acme",
            "Mar 2021 – Jun 2023",
            lines.map { text ->
                ResumeLine(Uuid.random(), text, listOf(FACT_ONE, FACT_TWO), ResumeLineWritingStyle.Verbatim)
            },
        )
        return ResumeDocument(
            headerOf(name),
            "Software engineer",
            listOf("Kotlin", "PostgreSQL"),
            listOf(section),
            ResumeTemplate.Compact,
        )
    }

    private fun snapshotOf(account: Uuid, vacancyId: Uuid, document: ResumeDocument): FrozenResumeSnapshot =
        FrozenResumeSnapshot.made(account, vacancyId, document, AT)

    init {
        "gives back what was saved, with the header, the skills and the lines of the document" {
            val subject = fresh()
            val saved = snapshotOf(ADA, VACANCY, documentOf("Ada Lovelace", listOf("First line", "Second line")))

            subject.inOwn { subject.snapshots.save(saved) }

            subject.inOwn { subject.snapshots.find(ADA, VACANCY) } shouldBe saved
        }

        "keeps quotes, newlines and letters outside ASCII in the text" {
            val subject = fresh()
            val saved = snapshotOf(ADA, VACANCY, documentOf("Ada \"Q\"", listOf(RICH_TEXT)))

            subject.inOwn { subject.snapshots.save(saved) }

            subject.inOwn { subject.snapshots.find(ADA, VACANCY) } shouldBe saved
        }

        "gives nothing for another account or another vacancy" {
            val subject = fresh()
            subject.inOwn {
                subject.snapshots.save(snapshotOf(ADA, VACANCY, documentOf("Ada", listOf("Line"))))
            }

            subject.inOwn { subject.snapshots.find(EVE, VACANCY) }.shouldBeNull()
            subject.inOwn { subject.snapshots.find(ADA, OTHER_VACANCY) }.shouldBeNull()
        }

        "replaces the copy kept before when one is saved for the same account and vacancy" {
            val subject = fresh()
            val first = snapshotOf(ADA, VACANCY, documentOf("Ada", listOf("Old line")))
            val second = snapshotOf(ADA, VACANCY, documentOf("Ada", listOf("New line")))
            subject.inOwn { subject.snapshots.save(first) }

            subject.inOwn { subject.snapshots.save(second) }

            subject.inOwn { subject.snapshots.find(ADA, VACANCY) } shouldBe second
        }

        "removes the copy of one account and vacancy and keeps the others" {
            val subject = fresh()
            val mine = snapshotOf(ADA, VACANCY, documentOf("Ada", listOf("Mine")))
            val sameVacancyOther = snapshotOf(EVE, VACANCY, documentOf("Eve", listOf("Theirs")))
            subject.inOwn {
                subject.snapshots.save(mine)
                subject.snapshots.save(sameVacancyOther)
            }

            subject.inOwn { subject.snapshots.remove(ADA, VACANCY) }

            subject.inOwn { subject.snapshots.find(ADA, VACANCY) }.shouldBeNull()
            subject.inOwn { subject.snapshots.find(EVE, VACANCY) } shouldBe sameVacancyOther
        }

        "removing a copy that is not there changes nothing" {
            val subject = fresh()
            val mine = snapshotOf(ADA, VACANCY, documentOf("Ada", listOf("Mine")))
            subject.inOwn { subject.snapshots.save(mine) }

            subject.inOwn { subject.snapshots.remove(ADA, OTHER_VACANCY) }

            subject.inOwn { subject.snapshots.find(ADA, VACANCY) } shouldBe mine
        }

        "erases the copies of one account and keeps the copies of the others" {
            val subject = fresh()
            val mine = snapshotOf(ADA, VACANCY, documentOf("Ada", listOf("Mine")))
            val mineOther = snapshotOf(ADA, OTHER_VACANCY, documentOf("Ada", listOf("Other")))
            val theirs = snapshotOf(EVE, VACANCY, documentOf("Eve", listOf("Theirs")))
            subject.inOwn {
                subject.snapshots.save(mine)
                subject.snapshots.save(mineOther)
                subject.snapshots.save(theirs)
            }

            subject.inOwn { subject.snapshots.eraseOf(ADA) }

            subject.inOwn { subject.snapshots.find(ADA, VACANCY) }.shouldBeNull()
            subject.inOwn { subject.snapshots.find(ADA, OTHER_VACANCY) }.shouldBeNull()
            subject.inOwn { subject.snapshots.find(EVE, VACANCY) } shouldBe theirs
        }

        "erasing an account with no copies leaves nothing behind" {
            val subject = fresh()

            subject.inOwn { subject.snapshots.eraseOf(ADA) }

            subject.inOwn { subject.snapshots.find(ADA, VACANCY) }.shouldBeNull()
            subject.inOwn { subject.snapshots.find(EVE, VACANCY) }.shouldBeNull()
        }
    }
}
