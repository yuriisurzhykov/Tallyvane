package tallyvane.experience.application

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.shouldBe
import tallyvane.experience.application.port.storage.ExperienceEntryRepository
import tallyvane.experience.application.port.storage.ExperienceFactRepository
import tallyvane.experience.application.port.storage.WorkplaceRepository
import tallyvane.experience.domain.entry.ExperienceEntry
import tallyvane.experience.domain.entry.ExperienceEntryInputChannel
import tallyvane.experience.domain.entry.ExperienceEntryProcessingState
import tallyvane.experience.domain.entry.TextFragmentPosition
import tallyvane.experience.domain.fact.ExperienceFact
import tallyvane.experience.domain.fact.ExperienceFactCategory
import tallyvane.experience.domain.fact.ExperienceFactQuote
import tallyvane.experience.domain.workplace.WorkPeriod
import tallyvane.experience.domain.workplace.Workplace
import tallyvane.platform.kernel.TransactionRunner
import tallyvane.platform.kernel.Verdict
import kotlin.time.Instant
import kotlin.uuid.Uuid

private val ADA: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000a1")
private val OTHER: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000a2")
private val ADA_ENTRY: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000e1")
private val OTHER_ENTRY: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000e2")
private val ADA_WORKPLACE: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000b1")
private val QUEUE: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000f1")
private val SMALLER: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000f2")
private val THEIRS: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000f3")
private val SAID_AT: Instant = Instant.parse("2026-12-03T09:00:00Z")

private const val WORDS = "I built the queue for 2 000 000 payments. I cut the delay to 0.5 seconds."

private fun quote(entry: Uuid, fragment: String): ExperienceFactQuote {
    val start = WORDS.indexOf(fragment)
    return ExperienceFactQuote(entry, fragment, TextFragmentPosition(start, start + fragment.length))
}

private fun fullFact() = ExperienceFact.restore(
    QUEUE,
    ADA,
    ADA_WORKPLACE,
    ExperienceFactCategory.Result,
    "Built a payment queue",
    listOf(2_000_000.0, 0.5),
    listOf("Apache Kafka", "Kotlin"),
    listOf("architecture", "kotlin"),
    // The later fragment first: the order of the quotes is their own, not that of the text.
    listOf(quote(ADA_ENTRY, "I cut the delay to 0.5 seconds"), quote(ADA_ENTRY, "2 000 000 payments")),
    null,
)

private fun bareFact(id: Uuid, account: Uuid, entry: Uuid) = ExperienceFact.restore(
    id,
    account,
    null,
    ExperienceFactCategory.Project,
    "Built a queue",
    emptyList(),
    emptyList(),
    emptyList(),
    listOf(quote(entry, "I built the queue")),
    null,
)

private fun typed(id: Uuid, account: Uuid) = ExperienceEntry.restore(
    id,
    account,
    WORDS,
    ExperienceEntryInputChannel.Typed,
    SAID_AT,
    ExperienceEntryProcessingState.Processed,
)

/**
 * What every implementation of [ExperienceFactRepository] must do, whether it keeps rows in Postgres or in memory.
 *
 * Every case starts with the entries and the workplace its facts point at already kept.
 */
abstract class ExperienceFactRepositoryConformance : StringSpec() {
    protected abstract suspend fun fresh(): Subject

    interface Subject {
        val facts: ExperienceFactRepository
        val entries: ExperienceEntryRepository
        val workplaces: WorkplaceRepository
        val transactions: TransactionRunner
    }

    private suspend fun <T> Subject.inOwn(call: () -> T): T = transactions.inTransaction { Verdict.Commit(call()) }

    private suspend fun prepared(): Subject {
        val subject = fresh()
        subject.inOwn {
            subject.entries.save(typed(ADA_ENTRY, ADA))
            subject.entries.save(typed(OTHER_ENTRY, OTHER))
            subject.workplaces.save(Workplace.restore(ADA_WORKPLACE, ADA, "Acme", null, WorkPeriod(null, null)))
        }
        return subject
    }

    init {
        "gives back a saved fact with its lists and its quotes in their order" {
            val subject = prepared()

            subject.inOwn { subject.facts.save(listOf(fullFact())) }

            subject.inOwn { subject.facts.find(QUEUE) } shouldBe fullFact()
        }

        "keeps a fact with no workplace, figures, technologies or skills" {
            val subject = prepared()
            val bare = bareFact(SMALLER, ADA, ADA_ENTRY)

            subject.inOwn { subject.facts.save(listOf(bare)) }

            subject.inOwn { subject.facts.find(SMALLER) } shouldBe bare
        }

        "keeps several facts saved at once" {
            val subject = prepared()
            val both = listOf(fullFact(), bareFact(SMALLER, ADA, ADA_ENTRY))

            subject.inOwn { subject.facts.save(both) }

            subject.inOwn { subject.facts.liveOfAccount(ADA) } shouldContainExactlyInAnyOrder both
        }

        "keeps the workplace a fact was placed at later" {
            val subject = prepared()
            val unplaced = bareFact(SMALLER, ADA, ADA_ENTRY)
            subject.inOwn { subject.facts.save(listOf(unplaced)) }

            subject.inOwn { subject.facts.save(listOf(unplaced.placedAt(ADA_WORKPLACE))) }

            subject.inOwn { subject.facts.find(SMALLER) } shouldBe unplaced.placedAt(ADA_WORKPLACE)
        }

        "keeps a replaced fact findable and no longer live" {
            val subject = prepared()
            val replacement = bareFact(SMALLER, ADA, ADA_ENTRY)
            val replaced = fullFact().replacedBy(SMALLER)
            subject.inOwn { subject.facts.save(listOf(fullFact())) }

            subject.inOwn { subject.facts.save(listOf(replacement, replaced)) }

            subject.inOwn { subject.facts.find(QUEUE) } shouldBe replaced
            subject.inOwn { subject.facts.liveOfAccount(ADA) } shouldContainExactlyInAnyOrder listOf(replacement)
        }

        "finds nothing under an id that was never saved" {
            val subject = prepared()

            subject.inOwn { subject.facts.find(QUEUE) } shouldBe null
        }

        "takes an empty list as nothing to keep" {
            val subject = prepared()

            subject.inOwn { subject.facts.save(emptyList()) }

            subject.inOwn { subject.facts.liveOfAccount(ADA) }.shouldBeEmpty()
        }

        "lists only the facts of the account it is asked about" {
            val subject = prepared()
            val ours = bareFact(QUEUE, ADA, ADA_ENTRY)

            subject.inOwn { subject.facts.save(listOf(ours, bareFact(THEIRS, OTHER, OTHER_ENTRY))) }

            subject.inOwn { subject.facts.liveOfAccount(ADA) } shouldContainExactlyInAnyOrder listOf(ours)
        }

        "answers zero as the revision of an account that never advanced it" {
            val subject = prepared()

            subject.inOwn { subject.facts.revisionOf(ADA) } shouldBe 0L
        }

        "raises the revision by one each time, for that account only" {
            val subject = prepared()

            subject.inOwn { subject.facts.advanceRevision(ADA) } shouldBe 1L
            subject.inOwn { subject.facts.advanceRevision(ADA) } shouldBe 2L

            subject.inOwn { subject.facts.revisionOf(ADA) } shouldBe 2L
            subject.inOwn { subject.facts.revisionOf(OTHER) } shouldBe 0L
        }

        "erases only the facts and the revision of the account it is told" {
            val subject = prepared()
            val theirs = bareFact(THEIRS, OTHER, OTHER_ENTRY)
            subject.inOwn {
                subject.facts.save(listOf(fullFact(), theirs))
                subject.facts.advanceRevision(ADA)
                subject.facts.advanceRevision(OTHER)
            }

            subject.inOwn { subject.facts.eraseOf(ADA) }

            subject.inOwn { subject.facts.find(QUEUE) } shouldBe null
            subject.inOwn { subject.facts.revisionOf(ADA) } shouldBe 0L
            subject.inOwn { subject.facts.find(THEIRS) } shouldBe theirs
            subject.inOwn { subject.facts.revisionOf(OTHER) } shouldBe 1L
        }

        "lets the entries and workplaces of an account be erased after its facts" {
            val subject = prepared()
            subject.inOwn { subject.facts.save(listOf(fullFact())) }

            subject.inOwn {
                subject.facts.eraseOf(ADA)
                subject.entries.eraseOf(ADA)
                subject.workplaces.eraseOf(ADA)
            }

            subject.inOwn { subject.entries.ofAccount(ADA) }.shouldBeEmpty()
            subject.inOwn { subject.workplaces.ofAccount(ADA) }.shouldBeEmpty()
        }
    }
}
