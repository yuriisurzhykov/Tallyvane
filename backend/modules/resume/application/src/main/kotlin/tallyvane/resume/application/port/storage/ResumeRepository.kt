package tallyvane.resume.application.port.storage

import tallyvane.resume.domain.resume.Resume
import kotlin.uuid.Uuid

/**
 * Where the resumes of people are kept: one per account and vacancy, with its sections and lines in their order.
 *
 * Methods run inside the transaction of whoever calls them and open none of their own. A resume that [find] or
 * [findByLine] returns is held until that transaction ends, so no other transaction changes it in between: a read
 * and a write of the same resume in one transaction never lose a change another transaction made meanwhile. Every
 * answer concerns the account asked about; no method reaches another account's resume.
 */
public interface ResumeRepository {
    /**
     * The resume of [account] built for the vacancy [vacancyId], or null when there is none.
     */
    public fun find(account: Uuid, vacancyId: Uuid): Resume?

    /**
     * The resume of [account] that holds the line [lineId], or null when no resume of that account holds it.
     */
    public fun findByLine(account: Uuid, lineId: Uuid): Resume?

    /**
     * Every resume of [account], in no particular order.
     */
    public fun ofAccount(account: Uuid): List<Resume>

    /**
     * Keeps [resume] in place of the one of the same account and vacancy, if there is one. Its sections and lines
     * replace the old ones entirely.
     */
    public fun save(resume: Resume)

    /**
     * Forgets the resumes of [account] and nothing else.
     */
    public fun eraseOf(account: Uuid)
}
