package tallyvane.nextstep.application.port.storage

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import tallyvane.nextstep.domain.reminder.NextStepReminderKind
import tallyvane.platform.kernel.TransactionRunner
import tallyvane.platform.kernel.Verdict
import java.time.LocalDate
import kotlin.uuid.Uuid

private val ADA: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000a1")
private val GRACE: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000a2")
private val MONDAY: LocalDate = LocalDate.of(2026, 12, 4)
private val TUESDAY: LocalDate = LocalDate.of(2026, 12, 5)

/**
 * The behaviour every sent-reminder repository shows. The in-memory fake and the Postgres adapter both pass it.
 */
abstract class SentNextStepReminderRepositoryConformance : StringSpec() {
    protected abstract suspend fun fresh(): Subject

    interface Subject {
        val sent: SentNextStepReminderRepository
        val transactions: TransactionRunner
    }

    private suspend fun <T> Subject.inOwn(call: () -> T): T = transactions.inTransaction { Verdict.Commit(call()) }

    init {
        "records a day once for each kind" {
            val subject = fresh()
            subject.inOwn { subject.sent.claim(ADA, NextStepReminderKind.Question, MONDAY) } shouldBe true
            subject.inOwn { subject.sent.claim(ADA, NextStepReminderKind.Question, MONDAY) } shouldBe false
        }

        "counts the kinds apart, so one day carries one reminder of each" {
            val subject = fresh()
            subject.inOwn { subject.sent.claim(ADA, NextStepReminderKind.Question, MONDAY) } shouldBe true
            subject.inOwn { subject.sent.claim(ADA, NextStepReminderKind.Interview, MONDAY) } shouldBe true
        }

        "answers the latest day of the kind asked for" {
            val subject = fresh()
            subject.inOwn { subject.sent.claim(ADA, NextStepReminderKind.Question, MONDAY) }
            subject.inOwn { subject.sent.claim(ADA, NextStepReminderKind.Question, TUESDAY) }
            subject.inOwn { subject.sent.claim(ADA, NextStepReminderKind.Interview, TUESDAY) }
            subject.inOwn { subject.sent.lastSentOn(ADA, NextStepReminderKind.Question) } shouldBe TUESDAY
            subject.inOwn { subject.sent.lastSentOn(GRACE, NextStepReminderKind.Question) } shouldBe null
        }

        "forgets the records of one account and keeps the others" {
            val subject = fresh()
            subject.inOwn { subject.sent.claim(ADA, NextStepReminderKind.Question, MONDAY) }
            subject.inOwn { subject.sent.claim(GRACE, NextStepReminderKind.Question, MONDAY) }
            subject.inOwn { subject.sent.eraseOf(ADA) }
            subject.inOwn { subject.sent.lastSentOn(ADA, NextStepReminderKind.Question) } shouldBe null
            subject.inOwn { subject.sent.lastSentOn(GRACE, NextStepReminderKind.Question) } shouldBe MONDAY
        }
    }
}
