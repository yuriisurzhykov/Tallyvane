package tallyvane.nextstep.application.model.reminder

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldNotContain
import tallyvane.nextstep.domain.reminder.NextStepReminderChannel
import tallyvane.nextstep.domain.reminder.NextStepReminderKind
import java.time.ZoneId
import kotlin.time.Instant
import kotlin.uuid.Uuid

private val ADA: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000a1")
private val KYIV: ZoneId = ZoneId.of("Europe/Kyiv")

/**
 * The text of a reminder view must not carry personal data, and its equality must still use every field.
 */
class NextStepReminderViewSpec : StringSpec() {
    init {
        "toString names only the account, kind and channel, never the company or the interview time" {
            val view = interviewView(company = "Secret Company Ltd", at = Instant.parse("2026-12-04T12:00:00Z"))

            view.toString() shouldBe "NextStepReminderView(account=$ADA, kind=Interview, channel=Telegram)"
            view.toString() shouldNotContain "Secret Company"
            view.toString() shouldNotContain "2026-12-04"
        }

        "equals and hashCode still tell views apart by company and interview time" {
            val first = interviewView(company = "Acme", at = Instant.parse("2026-12-04T12:00:00Z"))
            val sameFacts = interviewView(company = "Acme", at = Instant.parse("2026-12-04T12:00:00Z"))
            val otherCompany = interviewView(company = "Other", at = Instant.parse("2026-12-04T12:00:00Z"))
            val otherTime = interviewView(company = "Acme", at = Instant.parse("2026-12-04T13:00:00Z"))

            first shouldBe sameFacts
            first.hashCode() shouldBe sameFacts.hashCode()
            (first == otherCompany) shouldBe false
            (first == otherTime) shouldBe false
        }
    }

    private fun interviewView(company: String, at: Instant) = NextStepReminderView(
        ADA,
        NextStepReminderKind.Interview,
        NextStepReminderChannel.Telegram,
        company,
        at,
        KYIV,
        null,
    )
}
