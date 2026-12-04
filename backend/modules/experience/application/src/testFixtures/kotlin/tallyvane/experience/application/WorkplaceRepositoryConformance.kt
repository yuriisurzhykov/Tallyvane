package tallyvane.experience.application

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.shouldBe
import tallyvane.experience.application.port.storage.WorkplaceRepository
import tallyvane.experience.domain.workplace.WorkMonth
import tallyvane.experience.domain.workplace.WorkPeriod
import tallyvane.experience.domain.workplace.Workplace
import tallyvane.platform.kernel.TransactionRunner
import tallyvane.platform.kernel.Verdict
import kotlin.uuid.Uuid

private val ADA: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000a1")
private val OTHER: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000a2")
private val ACME: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000b1")
private val GLOBEX: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000b2")
private val PERIOD = WorkPeriod(WorkMonth.ofMonth(2022, 3), WorkMonth.ofMonth(2025, 11))
private val UNKNOWN_PERIOD = WorkPeriod(null, null)

/**
 * What every implementation of [WorkplaceRepository] must do, whether it keeps rows in Postgres or in memory.
 */
abstract class WorkplaceRepositoryConformance : StringSpec() {
    protected abstract suspend fun fresh(): Subject

    interface Subject {
        val workplaces: WorkplaceRepository
        val transactions: TransactionRunner
    }

    private suspend fun <T> Subject.inOwn(call: () -> T): T = transactions.inTransaction { Verdict.Commit(call()) }

    init {
        "gives back a saved workplace with its period" {
            val subject = fresh()
            val acme = Workplace.restore(ACME, ADA, "Acme", "Backend developer", PERIOD)

            subject.inOwn { subject.workplaces.save(acme) }

            subject.inOwn { subject.workplaces.find(ACME) } shouldBe acme
        }

        "keeps the parts nobody said unknown" {
            val subject = fresh()
            val acme = Workplace.restore(ACME, ADA, null, null, UNKNOWN_PERIOD)

            subject.inOwn { subject.workplaces.save(acme) }

            subject.inOwn { subject.workplaces.find(ACME) } shouldBe acme
        }

        "replaces what was kept under the same id" {
            val subject = fresh()
            val filled = Workplace.restore(ACME, ADA, "Acme", "Backend developer", PERIOD)

            subject.inOwn { subject.workplaces.save(Workplace.restore(ACME, ADA, "Acme", null, UNKNOWN_PERIOD)) }
            subject.inOwn { subject.workplaces.save(filled) }

            subject.inOwn { subject.workplaces.ofAccount(ADA) } shouldContainExactlyInAnyOrder listOf(filled)
        }

        "finds nothing under an id that was never saved" {
            val subject = fresh()

            subject.inOwn { subject.workplaces.find(ACME) } shouldBe null
        }

        "lists only the workplaces of the account it is asked about" {
            val subject = fresh()
            val ours = Workplace.restore(ACME, ADA, "Acme", null, PERIOD)

            subject.inOwn {
                subject.workplaces.save(ours)
                subject.workplaces.save(Workplace.restore(GLOBEX, OTHER, "Globex", null, PERIOD))
            }

            subject.inOwn { subject.workplaces.ofAccount(ADA) } shouldContainExactlyInAnyOrder listOf(ours)
        }

        "erases only the workplaces of the account it is told" {
            val subject = fresh()
            val theirs = Workplace.restore(GLOBEX, OTHER, "Globex", null, PERIOD)
            subject.inOwn {
                subject.workplaces.save(Workplace.restore(ACME, ADA, "Acme", null, PERIOD))
                subject.workplaces.save(theirs)
            }

            subject.inOwn { subject.workplaces.eraseOf(ADA) }

            subject.inOwn { subject.workplaces.ofAccount(ADA) }.shouldBeEmpty()
            subject.inOwn { subject.workplaces.find(GLOBEX) } shouldBe theirs
        }
    }
}
