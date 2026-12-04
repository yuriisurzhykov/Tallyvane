package tallyvane.nextstep.domain.reminder

import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import java.time.ZoneId
import java.time.ZoneOffset
import kotlin.time.Instant
import kotlin.uuid.Uuid

private val ADA: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000a1")
private val NOW: Instant = Instant.parse("2026-12-04T10:00:00Z")
private val ONE_WEEK_LATER: Instant = Instant.parse("2026-12-11T10:00:00Z")
private val ZONE_KYIV: ZoneId = ZoneOffset.ofHours(2)

private fun choice(
    frequency: NextStepReminderFrequency,
    channel: NextStepReminderChannel = NextStepReminderChannel.InApp,
): NextStepReminderChoice = NextStepReminderChoice(frequency, channel, ZONE_KYIV)

private fun pauseChoice(): NextStepReminderChoice = choice(NextStepReminderFrequency.PausedForAWeek)

/**
 * What the settings wrote to a record, kept for the assertions.
 */
private class WrittenSettings(val choice: NextStepReminderChoice, val pausedUntil: Instant?)

private class SettingsRecorder : NextStepReminderSettings.Record {
    val written = mutableListOf<WrittenSettings>()

    override fun reminder(account: Uuid, choice: NextStepReminderChoice, pausedUntil: Instant?) {
        written += WrittenSettings(choice, pausedUntil)
    }
}

private fun writtenOf(settings: NextStepReminderSettings): WrittenSettings {
    val recorder = SettingsRecorder()
    settings.writeTo(recorder)
    return recorder.written.single()
}

class NextStepReminderSettingsSpec :
    StringSpec(
        {
            "starts with only-when-important in the app, in UTC, and not paused" {
                val written = writtenOf(NextStepReminderSettings.initial(ADA))

                written.choice.frequency shouldBe NextStepReminderFrequency.OnlyWhenImportant
                written.choice.channel shouldBe NextStepReminderChannel.InApp
                written.choice.zone shouldBe ZoneOffset.UTC
                written.pausedUntil shouldBe null
            }

            "takes the frequency, channel and zone of an ordinary choice" {
                val daily = choice(NextStepReminderFrequency.DailyAtNine, NextStepReminderChannel.Telegram)

                val written = writtenOf(NextStepReminderSettings.initial(ADA).changed(daily, NOW))

                written.choice shouldBe daily
                written.pausedUntil shouldBe null
            }

            "pauses for a week and keeps the frequency from before the pause" {
                val settings = NextStepReminderSettings.restore(
                    ADA,
                    choice(NextStepReminderFrequency.DailyAtNine),
                    null,
                )

                val written = writtenOf(settings.changed(pauseChoice(), NOW))

                written.pausedUntil shouldBe ONE_WEEK_LATER
                written.choice.frequency shouldBe NextStepReminderFrequency.DailyAtNine
            }

            "does not extend a pause that is still running" {
                val paused = NextStepReminderSettings.initial(ADA).changed(pauseChoice(), NOW)

                val again = writtenOf(paused.changed(pauseChoice(), Instant.parse("2026-12-06T10:00:00Z")))

                again.pausedUntil shouldBe ONE_WEEK_LATER
            }

            "starts a new pause when the previous one has already ended" {
                val ended = NextStepReminderSettings.restore(
                    ADA,
                    choice(NextStepReminderFrequency.OnlyWhenImportant),
                    Instant.parse("2026-12-03T00:00:00Z"),
                )

                val written = writtenOf(ended.changed(pauseChoice(), NOW))

                written.pausedUntil shouldBe ONE_WEEK_LATER
            }

            "ends a pause when another frequency is chosen" {
                val paused = NextStepReminderSettings.initial(ADA).changed(pauseChoice(), NOW)

                val written = writtenOf(
                    paused.changed(choice(NextStepReminderFrequency.DailyAtNine), NOW),
                )

                written.pausedUntil shouldBe null
                written.choice.frequency shouldBe NextStepReminderFrequency.DailyAtNine
            }

            "refuses to restore a pause as the stored frequency" {
                shouldThrow<IllegalArgumentException> {
                    NextStepReminderSettings.restore(ADA, pauseChoice(), null)
                }
            }

            "is the same setting when restored from what it wrote" {
                val settings = NextStepReminderSettings.initial(ADA).changed(
                    choice(NextStepReminderFrequency.DailyAtNine, NextStepReminderChannel.Telegram),
                    NOW,
                )
                val written = writtenOf(settings)

                NextStepReminderSettings.restore(ADA, written.choice, written.pausedUntil) shouldBe settings
            }

            "belongs only to the account it was made for" {
                NextStepReminderSettings.initial(ADA).isOf(ADA) shouldBe true
                NextStepReminderSettings.initial(ADA).isOf(Uuid.NIL) shouldBe false
            }
        },
    )
