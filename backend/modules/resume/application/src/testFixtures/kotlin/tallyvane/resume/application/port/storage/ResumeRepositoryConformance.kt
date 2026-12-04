package tallyvane.resume.application.port.storage

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import tallyvane.platform.kernel.TransactionRunner
import tallyvane.platform.kernel.Verdict
import tallyvane.resume.domain.line.ResumeLine
import tallyvane.resume.domain.line.ResumeLineWritingStyle
import tallyvane.resume.domain.resume.Resume
import tallyvane.resume.domain.resume.ResumeContent
import tallyvane.resume.domain.resume.ResumeKey
import tallyvane.resume.domain.resume.ResumeSection
import tallyvane.resume.domain.resume.ResumeTemplate
import kotlin.time.Instant
import kotlin.uuid.Uuid

private val ADA: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000a1")
private val EVE: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000a2")
private val VACANCY: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000b1")
private val OTHER_VACANCY: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000b2")
private val RESUME: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000d1")
private val RESUME_TWO: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000d2")
private val RESUME_THREE: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000d3")
private val ACME: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000c1")
private val SECTION_ONE: Uuid = Uuid.parse("00000000-0000-7000-8000-000000000051")
private val SECTION_TWO: Uuid = Uuid.parse("00000000-0000-7000-8000-000000000052")
private val SECTION_THREE: Uuid = Uuid.parse("00000000-0000-7000-8000-000000000053")
private val LINE_ONE: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000e1")
private val LINE_TWO: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000e2")
private val LINE_FIVE: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000e5")
private val LINE_NINE: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000e9")
private val LINE_UNKNOWN: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000e7")
private val FACT_ONE: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000f1")
private val FACT_TWO: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000f2")
private val AT: Instant = Instant.parse("2026-12-03T09:00:00Z")
private const val HEADLINE = "Software engineer"
private const val RICH_TEXT = "Built \u201Cpayments\u201D\u000Asecond line, \u0022quoted\u0022, caf\u00E9"

/**
 * What every implementation of [ResumeRepository] must do, in Postgres or in memory. Every answer concerns the account
 * asked about only.
 */
abstract class ResumeRepositoryConformance : StringSpec() {
    protected abstract suspend fun fresh(): Subject

    interface Subject {
        val resumes: ResumeRepository
        val transactions: TransactionRunner
    }

    private suspend fun <T> Subject.inOwn(call: () -> T): T = transactions.inTransaction { Verdict.Commit(call()) }

    private fun lineOf(id: Uuid, text: String, fact: Uuid): ResumeLine =
        ResumeLine(id, text, listOf(fact), ResumeLineWritingStyle.Verbatim)

    private fun sectionOf(id: Uuid, workplace: Uuid?, lines: List<ResumeLine>): ResumeSection =
        ResumeSection(id, workplace, "Position, Company", "Mar 2021 \u2013 Jun 2023", lines)

    private fun resumeOf(key: ResumeKey, content: ResumeContent, frozenAt: Instant?): Resume =
        Resume.restore(key, content, ResumeTemplate.Compact, AT, frozenAt)

    init {
        "gives back what was saved, with sections and lines in their own order and not sorted by id" {
            val subject = fresh()
            val saved = resumeOf(
                ResumeKey(RESUME, ADA, VACANCY),
                ResumeContent(
                    HEADLINE,
                    emptyList(),
                    listOf(
                        sectionOf(
                            SECTION_TWO,
                            ACME,
                            listOf(
                                lineOf(LINE_NINE, "First line", FACT_ONE),
                                lineOf(LINE_TWO, "Second line", FACT_TWO),
                                lineOf(LINE_FIVE, "Third line", FACT_ONE),
                            ),
                        ),
                        sectionOf(SECTION_ONE, null, listOf(lineOf(LINE_ONE, "Unplaced line", FACT_TWO))),
                    ),
                ),
                null,
            )

            subject.inOwn { subject.resumes.save(saved) }

            subject.inOwn { subject.resumes.find(ADA, VACANCY) } shouldBe saved
        }

        "keeps quotes, newlines and letters outside ASCII in the text, and the skills" {
            val subject = fresh()
            val saved = resumeOf(
                ResumeKey(RESUME, ADA, VACANCY),
                ResumeContent(
                    HEADLINE,
                    listOf("Kotlin", "PostgreSQL"),
                    listOf(sectionOf(SECTION_ONE, ACME, listOf(lineOf(LINE_ONE, RICH_TEXT, FACT_ONE)))),
                ),
                null,
            )

            subject.inOwn { subject.resumes.save(saved) }

            subject.inOwn { subject.resumes.find(ADA, VACANCY) } shouldBe saved
        }

        "keeps a frozen resume frozen and an open one open, each for its own account" {
            val subject = fresh()
            val frozen = resumeOf(
                ResumeKey(RESUME, ADA, VACANCY),
                ResumeContent(
                    HEADLINE,
                    emptyList(),
                    listOf(sectionOf(SECTION_ONE, null, listOf(lineOf(LINE_ONE, RICH_TEXT, FACT_ONE)))),
                ),
                AT,
            )
            val open = resumeOf(
                ResumeKey(RESUME_TWO, EVE, VACANCY),
                ResumeContent(
                    HEADLINE,
                    emptyList(),
                    listOf(sectionOf(SECTION_TWO, ACME, listOf(lineOf(LINE_TWO, "Open line", FACT_TWO)))),
                ),
                null,
            )
            subject.inOwn {
                subject.resumes.save(frozen)
                subject.resumes.save(open)
            }

            subject.inOwn { subject.resumes.find(ADA, VACANCY) } shouldBe frozen
            subject.inOwn { subject.resumes.find(ADA, VACANCY)?.isFrozen() } shouldBe true
            subject.inOwn { subject.resumes.find(EVE, VACANCY) } shouldBe open
            subject.inOwn { subject.resumes.find(EVE, VACANCY)?.isFrozen() } shouldBe false
        }

        "leaves no old section or line behind when the resume is saved again with fewer of them" {
            val subject = fresh()
            val first = resumeOf(
                ResumeKey(RESUME, ADA, VACANCY),
                ResumeContent(
                    HEADLINE,
                    emptyList(),
                    listOf(
                        sectionOf(
                            SECTION_TWO,
                            ACME,
                            listOf(lineOf(LINE_NINE, "First", FACT_ONE), lineOf(LINE_TWO, "Second", FACT_TWO)),
                        ),
                        sectionOf(SECTION_ONE, null, listOf(lineOf(LINE_ONE, "Unplaced", FACT_TWO))),
                        sectionOf(SECTION_THREE, ACME, listOf(lineOf(LINE_FIVE, "Third", FACT_ONE))),
                    ),
                ),
                null,
            )
            val second = resumeOf(
                ResumeKey(RESUME, ADA, VACANCY),
                ResumeContent(
                    HEADLINE,
                    emptyList(),
                    listOf(sectionOf(SECTION_ONE, null, listOf(lineOf(LINE_FIVE, "Only line", FACT_ONE)))),
                ),
                null,
            )
            subject.inOwn { subject.resumes.save(first) }

            subject.inOwn { subject.resumes.save(second) }

            subject.inOwn { subject.resumes.find(ADA, VACANCY) } shouldBe second
        }

        "finds the resume that holds a line only for the account that owns the line" {
            val subject = fresh()
            val mine = resumeOf(
                ResumeKey(RESUME, ADA, VACANCY),
                ResumeContent(
                    HEADLINE,
                    emptyList(),
                    listOf(sectionOf(SECTION_ONE, null, listOf(lineOf(LINE_ONE, "Mine", FACT_ONE)))),
                ),
                null,
            )
            val theirs = resumeOf(
                ResumeKey(RESUME_TWO, EVE, OTHER_VACANCY),
                ResumeContent(
                    HEADLINE,
                    emptyList(),
                    listOf(sectionOf(SECTION_TWO, ACME, listOf(lineOf(LINE_TWO, "Theirs", FACT_TWO)))),
                ),
                null,
            )
            subject.inOwn {
                subject.resumes.save(mine)
                subject.resumes.save(theirs)
            }

            subject.inOwn { subject.resumes.findByLine(ADA, LINE_ONE) } shouldBe mine
            subject.inOwn { subject.resumes.findByLine(EVE, LINE_ONE) }.shouldBeNull()
            subject.inOwn { subject.resumes.findByLine(ADA, LINE_TWO) }.shouldBeNull()
            subject.inOwn { subject.resumes.findByLine(ADA, LINE_UNKNOWN) }.shouldBeNull()
        }

        "gives nothing for another account or another vacancy" {
            val subject = fresh()
            val mine = resumeOf(
                ResumeKey(RESUME, ADA, VACANCY),
                ResumeContent(
                    HEADLINE,
                    emptyList(),
                    listOf(sectionOf(SECTION_ONE, null, listOf(lineOf(LINE_ONE, "Mine", FACT_ONE)))),
                ),
                null,
            )
            subject.inOwn { subject.resumes.save(mine) }

            subject.inOwn { subject.resumes.find(EVE, VACANCY) }.shouldBeNull()
            subject.inOwn { subject.resumes.find(ADA, OTHER_VACANCY) }.shouldBeNull()
        }

        "lists only the resumes of the account asked about" {
            val subject = fresh()
            val first = resumeOf(
                ResumeKey(RESUME, ADA, VACANCY),
                ResumeContent(
                    HEADLINE,
                    emptyList(),
                    listOf(sectionOf(SECTION_ONE, null, listOf(lineOf(LINE_ONE, "First", FACT_ONE)))),
                ),
                null,
            )
            val second = resumeOf(
                ResumeKey(RESUME_TWO, ADA, OTHER_VACANCY),
                ResumeContent(
                    HEADLINE,
                    emptyList(),
                    listOf(sectionOf(SECTION_TWO, ACME, listOf(lineOf(LINE_TWO, "Second", FACT_TWO)))),
                ),
                null,
            )
            val theirs = resumeOf(
                ResumeKey(RESUME_THREE, EVE, VACANCY),
                ResumeContent(
                    HEADLINE,
                    emptyList(),
                    listOf(sectionOf(SECTION_THREE, null, listOf(lineOf(LINE_FIVE, "Theirs", FACT_ONE)))),
                ),
                null,
            )
            subject.inOwn {
                subject.resumes.save(first)
                subject.resumes.save(second)
                subject.resumes.save(theirs)
            }

            subject.inOwn { subject.resumes.ofAccount(ADA) } shouldContainExactlyInAnyOrder listOf(first, second)
        }

        "erases the resumes of one account and keeps the resumes of the others" {
            val subject = fresh()
            val mine = resumeOf(
                ResumeKey(RESUME, ADA, VACANCY),
                ResumeContent(
                    HEADLINE,
                    emptyList(),
                    listOf(sectionOf(SECTION_ONE, null, listOf(lineOf(LINE_ONE, "Mine", FACT_ONE)))),
                ),
                null,
            )
            val theirs = resumeOf(
                ResumeKey(RESUME_TWO, EVE, VACANCY),
                ResumeContent(
                    HEADLINE,
                    emptyList(),
                    listOf(sectionOf(SECTION_TWO, ACME, listOf(lineOf(LINE_TWO, "Theirs", FACT_TWO)))),
                ),
                null,
            )
            subject.inOwn {
                subject.resumes.save(mine)
                subject.resumes.save(theirs)
            }

            subject.inOwn { subject.resumes.eraseOf(ADA) }

            subject.inOwn { subject.resumes.find(ADA, VACANCY) }.shouldBeNull()
            subject.inOwn { subject.resumes.ofAccount(ADA) }.shouldBeEmpty()
            subject.inOwn { subject.resumes.find(EVE, VACANCY) } shouldBe theirs
        }
    }
}
