package tallyvane.resume.domain.resume

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldNotContain
import tallyvane.resume.domain.line.ResumeLine
import tallyvane.resume.domain.line.ResumeLineWritingStyle
import kotlin.time.Instant
import kotlin.uuid.Uuid

private val ID: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000a1")
private val ACCOUNT: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000b1")
private val OTHER_ACCOUNT: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000b2")
private val VACANCY: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000c1")
private val WORKPLACE: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000d1")
private val SECTION: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000d2")
private val FRESH_SECTION: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000d3")
private val OTHER_WORKPLACE: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000d4")
private val FIRST_LINE: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000e1")
private val SECOND_LINE: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000e2")
private val FRESH_LINE: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000e3")
private val UNKNOWN_LINE: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000e9")
private val FACT: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000f1")
private val NEW_FACT: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000f2")
private val GONE_FACT: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000f3")
private val BUILT_AT: Instant = Instant.parse("2026-12-04T10:00:00Z")
private val REBUILT_AT: Instant = Instant.parse("2026-12-04T12:00:00Z")
private val FROZEN_AT: Instant = Instant.parse("2026-12-05T10:00:00Z")

private fun resumeKey(): ResumeKey = ResumeKey(ID, ACCOUNT, VACANCY)

private fun lineWith(
    id: Uuid,
    text: String,
    style: ResumeLineWritingStyle = ResumeLineWritingStyle.Verbatim,
): ResumeLine = ResumeLine(id, text, listOf(FACT), style)

private fun builtResume(): Resume {
    val section = ResumeSection(
        SECTION,
        WORKPLACE,
        "Engineer, Acme",
        "2021 - 2023",
        listOf(lineWith(FIRST_LINE, "Built a service"), lineWith(SECOND_LINE, "Ran the team")),
    )
    return Resume.built(resumeKey(), ResumeContent("Engineer", listOf("Kotlin"), listOf(section)), BUILT_AT)
}

private fun contentOf(vararg sections: ResumeSection): ResumeContent =
    ResumeContent("Senior engineer", listOf("Kotlin"), sections.toList())

private fun recordedOf(resume: Resume): List<String> {
    val calls = mutableListOf<String>()
    resume.writeTo(
        object : Resume.Record {
            override fun resume(
                key: ResumeKey,
                headline: String,
                skills: List<String>,
                template: ResumeTemplate,
                builtAt: Instant,
                frozenAt: Instant?,
            ) {
                calls += "resume:${template.key}:${frozenAt != null}"
            }

            override fun section(ordinal: Int, section: ResumeSection) {
                calls += "section:$ordinal"
            }

            override fun line(sectionId: Uuid, ordinal: Int, line: ResumeLine) {
                calls += "line:$ordinal:${line.text}"
            }
        },
    )
    return calls
}

private fun textsOf(resume: Resume): List<String> = recordedOf(resume).filter { it.startsWith("line:") }

private fun sectionIdsOf(resume: Resume): List<Uuid> {
    val ids = mutableListOf<Uuid>()
    resume.writeTo(
        object : Resume.Record {
            override fun resume(
                key: ResumeKey,
                headline: String,
                skills: List<String>,
                template: ResumeTemplate,
                builtAt: Instant,
                frozenAt: Instant?,
            ) = Unit

            override fun section(ordinal: Int, section: ResumeSection) {
                ids += section.id
            }

            override fun line(sectionId: Uuid, ordinal: Int, line: ResumeLine) = Unit
        },
    )
    return ids
}

class ResumeSpec :
    StringSpec(
        {
            "a new resume is in the plain template and is not frozen" {
                recordedOf(builtResume()) shouldBe listOf(
                    "resume:plain:false",
                    "section:0",
                    "line:0:Built a service",
                    "line:1:Ran the team",
                )
            }

            "a chosen template replaces the one before" {
                val chosen = builtResume().templateChosen(ResumeTemplate.Accent).shouldNotBeNull()

                recordedOf(chosen).first() shouldBe "resume:accent:false"
            }

            "a frozen resume refuses a new template and an edited line" {
                val frozen = builtResume().frozen(FROZEN_AT)

                frozen.templateChosen(ResumeTemplate.Compact) shouldBe null
                frozen.lineEdited(lineWith(FIRST_LINE, "Changed", ResumeLineWritingStyle.EditedByPerson)) shouldBe null
                recordedOf(frozen).first() shouldBe "resume:plain:true"
            }

            "an edited line replaces the line of the same id and keeps the order of the lines" {
                val edited = lineWith(FIRST_LINE, "Built a payment service", ResumeLineWritingStyle.EditedByPerson)

                val changed = builtResume().lineEdited(edited).shouldNotBeNull()

                textsOf(changed) shouldBe listOf("line:0:Built a payment service", "line:1:Ran the team")
            }

            "an edit of a line the resume does not have is refused" {
                val stranger = lineWith(UNKNOWN_LINE, "Built nothing", ResumeLineWritingStyle.EditedByPerson)

                builtResume().lineEdited(stranger) shouldBe null
            }

            "a line is found by its id, and an unknown id finds nothing" {
                builtResume().lineOf(SECOND_LINE)?.text shouldBe "Ran the team"
                builtResume().lineOf(UNKNOWN_LINE) shouldBe null
            }

            "a frozen resume can be edited again once it is unfrozen" {
                val thawed = builtResume().frozen(FROZEN_AT).unfrozen()

                thawed.isFrozen() shouldBe false
                recordedOf(thawed.templateChosen(ResumeTemplate.Compact).shouldNotBeNull()).first() shouldBe
                    "resume:compact:false"
            }

            "a resume belongs to the account it was built for only" {
                builtResume().isOf(ACCOUNT) shouldBe true
                builtResume().isOf(OTHER_ACCOUNT) shouldBe false
            }

            "a restored resume keeps the template and the freeze it was saved with" {
                val content = ResumeContent("Engineer", emptyList(), emptyList())
                val restored = Resume.restore(resumeKey(), content, ResumeTemplate.Accent, BUILT_AT, FROZEN_AT)

                recordedOf(restored).first() shouldBe "resume:accent:true"
            }

            "the text of a resume names no words of the person" {
                builtResume().toString() shouldNotContain "Engineer"
                builtResume().toString() shouldNotContain "Built"
            }

            "a fact of a new line is kept on the line" {
                val style = ResumeLineWritingStyle.EditedByPerson
                val edited = ResumeLine(FIRST_LINE, "Built a service", listOf(FACT, NEW_FACT), style)

                builtResume().lineEdited(edited).shouldNotBeNull().lineOf(FIRST_LINE)?.factIds shouldBe
                    listOf(FACT, NEW_FACT)
            }

            "a frozen resume is not rebuilt" {
                builtResume().frozen(FROZEN_AT).rebuiltWith(contentOf(), REBUILT_AT) shouldBe null
            }

            "a rebuild writes the fresh lines and keeps the template" {
                val fresh = ResumeSection(
                    FRESH_SECTION,
                    WORKPLACE,
                    "Engineer, Acme",
                    "2021 - 2023",
                    listOf(lineWith(FRESH_LINE, "Shipped the billing")),
                )
                val accent = builtResume().templateChosen(ResumeTemplate.Accent).shouldNotBeNull()

                val rebuilt = accent.rebuiltWith(contentOf(fresh), REBUILT_AT).shouldNotBeNull()

                recordedOf(rebuilt) shouldBe listOf(
                    "resume:accent:false",
                    "section:0",
                    "line:0:Shipped the billing",
                )
            }

            "a rebuilt section keeps the id of the section it replaces" {
                val fresh = ResumeSection(FRESH_SECTION, WORKPLACE, "Engineer, Acme", "2021 - 2023", emptyList())

                val rebuilt = builtResume().rebuiltWith(contentOf(fresh), REBUILT_AT).shouldNotBeNull()

                sectionIdsOf(rebuilt) shouldBe listOf(SECTION)
            }

            "an edited line takes the place of the fresh line that shares its fact" {
                val edited = lineWith(FIRST_LINE, "Built a payment service", ResumeLineWritingStyle.EditedByPerson)
                val edit = builtResume().lineEdited(edited).shouldNotBeNull()
                val shared = ResumeLine(FRESH_LINE, "Fixed the queue", listOf(FACT), ResumeLineWritingStyle.Verbatim)
                val other = ResumeLine(SECOND_LINE, "Hired people", listOf(NEW_FACT), ResumeLineWritingStyle.Verbatim)
                val lines = listOf(shared, other)
                val fresh = ResumeSection(FRESH_SECTION, WORKPLACE, "Engineer, Acme", "2021 - 2023", lines)

                textsOf(edit.rebuiltWith(contentOf(fresh), REBUILT_AT).shouldNotBeNull()) shouldBe listOf(
                    "line:0:Built a payment service",
                    "line:1:Hired people",
                )
            }

            "an edited line with no fresh counterpart goes to the end of its section" {
                val style = ResumeLineWritingStyle.EditedByPerson
                val edited = ResumeLine(FIRST_LINE, "Led the rewrite", listOf(GONE_FACT), style)
                val edit = builtResume().lineEdited(edited).shouldNotBeNull()
                val fresh = ResumeSection(
                    FRESH_SECTION,
                    WORKPLACE,
                    "Engineer, Acme",
                    "2021 - 2023",
                    listOf(lineWith(FRESH_LINE, "Shipped the billing")),
                )

                textsOf(edit.rebuiltWith(contentOf(fresh), REBUILT_AT).shouldNotBeNull()) shouldBe listOf(
                    "line:0:Shipped the billing",
                    "line:1:Led the rewrite",
                )
            }

            "a section the fresh content lacks stays with only its edited lines" {
                val edited = lineWith(FIRST_LINE, "Built a payment service", ResumeLineWritingStyle.EditedByPerson)
                val edit = builtResume().lineEdited(edited).shouldNotBeNull()
                val elsewhere = ResumeSection(FRESH_SECTION, OTHER_WORKPLACE, "Analyst, Beta", "2024", emptyList())

                val rebuilt = edit.rebuiltWith(contentOf(elsewhere), REBUILT_AT).shouldNotBeNull()

                recordedOf(rebuilt) shouldBe listOf(
                    "resume:plain:false",
                    "section:0",
                    "section:1",
                    "line:0:Built a payment service",
                )
            }

            "a section the fresh content lacks loses the lines nobody edited" {
                val elsewhere = ResumeSection(FRESH_SECTION, OTHER_WORKPLACE, "Analyst, Beta", "2024", emptyList())

                val rebuilt = builtResume().rebuiltWith(contentOf(elsewhere), REBUILT_AT).shouldNotBeNull()

                textsOf(rebuilt).shouldBeEmpty()
            }

            "a fresh line with the id of an edited line does not appear twice" {
                val edited = lineWith(FIRST_LINE, "Built a payment service", ResumeLineWritingStyle.EditedByPerson)
                val edit = builtResume().lineEdited(edited).shouldNotBeNull()
                val clash = ResumeLine(FIRST_LINE, "Fresh text", listOf(NEW_FACT), ResumeLineWritingStyle.Verbatim)
                val fresh = ResumeSection(FRESH_SECTION, WORKPLACE, "Engineer, Acme", "2021 - 2023", listOf(clash))

                textsOf(edit.rebuiltWith(contentOf(fresh), REBUILT_AT).shouldNotBeNull()) shouldBe
                    listOf("line:0:Built a payment service")
            }
        },
    )
