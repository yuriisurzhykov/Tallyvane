package tallyvane.experience.application

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import tallyvane.experience.application.port.storage.DeclaredMissingExperienceRepository
import tallyvane.experience.domain.declaration.DeclaredMissingExperience
import tallyvane.platform.kernel.TransactionRunner
import tallyvane.platform.kernel.Verdict
import kotlin.time.Instant
import kotlin.uuid.Uuid

private val ADA: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000a1")
private val OTHER: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000a2")
private val FIRST_AT: Instant = Instant.parse("2026-12-03T09:00:00Z")
private val LATER: Instant = Instant.parse("2026-12-04T09:00:00Z")

/**
 * What every implementation of [DeclaredMissingExperienceRepository] must do, in Postgres or in memory.
 */
abstract class DeclaredMissingExperienceRepositoryConformance : StringSpec() {
    protected abstract suspend fun fresh(): Subject

    interface Subject {
        val declarations: DeclaredMissingExperienceRepository
        val transactions: TransactionRunner
    }

    private suspend fun <T> Subject.inOwn(call: () -> T): T = transactions.inTransaction { Verdict.Commit(call()) }

    init {
        "gives back what was declared" {
            val subject = fresh()
            val kubernetes = DeclaredMissingExperience(ADA, "Kubernetes", FIRST_AT)
            val teams = DeclaredMissingExperience(ADA, "leading a team", LATER)

            subject.inOwn {
                subject.declarations.add(kubernetes)
                subject.declarations.add(teams)
            }

            subject.inOwn { subject.declarations.ofAccount(ADA) } shouldContainExactlyInAnyOrder
                listOf(kubernetes, teams)
        }

        "keeps the first statement when the same topic is declared again" {
            val subject = fresh()
            val first = DeclaredMissingExperience(ADA, "Kubernetes", FIRST_AT)

            subject.inOwn { subject.declarations.add(first) }
            subject.inOwn { subject.declarations.add(DeclaredMissingExperience(ADA, "Kubernetes", LATER)) }

            subject.inOwn { subject.declarations.ofAccount(ADA) } shouldContainExactlyInAnyOrder listOf(first)
        }

        "keeps the same topic of two accounts apart and lists only the one asked about" {
            val subject = fresh()
            val ours = DeclaredMissingExperience(ADA, "Kubernetes", FIRST_AT)
            val theirs = DeclaredMissingExperience(OTHER, "Kubernetes", LATER)

            subject.inOwn {
                subject.declarations.add(ours)
                subject.declarations.add(theirs)
            }

            subject.inOwn { subject.declarations.ofAccount(ADA) } shouldContainExactlyInAnyOrder listOf(ours)
            subject.inOwn { subject.declarations.ofAccount(OTHER) } shouldContainExactlyInAnyOrder listOf(theirs)
        }

        "erases only the statements of the account it is told" {
            val subject = fresh()
            val theirs = DeclaredMissingExperience(OTHER, "Kubernetes", LATER)
            subject.inOwn {
                subject.declarations.add(DeclaredMissingExperience(ADA, "Kubernetes", FIRST_AT))
                subject.declarations.add(theirs)
            }

            subject.inOwn { subject.declarations.eraseOf(ADA) }

            subject.inOwn { subject.declarations.ofAccount(ADA) }.shouldBeEmpty()
            subject.inOwn { subject.declarations.ofAccount(OTHER) } shouldContainExactlyInAnyOrder listOf(theirs)
        }
    }
}
