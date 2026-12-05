package tallyvane.resume.infrastructure

import io.kotest.matchers.shouldBe
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.withTimeout
import tallyvane.platform.kernel.TransactionRunner
import tallyvane.platform.kernel.Verdict
import tallyvane.platform.persistence.PostgresFixture
import tallyvane.platform.persistence.PostgresPersistence
import tallyvane.resume.application.port.storage.ResumeRepository
import tallyvane.resume.application.port.storage.ResumeRepositoryConformance
import tallyvane.resume.domain.line.ResumeLine
import tallyvane.resume.domain.line.ResumeLineWritingStyle
import tallyvane.resume.domain.resume.Resume
import tallyvane.resume.domain.resume.ResumeContent
import tallyvane.resume.domain.resume.ResumeKey
import tallyvane.resume.domain.resume.ResumeSection
import tallyvane.resume.infrastructure.factory.ResumeInfrastructureFactory
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant
import kotlin.uuid.Uuid

private val ACCOUNT: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000a1")
private val VACANCY: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000b1")
private val RESUME: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000d1")
private val SECTION: Uuid = Uuid.parse("00000000-0000-7000-8000-000000000051")
private val LINE: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000e1")
private val FACT: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000f1")
private val BUILT_AT: Instant = Instant.parse("2026-12-03T09:00:00Z")
private val FROZEN_AT: Instant = Instant.parse("2026-12-04T10:00:00Z")
private val EDIT_HOLD = 200.milliseconds
private val TEST_TIMEOUT = 20.seconds

/**
 * The adapter over Postgres, judged by the same suite the in-memory fake passes, and by the cases that need two
 * transactions at once, which only a database can show.
 */
class PostgresResumeRepositoryIntegrationSpec : ResumeRepositoryConformance() {
    private val opened = mutableListOf<PostgresPersistence>()

    init {
        afterTest {
            opened.forEach { it.close() }
            opened.clear()
        }

        "a freeze that waits for a line edit keeps both the edit and the freeze" {
            val subject = fresh()
            val built = builtResume()
            subject.transactions.inTransaction {
                subject.resumes.save(built)
                Verdict.Commit(Unit)
            }
            val editedLine =
                ResumeLine(LINE, "Built payments at scale", listOf(FACT), ResumeLineWritingStyle.EditedByPerson)
            val read = CompletableDeferred<Unit>()

            withTimeout(TEST_TIMEOUT) {
                coroutineScope {
                    val editing = async {
                        subject.transactions.inTransaction {
                            val found = checkNotNull(subject.resumes.find(ACCOUNT, VACANCY))
                            read.complete(Unit)
                            delay(EDIT_HOLD)
                            subject.resumes.save(checkNotNull(found.lineEdited(editedLine)))
                            Verdict.Commit(Unit)
                        }
                    }
                    val freezing = async {
                        read.await()
                        subject.transactions.inTransaction {
                            val found = checkNotNull(subject.resumes.find(ACCOUNT, VACANCY))
                            subject.resumes.save(found.frozen(FROZEN_AT))
                            Verdict.Commit(Unit)
                        }
                    }
                    awaitAll(editing, freezing)
                }
            }

            val stored = subject.transactions.inTransaction { Verdict.Commit(subject.resumes.find(ACCOUNT, VACANCY)) }
            stored shouldBe checkNotNull(built.lineEdited(editedLine)).frozen(FROZEN_AT)
        }
    }

    override suspend fun fresh(): Subject {
        val persistence = PostgresPersistence(PostgresFixture.migrated()).also { opened += it }
        return object : Subject {
            override val resumes: ResumeRepository = ResumeInfrastructureFactory().resumes()
            override val transactions: TransactionRunner = persistence.transactions
        }
    }

    private fun builtResume(): Resume {
        val line = ResumeLine(LINE, "Built payments", listOf(FACT), ResumeLineWritingStyle.Verbatim)
        val section = ResumeSection(SECTION, null, "Engineer, Acme", "Mar 2021 - Jun 2023", listOf(line))
        val content = ResumeContent("Software engineer", listOf("Kotlin"), listOf(section))
        return Resume.built(ResumeKey(RESUME, ACCOUNT, VACANCY), content, BUILT_AT)
    }
}
