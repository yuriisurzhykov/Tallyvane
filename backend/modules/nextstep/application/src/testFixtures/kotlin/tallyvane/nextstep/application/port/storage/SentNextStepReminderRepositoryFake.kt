package tallyvane.nextstep.application.port.storage

import tallyvane.nextstep.domain.reminder.NextStepReminderKind
import java.time.LocalDate
import kotlin.uuid.Uuid

/**
 * An in-memory [SentNextStepReminderRepository] for the tests of the use cases. Each record is an account, a kind and a
 * day.
 */
class SentNextStepReminderRepositoryFake : SentNextStepReminderRepository {
    private val kept = mutableSetOf<Triple<Uuid, NextStepReminderKind, LocalDate>>()

    override fun lastSentOn(account: Uuid, kind: NextStepReminderKind): LocalDate? = kept
        .filter { it.first == account && it.second == kind }
        .maxOfOrNull { it.third }

    override fun claim(account: Uuid, kind: NextStepReminderKind, day: LocalDate): Boolean =
        kept.add(Triple(account, kind, day))

    override fun eraseOf(account: Uuid) {
        kept.removeAll { it.first == account }
    }

    override fun toString(): String = "SentNextStepReminderRepositoryFake(${kept.size})"
}
