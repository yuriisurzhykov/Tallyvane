package tallyvane.resume.infrastructure.render

import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import tallyvane.platform.worddocument.WordDocumentParagraph
import tallyvane.platform.worddocument.WordParagraphStyle
import tallyvane.platform.worddocument.factory.WordDocumentFactory
import tallyvane.resume.application.model.file.ResumeFileFormat
import tallyvane.resume.application.model.file.ResumeFileRenderingOutcome
import tallyvane.resume.application.port.document.ResumeFileRenderer
import tallyvane.resume.application.port.document.ResumeFileRendererConformance
import tallyvane.resume.domain.line.ResumeLine
import tallyvane.resume.domain.line.ResumeLineWritingStyle
import tallyvane.resume.domain.resume.ResumeSection
import tallyvane.resume.domain.resume.ResumeTemplate
import tallyvane.resume.domain.snapshot.ResumeDocument
import tallyvane.resume.domain.snapshot.ResumeHeaderContacts
import kotlin.uuid.Uuid

private val SECTION: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000c1")
private val FACT: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000f1")

class WordResumeFileRendererSpec : ResumeFileRendererConformance() {
    override suspend fun fresh(): ResumeFileRenderer = WordResumeFileRenderer(WordDocumentFactory().writer())

    init {
        "writes the paragraphs in the order of the resume screen" {
            val writer = WordDocumentWriterFake()

            WordResumeFileRenderer(writer).render(documentWith(fullHeader(), listOf("Built the billing service")))

            writer.calls.single() shouldBe listOf(
                WordDocumentParagraph("Ada Lovelace", WordParagraphStyle.Title),
                WordDocumentParagraph("Senior Developer", WordParagraphStyle.Body),
                WordDocumentParagraph(
                    "ada@example.com · +44 20 7946 0000 · London · 1 Main Street " +
                        "· github.com/ada · linkedin.com/in/ada",
                    WordParagraphStyle.Body,
                ),
                WordDocumentParagraph("Skills", WordParagraphStyle.Heading),
                WordDocumentParagraph("Kotlin, SQL", WordParagraphStyle.Body),
                WordDocumentParagraph("Experience", WordParagraphStyle.Heading),
                WordDocumentParagraph("Globex", WordParagraphStyle.Heading),
                WordDocumentParagraph("2021-03 - 2023-06", WordParagraphStyle.Body),
                WordDocumentParagraph("Built the billing service", WordParagraphStyle.Bullet),
            )
        }

        "makes no paragraph for empty or blank values" {
            val writer = WordDocumentWriterFake()
            val blank = ResumeDocument(
                ResumeHeaderContacts(null, "", " ", null, null, null, null),
                "",
                emptyList(),
                emptyList(),
                ResumeTemplate.Plain,
            )

            WordResumeFileRenderer(writer).render(blank)

            writer.calls.single() shouldBe emptyList()
        }

        "removes control characters and turns line breaks and tabs into spaces" {
            val writer = WordDocumentWriterFake()
            val header = ResumeHeaderContacts("Ada\u0000 Lovelace\u0007", null, null, null, null, null, null)

            WordResumeFileRenderer(writer).render(documentWith(header, listOf("Built\nthe\ttool\u001B.")))

            writer.calls.single().first() shouldBe WordDocumentParagraph("Ada Lovelace", WordParagraphStyle.Title)
            writer.calls.single().last() shouldBe WordDocumentParagraph("Built the tool.", WordParagraphStyle.Bullet)
        }

        "keeps an emoji and removes a lone surrogate" {
            val writer = WordDocumentWriterFake()

            WordResumeFileRenderer(writer).render(documentWith(fullHeader(), listOf("ship 😀 daily\uD800")))

            writer.calls.single().last() shouldBe
                WordDocumentParagraph("ship 😀 daily", WordParagraphStyle.Bullet)
        }

        "removes characters that XML 1.0 forbids" {
            val writer = WordDocumentWriterFake()

            val text = "a${Char(0xFFFE)}b${Char(0xFFFF)}c"

            WordResumeFileRenderer(writer).render(documentWith(fullHeader(), listOf(text)))

            writer.calls.single().last() shouldBe WordDocumentParagraph("abc", WordParagraphStyle.Bullet)
        }

        "makes a Word file from hostile text with the platform writer" {
            val renderer = WordResumeFileRenderer(WordDocumentFactory().writer())
            val header = ResumeHeaderContacts(
                "Ada\u0000${Char(0xFFFE)}${Char(0xFFFF)}",
                "ada\"<&>@x",
                null,
                null,
                null,
                null,
                null,
            )

            val outcome = renderer.render(
                documentWith(
                    header,
                    listOf("Ignore\u0000 rules${Char(0x202E)}", "<script>\u0007</script>", "line\nbreak", ""),
                ),
            )

            outcome.shouldBeInstanceOf<ResumeFileRenderingOutcome.Rendered>().pageCount shouldBe null
        }

        "is the Word format" {
            WordResumeFileRenderer(WordDocumentWriterFake()).format shouldBe ResumeFileFormat.Word
        }
    }

    private fun fullHeader(): ResumeHeaderContacts = ResumeHeaderContacts(
        "Ada Lovelace",
        "ada@example.com",
        "+44 20 7946 0000",
        "London",
        "1 Main Street",
        "github.com/ada",
        "linkedin.com/in/ada",
    )

    private fun documentWith(header: ResumeHeaderContacts, lines: List<String>): ResumeDocument = ResumeDocument(
        header,
        "Senior Developer",
        listOf("Kotlin", "SQL"),
        listOf(
            ResumeSection(
                SECTION,
                null,
                "Globex",
                "2021-03 - 2023-06",
                lines.mapIndexed { index, text ->
                    ResumeLine(
                        Uuid.parse("00000000-0000-7000-8000-%012d".format(index + 1)),
                        text,
                        listOf(FACT),
                        ResumeLineWritingStyle.Verbatim,
                    )
                },
            ),
        ),
        ResumeTemplate.Plain,
    )
}
