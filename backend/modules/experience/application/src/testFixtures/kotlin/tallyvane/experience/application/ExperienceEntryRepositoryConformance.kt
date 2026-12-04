package tallyvane.experience.application

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.shouldBe
import tallyvane.experience.application.port.storage.ExperienceEntryRepository
import tallyvane.experience.domain.entry.ExperienceEntry
import tallyvane.experience.domain.entry.ExperienceEntryInputChannel
import tallyvane.experience.domain.entry.ExperienceEntryProcessingState
import tallyvane.platform.kernel.TransactionRunner
import tallyvane.platform.kernel.Verdict
import kotlin.time.Instant
import kotlin.uuid.Uuid

private val ADA: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000a1")
private val OTHER: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000a2")
private val FIRST: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000e1")
private val SECOND: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000e2")
private val THEIRS: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000e3")
private val SAID_AT: Instant = Instant.parse("2026-12-03T09:00:00Z")

private fun entry(
    id: Uuid,
    account: Uuid,
    words: String = "I built the payment queue.",
    channel: ExperienceEntryInputChannel = ExperienceEntryInputChannel.Typed,
) = ExperienceEntry.restore(id, account, words, channel, SAID_AT, ExperienceEntryProcessingState.Processed)

/**
 * What every implementation of [ExperienceEntryRepository] must do, whether it keeps rows in Postgres or in memory.
 */
abstract class ExperienceEntryRepositoryConformance : StringSpec() {
    protected abstract suspend fun fresh(): Subject

    interface Subject {
        val entries: ExperienceEntryRepository
        val transactions: TransactionRunner
    }

    private suspend fun <T> Subject.inOwn(call: () -> T): T = transactions.inTransaction { Verdict.Commit(call()) }

    init {
        "gives back every part of a saved entry, the words letter for letter" {
            val subject = fresh()
            val said = entry(FIRST, ADA, "Я сам предложил очередь.\n  \"Kafka\"", ExperienceEntryInputChannel.Voice)

            subject.inOwn { subject.entries.save(said) }

            subject.inOwn { subject.entries.find(FIRST) } shouldBe said
        }

        "keeps each way the words can come in" {
            val subject = fresh()
            val said = ExperienceEntryInputChannel.entries.mapIndexed { index, channel ->
                entry(Uuid.parse("00000000-0000-7000-8000-00000000f00$index"), ADA, channel = channel)
            }

            subject.inOwn { said.forEach { subject.entries.save(it) } }

            subject.inOwn { subject.entries.ofAccount(ADA) } shouldContainExactlyInAnyOrder said
        }

        "keeps that the words were never read" {
            val subject = fresh()
            val unread = entry(FIRST, ADA).notProcessed()

            subject.inOwn { subject.entries.save(unread) }

            subject.inOwn { subject.entries.find(FIRST) } shouldBe unread
        }

        "finds nothing under an id that was never saved" {
            val subject = fresh()

            subject.inOwn { subject.entries.find(FIRST) } shouldBe null
        }

        "gives back the entries asked for and skips an unknown id" {
            val subject = fresh()
            val first = entry(FIRST, ADA)

            subject.inOwn {
                subject.entries.save(first)
                subject.entries.save(entry(SECOND, ADA))
            }

            subject.inOwn { subject.entries.findAll(listOf(FIRST, THEIRS)) } shouldContainExactlyInAnyOrder
                listOf(first)
        }

        "gives back nothing for no ids" {
            val subject = fresh()
            subject.inOwn { subject.entries.save(entry(FIRST, ADA)) }

            subject.inOwn { subject.entries.findAll(emptyList()) }.shouldBeEmpty()
        }

        "lists only the entries of the account it is asked about" {
            val subject = fresh()
            val ours = entry(FIRST, ADA)

            subject.inOwn {
                subject.entries.save(ours)
                subject.entries.save(entry(THEIRS, OTHER))
            }

            subject.inOwn { subject.entries.ofAccount(ADA) } shouldContainExactlyInAnyOrder listOf(ours)
        }

        "erases only the entries of the account it is told" {
            val subject = fresh()
            val theirs = entry(THEIRS, OTHER)
            subject.inOwn {
                subject.entries.save(entry(FIRST, ADA))
                subject.entries.save(theirs)
            }

            subject.inOwn { subject.entries.eraseOf(ADA) }

            subject.inOwn { subject.entries.ofAccount(ADA) }.shouldBeEmpty()
            subject.inOwn { subject.entries.find(THEIRS) } shouldBe theirs
        }
    }
}
