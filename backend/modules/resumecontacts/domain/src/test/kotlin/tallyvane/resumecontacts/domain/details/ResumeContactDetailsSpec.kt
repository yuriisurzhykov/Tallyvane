package tallyvane.resumecontacts.domain.details

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldNotContain
import kotlin.uuid.Uuid

private val ADA: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000a1")
private val OTHER: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000a2")
private const val LONGEST_LENGTH = 200
private const val TOO_LONG_LENGTH = 201

private fun fields(
    name: String? = null,
    email: String? = null,
    phone: String? = null,
    city: String? = null,
    address: String? = null,
    github: String? = null,
    linkedin: String? = null,
) = ResumeContactFields(name, email, phone, city, address, github, linkedin)

private class Capturing : ResumeContactDetails.Record {
    val told = mutableListOf<ResumeContactFields>()

    override fun details(account: Uuid, fields: ResumeContactFields) {
        told += fields
    }
}

private fun ResumeContactDetails.fieldsAsTold(): ResumeContactFields {
    val capturing = Capturing()
    writeTo(capturing)
    return capturing.told.single()
}

private fun ResumeContactDetails.reasonsOf(field: String): List<String> =
    violations().filter { it.field == field }.map { it.reason }

class ResumeContactDetailsSpec :
    StringSpec(
        {
            "turns blank and space-only fields into absent ones and trims the rest" {
                val made = ResumeContactDetails.of(
                    ADA,
                    fields(name = "  Ada Lovelace ", email = "   ", phone = "", city = " Berlin"),
                )

                val told = made.fieldsAsTold()

                told.name shouldBe "Ada Lovelace"
                told.email shouldBe null
                told.phone shouldBe null
                told.city shouldBe "Berlin"
            }

            "restores exactly what it is given, without tidying" {
                val restored = ResumeContactDetails.restore(ADA, fields(name = " Ada "))

                restored.fieldsAsTold().name shouldBe " Ada "
            }

            "accepts a field of two hundred characters and refuses one of two hundred and one" {
                ResumeContactDetails.of(ADA, fields(address = "x".repeat(LONGEST_LENGTH))).violations().shouldBeEmpty()

                ResumeContactDetails.of(
                    ADA,
                    fields(address = "x".repeat(TOO_LONG_LENGTH)),
                ).reasonsOf("address") shouldContainExactly listOf("too_long")
            }

            "refuses an email without an at sign and names it" {
                ResumeContactDetails.of(ADA, fields(email = "ada.example.test")).reasonsOf("email") shouldContainExactly
                    listOf("not_an_email")
            }

            "accepts an email with an at sign" {
                ResumeContactDetails.of(ADA, fields(email = "ada@example.test")).violations().shouldBeEmpty()
            }

            "names every violated field with its snake_case name" {
                val made = ResumeContactDetails.of(
                    ADA,
                    fields(name = "x".repeat(TOO_LONG_LENGTH), email = "nope", linkedin = "x".repeat(TOO_LONG_LENGTH)),
                )

                made.violations().map { it.field } shouldContainExactly listOf("name", "email", "linkedin")
            }

            "belongs to the account it was made for and to no other" {
                val made = ResumeContactDetails.of(ADA, fields())

                made.isOf(ADA) shouldBe true
                made.isOf(OTHER) shouldBe false
            }

            "says nothing of the person in its text" {
                val made = ResumeContactDetails.of(ADA, fields(name = "Ada", email = "ada@example.test"))

                made.toString() shouldNotContain "Ada"
                made.fieldsAsTold().toString() shouldNotContain "Ada"
                made.fieldsAsTold().toString() shouldNotContain "example"
            }
        },
    )
