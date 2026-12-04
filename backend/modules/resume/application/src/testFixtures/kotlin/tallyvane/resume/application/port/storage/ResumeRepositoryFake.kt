package tallyvane.resume.application.port.storage

import tallyvane.resume.domain.line.ResumeLine
import tallyvane.resume.domain.resume.Resume
import tallyvane.resume.domain.resume.ResumeKey
import tallyvane.resume.domain.resume.ResumeSection
import tallyvane.resume.domain.resume.ResumeTemplate
import kotlin.time.Instant
import kotlin.uuid.Uuid

/**
 * An in-memory [ResumeRepository] for the tests of the use cases. A resume is kept under its account and vacancy.
 */
class ResumeRepositoryFake : ResumeRepository {
    private val kept = linkedMapOf<Pair<Uuid, Uuid>, Resume>()

    override fun find(account: Uuid, vacancyId: Uuid): Resume? = kept[account to vacancyId]

    override fun findByLine(account: Uuid, lineId: Uuid): Resume? =
        kept.values.firstOrNull { it.isOf(account) && it.lineOf(lineId) != null }

    override fun ofAccount(account: Uuid): List<Resume> = kept.values.filter { it.isOf(account) }

    override fun save(resume: Resume) {
        val key = KeyRecord().also { resume.writeTo(it) }.key
        kept[key.account to key.vacancyId] = resume
    }

    override fun eraseOf(account: Uuid) {
        kept.values.removeAll { it.isOf(account) }
    }

    override fun toString(): String = "ResumeRepositoryFake(${kept.size})"

    /**
     * Reads the key of a resume the way a record of it does, since a resume keeps its key to itself.
     */
    private class KeyRecord : Resume.Record {
        private val keys = mutableListOf<ResumeKey>()

        val key: ResumeKey get() = keys.single()

        @Suppress("LongParameterList") // A resume is told in all its parts at once, as a record receives them.
        override fun resume(
            key: ResumeKey,
            headline: String,
            skills: List<String>,
            template: ResumeTemplate,
            builtAt: Instant,
            frozenAt: Instant?,
        ) {
            keys += key
        }

        override fun section(ordinal: Int, section: ResumeSection) = Unit

        override fun line(sectionId: Uuid, ordinal: Int, line: ResumeLine) = Unit
    }
}
