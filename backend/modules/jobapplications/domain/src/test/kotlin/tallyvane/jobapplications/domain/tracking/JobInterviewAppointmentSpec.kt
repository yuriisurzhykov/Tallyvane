package tallyvane.jobapplications.domain.tracking

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import java.time.ZoneId
import kotlin.time.Duration.Companion.days
import kotlin.time.Instant

private fun kyivAppointment(): JobInterviewAppointment =
    JobInterviewAppointment(Instant.parse("2026-12-03T22:30:00Z"), ZoneId.of("Europe/Kyiv"))

class JobInterviewAppointmentSpec :
    StringSpec(
        {
            "an interview counts as today in its own zone, even when it is another day in UTC" {
                // 00:30 on 4 December in Kyiv is 22:30 on 3 December in UTC.
                val appointment = kyivAppointment()

                appointment.isOnTheDayOf(Instant.parse("2026-12-03T23:00:00Z")) shouldBe true
            }

            "an interview is not today once now is the next day in its zone" {
                val appointment = kyivAppointment()

                appointment.isOnTheDayOf(Instant.parse("2026-12-03T22:30:00Z") + 1.days) shouldBe false
            }
        },
    )
