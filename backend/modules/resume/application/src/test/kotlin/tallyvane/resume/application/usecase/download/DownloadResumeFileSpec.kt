package tallyvane.resume.application.usecase.download

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import tallyvane.platform.kernel.TransactionRunnerFake
import tallyvane.resume.application.flow.ResumeFileRendering
import tallyvane.resume.application.model.file.ResumeFileFormat
import tallyvane.resume.application.model.file.ResumeFileReadabilityOutcome
import tallyvane.resume.application.model.file.ResumeFileRenderingOutcome
import tallyvane.resume.application.port.document.ResumeFileReadabilityVerifierFake
import tallyvane.resume.application.port.document.ResumeFileRenderer
import tallyvane.resume.application.port.document.ResumeFileRendererFake
import tallyvane.resume.application.port.storage.FrozenResumeSnapshotRepositoryFake
import tallyvane.resume.application.port.storage.ResumeRepositoryFake
import tallyvane.resume.domain.line.ResumeLine
import tallyvane.resume.domain.line.ResumeLineWritingStyle
import tallyvane.resume.domain.resume.Resume
import tallyvane.resume.domain.resume.ResumeContent
import tallyvane.resume.domain.resume.ResumeKey
import tallyvane.resume.domain.resume.ResumeSection
import tallyvane.resume.domain.resume.ResumeTemplate
import tallyvane.resume.domain.snapshot.FrozenResumeSnapshot
import tallyvane.resume.domain.snapshot.ResumeDocument
import tallyvane.resume.domain.snapshot.ResumeHeaderContacts
import tallyvane.resumecontacts.contract.model.ResumeContactDetailsView
import tallyvane.resumecontacts.contract.query.ResumeContactDetailsQuery
import kotlin.time.Instant
import kotlin.uuid.Uuid

private val ADA: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000a1")
private val EVE: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000e1")
private val VACANCY: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000b1")
private val RESUME_ID: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000e0")
private val SECTION_ID: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000c1")
private val LINE_ID: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000d1")
private val FACT_ID: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000f1")
private val NOW: Instant = Instant.parse("2026-12-04T10:00:00Z")
private val PDF_BYTES = byteArrayOf(0x25, 0x50, 0x44, 0x46)
private val WORD_BYTES = byteArrayOf(0x50, 0x4B, 0x03, 0x04)
private const val WORD_CONTENT_TYPE =
    "application/vnd.openxmlformats-officedocument.wordprocessingml.document"

/**
 * The download of a resume: every outcome, the copy of a frozen resume, the accounts that may not see each other's
 * resumes, and the rule that nothing is committed and no file is kept.
 */
class DownloadResumeFileSpec : StringSpec() {
    private class ContactsOf(private val details: ResumeContactDetailsView) : ResumeContactDetailsQuery {
        override fun contactDetailsOf(account: Uuid): ResumeContactDetailsView = details

        override fun toString(): String = "ContactsOf"
    }

    private class Fixture(
        contactDetails: ResumeContactDetailsView = contactsNamed(null),
        pdfOutcome: ResumeFileRenderingOutcome = ResumeFileRenderingOutcome.Rendered(PDF_BYTES, 1),
        wordOutcome: ResumeFileRenderingOutcome = ResumeFileRenderingOutcome.Rendered(WORD_BYTES, null),
        private val verifierOutcome: ResumeFileReadabilityOutcome = ResumeFileReadabilityOutcome.Readable(),
    ) {
        val resumes = ResumeRepositoryFake()
        val snapshots = FrozenResumeSnapshotRepositoryFake()
        val transactions = TransactionRunnerFake()
        val pdf = ResumeFileRendererFake(ResumeFileFormat.Pdf, pdfOutcome)
        val word = ResumeFileRendererFake(ResumeFileFormat.Word, wordOutcome)
        private val contacts = ContactsOf(contactDetails)

        fun useCase(
            renderers: List<ResumeFileRenderer> = listOf(pdf, word),
        ): DownloadResumeFileUseCase.DownloadResumeFile = DownloadResumeFileUseCase.DownloadResumeFile(
            resumes,
            snapshots,
            contacts,
            ResumeFileRendering(renderers, ResumeFileReadabilityVerifierFake(verifierOutcome)),
            transactions,
        )

        fun keepResume(frozen: Boolean = false) {
            val resume = Resume.built(ResumeKey(RESUME_ID, ADA, VACANCY), CONTENT, NOW)
            resumes.save(if (frozen) resume.frozen(NOW) else resume)
        }

        fun keepCopy(account: Uuid, name: String) {
            snapshots.save(FrozenResumeSnapshot.made(account, VACANCY, documentNamed(name), NOW))
        }

        fun endings(): List<TransactionRunnerFake.Ending> = transactions.endings
    }

    companion object {
        private val SECTION = ResumeSection(
            SECTION_ID,
            null,
            "Globex",
            "2021-03 - 2023-06",
            listOf(
                ResumeLine(
                    LINE_ID,
                    "Built the billing service in Kotlin",
                    listOf(FACT_ID),
                    ResumeLineWritingStyle.Verbatim,
                ),
            ),
        )
        private val CONTENT = ResumeContent("Senior Developer", listOf("Kotlin"), listOf(SECTION))

        fun contactsNamed(name: String?): ResumeContactDetailsView =
            ResumeContactDetailsView(name, null, null, null, null, null, null)

        fun documentNamed(name: String?): ResumeDocument = ResumeDocument(
            ResumeHeaderContacts(name, null, null, null, null, null, null),
            "Senior Developer",
            listOf("Kotlin"),
            listOf(SECTION),
            ResumeTemplate.Plain,
        )

        fun request(format: String, account: Uuid = ADA): DownloadResumeFileRequest =
            DownloadResumeFileRequest(account, VACANCY, format)
    }

    init {
        "downloads a built resume as a PDF named after the person" {
            val fixture = Fixture(contactDetails = contactsNamed("Ada Lovelace"))
            fixture.keepResume()

            fixture.useCase().download(request("pdf")) shouldBe
                DownloadResumeFileOutcome.Ready("Ada_Lovelace.pdf", "application/pdf", PDF_BYTES)
        }

        "downloads the same resume as a Word file" {
            val fixture = Fixture(contactDetails = contactsNamed("Ada Lovelace"))
            fixture.keepResume()

            fixture.useCase().download(request("word")) shouldBe
                DownloadResumeFileOutcome.Ready("Ada_Lovelace.docx", WORD_CONTENT_TYPE, WORD_BYTES)
        }

        "renders the current contact details into a resume that is not frozen" {
            val fixture = Fixture(contactDetails = contactsNamed("Ada Lovelace"))
            fixture.keepResume()

            fixture.useCase().download(request("pdf"))

            fixture.pdf.documents.single().header.name shouldBe "Ada Lovelace"
        }

        "refuses an unknown format and opens no transaction" {
            val fixture = Fixture()
            fixture.keepResume()

            fixture.useCase().download(request("odt")) shouldBe DownloadResumeFileOutcome.Failed.UnknownFormat()
            fixture.endings() shouldBe emptyList()
        }

        "says the resume is not built yet when none was built for the vacancy" {
            val fixture = Fixture()

            fixture.useCase().download(request("pdf")) shouldBe DownloadResumeFileOutcome.Failed.NotBuiltYet()
        }

        "treats another account's resume as not built yet" {
            val fixture = Fixture()
            fixture.keepResume()

            fixture.useCase().download(request("pdf", EVE)) shouldBe DownloadResumeFileOutcome.Failed.NotBuiltYet()
            fixture.pdf.documents shouldBe emptyList()
        }

        "renders a frozen resume from its copy, not from the current contact details" {
            val fixture = Fixture(contactDetails = contactsNamed("Current Person"))
            fixture.keepResume(frozen = true)
            fixture.keepCopy(ADA, "Snapshot Person")

            fixture.useCase().download(request("pdf")) shouldBe
                DownloadResumeFileOutcome.Ready("Snapshot_Person.pdf", "application/pdf", PDF_BYTES)
            fixture.pdf.documents.single().header.name shouldBe "Snapshot Person"
        }

        "does not take the copy of another account for a frozen resume" {
            val fixture = Fixture()
            fixture.keepResume(frozen = true)
            fixture.keepCopy(EVE, "Eve Other")

            fixture.useCase().download(request("pdf")) shouldBe DownloadResumeFileOutcome.Failed.RenderingFailed()
        }

        "says the rendering failed when a frozen resume has no copy" {
            val fixture = Fixture()
            fixture.keepResume(frozen = true)

            fixture.useCase().download(request("pdf")) shouldBe DownloadResumeFileOutcome.Failed.RenderingFailed()
        }

        "says the rendering failed when no renderer makes the format" {
            val fixture = Fixture()
            fixture.keepResume()

            fixture.useCase(listOf(fixture.word)).download(request("pdf")) shouldBe
                DownloadResumeFileOutcome.Failed.RenderingFailed()
        }

        "says the rendering failed when the renderer gives a failure" {
            val fixture = Fixture(pdfOutcome = ResumeFileRenderingOutcome.Failed("typst exited with 1"))
            fixture.keepResume()

            fixture.useCase().download(request("pdf")) shouldBe DownloadResumeFileOutcome.Failed.RenderingFailed()
        }

        "does not hand out a PDF whose lines cannot be read back" {
            val fixture = Fixture(verifierOutcome = ResumeFileReadabilityOutcome.Unreadable(listOf("line")))
            fixture.keepResume()

            fixture.useCase().download(request("pdf")) shouldBe DownloadResumeFileOutcome.Failed.RenderingFailed()
        }

        "hands out a Word file without reading it back" {
            val fixture = Fixture(verifierOutcome = ResumeFileReadabilityOutcome.Unreadable(listOf("line")))
            fixture.keepResume()

            fixture.useCase().download(request("word")) shouldBe
                DownloadResumeFileOutcome.Ready("resume.docx", WORD_CONTENT_TYPE, WORD_BYTES)
        }

        "names the file resume.pdf when there are no contact details" {
            val fixture = Fixture(contactDetails = contactsNamed(null))
            fixture.keepResume()

            fixture.useCase().download(request("pdf")) shouldBe
                DownloadResumeFileOutcome.Ready("resume.pdf", "application/pdf", PDF_BYTES)
        }

        "names the file resume.pdf when the name is blank" {
            val fixture = Fixture(contactDetails = contactsNamed("   "))
            fixture.keepResume()

            fixture.useCase().download(request("pdf")) shouldBe
                DownloadResumeFileOutcome.Ready("resume.pdf", "application/pdf", PDF_BYTES)
        }

        "replaces spaces, quotes, slashes and line breaks in the name with underscores" {
            val fixture = Fixture(contactDetails = contactsNamed("  Ada \"The\"\nLovelace\t/x  "))
            fixture.keepResume()

            fixture.useCase().download(request("pdf")) shouldBe
                DownloadResumeFileOutcome.Ready("Ada__The__Lovelace__x.pdf", "application/pdf", PDF_BYTES)
        }

        "drops control and direction characters from the name" {
            val fixture = Fixture(contactDetails = contactsNamed("Ada\u0007${Char(0x202E)}Name"))
            fixture.keepResume()

            fixture.useCase().download(request("pdf")) shouldBe
                DownloadResumeFileOutcome.Ready("AdaName.pdf", "application/pdf", PDF_BYTES)
        }

        "commits nothing when a file is downloaded" {
            val fixture = Fixture()
            fixture.keepResume()

            fixture.useCase().download(request("pdf"))

            fixture.endings() shouldBe listOf(TransactionRunnerFake.Ending.RolledBack)
        }

        "renders after the read transaction has ended" {
            val fixture = Fixture()
            fixture.keepResume()
            val endingsSeen = mutableListOf<Int>()
            val probe = object : ResumeFileRenderer {
                override val format = ResumeFileFormat.Pdf

                override suspend fun render(document: ResumeDocument): ResumeFileRenderingOutcome {
                    endingsSeen += fixture.endings().size
                    return ResumeFileRenderingOutcome.Rendered(PDF_BYTES, 1)
                }
            }

            fixture.useCase(listOf(probe)).download(request("pdf"))

            endingsSeen shouldBe listOf(1)
        }

        "shows only the size of the file in its text" {
            DownloadResumeFileOutcome.Ready("Ada_Lovelace.pdf", "application/pdf", PDF_BYTES).toString() shouldBe
                "Ready(${PDF_BYTES.size} bytes)"
        }
    }
}
