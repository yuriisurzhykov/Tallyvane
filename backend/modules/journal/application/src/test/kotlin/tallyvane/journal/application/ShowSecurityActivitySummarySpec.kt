package tallyvane.journal.application

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import tallyvane.identity.contract.AccountId
import tallyvane.journal.domain.DeviceLabel
import tallyvane.journal.domain.Entry
import tallyvane.platform.kernel.ClockFake
import tallyvane.platform.kernel.TransactionRunnerFake
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Instant
import kotlin.uuid.Uuid

private val ME = AccountId(Uuid.parse("0199a000-0000-7000-8000-000000000001"))
private val SOMEONE_ELSE = AccountId(Uuid.parse("0199a000-0000-7000-8000-000000000002"))
private val NOW = Instant.parse("2026-10-06T09:00:00Z")
private val INSIDE = NOW - 30.days
private val OUTSIDE = INSIDE - 1.milliseconds
private val DEVICE = DeviceLabel("chrome", "windows", false, "Work", "Seattle")

class ShowSecurityActivitySummarySpec :
    StringSpec(
        {
            "counts the notable entries of the account over the last thirty days" {
                val entries = EntriesFake()
                entries.add(Entry.totpTurnedOff(ME.value, NOW, null))
                entries.add(Entry.guessingStopped(ME.value, NOW))
                entries.add(Entry.totpTurnedOn(ME.value, NOW, null))

                val outcome = summary(entries, ME)

                outcome shouldBe ShowSecurityActivitySummaryOutcome.Summarized(notableCount = 2, days = 30)
            }

            "does not count an entry that is not notable" {
                val entries = EntriesFake()
                entries.add(Entry.totpTurnedOn(ME.value, NOW, null))
                entries.add(Entry.recoveryCodesReissued(ME.value, NOW, null))

                summary(entries, ME) shouldBe ShowSecurityActivitySummaryOutcome.Summarized(notableCount = 0, days = 30)
            }

            "counts a sign-in only when it is the first from its kind of device" {
                val entries = EntriesFake()
                entries.add(Entry.signedIn(ME.value, NOW, SESSION, DEVICE, firstFromDevice = true))
                entries.add(Entry.signedIn(ME.value, NOW, SESSION, DEVICE, firstFromDevice = false))

                summary(entries, ME) shouldBe ShowSecurityActivitySummaryOutcome.Summarized(notableCount = 1, days = 30)
            }

            "counts an entry exactly thirty days old and not one a millisecond older" {
                val entries = EntriesFake()
                entries.add(Entry.guessingStopped(ME.value, OUTSIDE))
                entries.add(Entry.guessingStopped(ME.value, INSIDE))

                summary(entries, ME) shouldBe ShowSecurityActivitySummaryOutcome.Summarized(notableCount = 1, days = 30)
            }

            "does not count the entries of another account" {
                val entries = EntriesFake()
                entries.add(Entry.guessingStopped(SOMEONE_ELSE.value, NOW))

                summary(entries, ME) shouldBe ShowSecurityActivitySummaryOutcome.Summarized(notableCount = 0, days = 30)
            }

            "reads in one transaction and commits it once" {
                val transactions = TransactionRunnerFake()

                ShowSecurityActivitySummaryUseCase.ShowSecurityActivitySummary(
                    EntriesFake(),
                    transactions,
                    ClockFake(NOW),
                ).summarize(ME)

                transactions.endings.count { it == TransactionRunnerFake.Ending.Committed } shouldBe 1
            }
        },
    )

private val SESSION = Uuid.parse("0199a000-0000-7000-8000-0000000000a1")

private suspend fun summary(entries: EntriesFake, account: AccountId): ShowSecurityActivitySummaryOutcome =
    ShowSecurityActivitySummaryUseCase.ShowSecurityActivitySummary(entries, TransactionRunnerFake(), ClockFake(NOW))
        .summarize(account)
