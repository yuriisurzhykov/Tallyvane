package tallyvane.platform.worddocument.poi

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import tallyvane.platform.worddocument.WordDocumentExtractionOutcome
import tallyvane.platform.worddocument.WordDocumentParagraph
import tallyvane.platform.worddocument.WordParagraphStyle

private val SAMPLE_PARAGRAPHS = listOf(
    WordDocumentParagraph("Sample title", WordParagraphStyle.Title),
    WordDocumentParagraph("Experience", WordParagraphStyle.Heading),
    WordDocumentParagraph("Built the scheduler", WordParagraphStyle.Bullet),
    WordDocumentParagraph("Plain running text", WordParagraphStyle.Body),
)

class ApachePoiWordDocumentWriterSpec :
    StringSpec({
        val writer = ApachePoiWordDocumentWriter()
        val extractor = ApachePoiWordDocumentTextExtractor()

        "writes paragraphs that read back in the same order with the same kinds" {
            val outcome = extractor.extract(writer.write(SAMPLE_PARAGRAPHS))

            outcome.shouldBeInstanceOf<WordDocumentExtractionOutcome.Extracted>().paragraphs shouldBe SAMPLE_PARAGRAPHS
        }

        "writes an empty document that reads back with no paragraphs" {
            val outcome = extractor.extract(writer.write(emptyList()))

            outcome.shouldBeInstanceOf<WordDocumentExtractionOutcome.Extracted>().paragraphs shouldBe emptyList()
        }
    })
