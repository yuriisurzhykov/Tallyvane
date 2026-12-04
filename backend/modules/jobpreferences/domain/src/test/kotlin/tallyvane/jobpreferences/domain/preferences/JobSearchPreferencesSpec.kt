package tallyvane.jobpreferences.domain.preferences

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldNotContain
import kotlin.uuid.Uuid

private val ADA: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000a1")
private val OTHER: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000a2")
private const val SALARY = 16_000_000L
private const val MAX_SALARY = 1_000_000_000L
private const val TOO_LONG_ITEM_LENGTH = 101
private const val LONGEST_ITEM_LENGTH = 100

private fun lists(regions: List<String> = emptyList(), positions: List<String> = emptyList()) =
    JobSearchPreferenceLists(regions, positions)

private fun numbered(count: Int): List<String> = (1..count).map { "region $it" }

private fun JobSearchPreferences.reasonsOf(field: String): List<String> =
    violations().filter { it.field == field }.map { it.reason }

class JobSearchPreferencesSpec :
    StringSpec(
        {
            "trims the items, drops the blank ones and keeps the order of the first appearance" {
                val made = JobSearchPreferences.of(
                    ADA,
                    SALARY,
                    lists(regions = listOf("  Berlin ", "", "Lisbon", "   "), positions = listOf("\tAndroid engineer")),
                )

                val record = RecordingRecord()
                made.writeTo(record)

                record.regions shouldContainExactly listOf("Berlin", "Lisbon")
                record.positions shouldContainExactly listOf("Android engineer")
            }

            "drops a repeat ignoring case and keeps the first spelling" {
                val made = JobSearchPreferences.of(
                    ADA,
                    null,
                    lists(regions = listOf("Berlin", "lisbon", "BERLIN", "Lisbon")),
                )

                val record = RecordingRecord()
                made.writeTo(record)

                record.regions shouldContainExactly listOf("Berlin", "lisbon")
            }

            "restores exactly what it is given, without tidying" {
                val restored = JobSearchPreferences.restore(ADA, SALARY, lists(regions = listOf("Berlin", "Berlin")))

                val record = RecordingRecord()
                restored.writeTo(record)

                record.regions shouldContainExactly listOf("Berlin", "Berlin")
            }

            "tells the account and the salary first, then each region, then each position" {
                val made = JobSearchPreferences.of(
                    ADA,
                    SALARY,
                    lists(regions = listOf("Berlin", "Lisbon"), positions = listOf("Android engineer")),
                )

                val record = RecordingRecord()
                made.writeTo(record)

                record.events shouldContainExactly listOf(
                    "preferences:$ADA:$SALARY",
                    "region:Berlin",
                    "region:Lisbon",
                    "position:Android engineer",
                )
            }

            "belongs to the account it was made for and to no other" {
                val made = JobSearchPreferences.of(ADA, SALARY, lists())

                made.isOf(ADA) shouldBe true
                made.isOf(OTHER) shouldBe false
            }

            "has no violation for a salary of one cent, the largest salary, or no salary at all" {
                JobSearchPreferences.of(ADA, 1L, lists()).violations().shouldBeEmpty()
                JobSearchPreferences.of(ADA, MAX_SALARY, lists()).violations().shouldBeEmpty()
                JobSearchPreferences.of(ADA, null, lists()).violations().shouldBeEmpty()
            }

            "refuses a salary of zero, a negative salary and one above the largest" {
                JobSearchPreferences.of(ADA, 0L, lists()).reasonsOf("salary_from_cents") shouldContainExactly
                    listOf("out_of_range")
                JobSearchPreferences.of(ADA, -1L, lists()).reasonsOf("salary_from_cents") shouldContainExactly
                    listOf("out_of_range")
                JobSearchPreferences.of(
                    ADA,
                    MAX_SALARY + 1,
                    lists(),
                ).reasonsOf("salary_from_cents") shouldContainExactly
                    listOf("out_of_range")
            }

            "allows twenty regions and refuses twenty-one, once for the field" {
                JobSearchPreferences.of(ADA, null, lists(regions = numbered(20))).violations().shouldBeEmpty()

                JobSearchPreferences.of(
                    ADA,
                    null,
                    lists(regions = numbered(21)),
                ).reasonsOf("regions") shouldContainExactly
                    listOf("too_many")
            }

            "counts the items after tidying, so duplicates do not make a list too long" {
                val made = JobSearchPreferences.of(ADA, null, lists(regions = numbered(20) + "REGION 1"))

                made.violations().shouldBeEmpty()
            }

            "allows an item of one hundred characters and refuses one of a hundred and one" {
                val longest = "x".repeat(LONGEST_ITEM_LENGTH)
                val tooLong = "x".repeat(TOO_LONG_ITEM_LENGTH)

                JobSearchPreferences.of(ADA, null, lists(positions = listOf(longest))).violations().shouldBeEmpty()
                JobSearchPreferences.of(
                    ADA,
                    null,
                    lists(positions = listOf(tooLong)),
                ).reasonsOf("positions") shouldContainExactly
                    listOf("too_long")
            }

            "measures an item after trimming it" {
                val padded = "  " + "x".repeat(LONGEST_ITEM_LENGTH) + "  "

                JobSearchPreferences.of(ADA, null, lists(positions = listOf(padded))).violations().shouldBeEmpty()
            }

            "reports each reason once for a field, even when both reasons hold" {
                val regions = numbered(21) + "x".repeat(TOO_LONG_ITEM_LENGTH)

                JobSearchPreferences.of(ADA, null, lists(regions = regions)).reasonsOf("regions") shouldContainExactly
                    listOf("too_many", "too_long")
            }

            "names the violated fields with their wire names" {
                val made = JobSearchPreferences.of(
                    ADA,
                    0L,
                    lists(regions = numbered(21), positions = listOf("x".repeat(TOO_LONG_ITEM_LENGTH))),
                )

                made.violations().map { it.field } shouldContainExactly listOf(
                    "salary_from_cents",
                    "regions",
                    "positions",
                )
            }

            "says nothing of the person in its text" {
                val made = JobSearchPreferences.of(ADA, SALARY, lists(regions = listOf("Berlin")))

                made.toString() shouldNotContain "Berlin"
            }
        },
    ) {
    private class RecordingRecord : JobSearchPreferences.Record {
        val events = mutableListOf<String>()
        val regions: List<String> get() = events.filter { it.startsWith("region:") }.map { it.removePrefix("region:") }
        val positions: List<String>
            get() = events.filter { it.startsWith("position:") }.map { it.removePrefix("position:") }

        override fun preferences(account: Uuid, salaryFromCents: Long?) {
            events += "preferences:$account:$salaryFromCents"
        }

        override fun region(name: String) {
            events += "region:$name"
        }

        override fun position(name: String) {
            events += "position:$name"
        }

        override fun toString(): String = "RecordingRecord(${events.size})"
    }
}
