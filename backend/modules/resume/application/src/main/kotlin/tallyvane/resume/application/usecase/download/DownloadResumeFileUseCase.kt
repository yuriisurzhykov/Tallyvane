package tallyvane.resume.application.usecase.download

import tallyvane.platform.kernel.TransactionRunner
import tallyvane.platform.kernel.UseCase
import tallyvane.platform.kernel.Verdict
import tallyvane.resume.application.flow.ResumeFileNaming
import tallyvane.resume.application.flow.ResumeFileRendering
import tallyvane.resume.application.flow.ResumeHeaderContactsFlow
import tallyvane.resume.application.flow.ResumeSnapshotDocumentReader
import tallyvane.resume.application.model.file.ResumeFileFormat
import tallyvane.resume.application.model.file.ResumeFileReadabilityOutcome
import tallyvane.resume.application.model.file.ResumeFileRenderingOutcome
import tallyvane.resume.application.port.storage.FrozenResumeSnapshotRepository
import tallyvane.resume.application.port.storage.ResumeRepository
import tallyvane.resume.domain.snapshot.ResumeDocument
import tallyvane.resume.domain.snapshot.ResumeHeaderContacts
import tallyvane.resumecontacts.contract.query.ResumeContactDetailsQuery
import kotlin.uuid.Uuid

/**
 * Downloads the resume of a vacancy as a file.
 */
public interface DownloadResumeFileUseCase : UseCase {
    /**
     * The file of the resume in the format asked for, or the reason there is none. Nothing is written and nothing is
     * kept: the file is made on each download.
     */
    public suspend fun download(request: DownloadResumeFileRequest): DownloadResumeFileOutcome

    /**
     * Reads the document in one read-only transaction: the resume as it stands with the current contact details, or the
     * copy kept when the application was sent. The file is rendered after that transaction ends, because rendering
     * takes time. A PDF is read back before it is given, so a file whose text cannot be found is never handed out.
     */
    public class DownloadResumeFile(
        private val resumes: ResumeRepository,
        private val snapshots: FrozenResumeSnapshotRepository,
        private val contacts: ResumeContactDetailsQuery,
        private val rendering: ResumeFileRendering,
        private val transactions: TransactionRunner,
    ) : DownloadResumeFileUseCase {
        private val headers = ResumeHeaderContactsFlow()
        private val naming = ResumeFileNaming()

        override suspend fun download(request: DownloadResumeFileRequest): DownloadResumeFileOutcome {
            val format = ResumeFileFormat.keyed(request.format)
                ?: return DownloadResumeFileOutcome.Failed.UnknownFormat()
            return when (val reading = transactions.inTransaction { Verdict.Rollback(readingOf(request)) }) {
                is Reading.Missing -> DownloadResumeFileOutcome.Failed.NotBuiltYet()
                is Reading.Broken -> DownloadResumeFileOutcome.Failed.RenderingFailed()
                is Reading.Found -> rendered(format, reading.document)
            }
        }

        private fun readingOf(request: DownloadResumeFileRequest): Reading {
            val resume = resumes.find(request.account, request.vacancyId)
            return when {
                resume == null -> Reading.Missing()
                !resume.isFrozen() -> Reading.Found(resume.documentWith(currentHeader(request.account)))
                else -> copyReading(request)
            }
        }

        private fun copyReading(request: DownloadResumeFileRequest): Reading {
            val copy = snapshots.find(request.account, request.vacancyId)
            return if (copy == null) {
                Reading.Broken()
            } else {
                Reading.Found(ResumeSnapshotDocumentReader().documentOf(copy))
            }
        }

        private fun currentHeader(account: Uuid): ResumeHeaderContacts =
            headers.headerOf(contacts.contactDetailsOf(account))

        private suspend fun rendered(format: ResumeFileFormat, document: ResumeDocument): DownloadResumeFileOutcome {
            val renderer = rendering.rendererFor(format) ?: return DownloadResumeFileOutcome.Failed.RenderingFailed()
            return when (val outcome = renderer.render(document)) {
                is ResumeFileRenderingOutcome.Rendered -> readyOrFailed(format, document, outcome.bytes)
                is ResumeFileRenderingOutcome.Failed -> DownloadResumeFileOutcome.Failed.RenderingFailed()
            }
        }

        private fun readyOrFailed(
            format: ResumeFileFormat,
            document: ResumeDocument,
            bytes: ByteArray,
        ): DownloadResumeFileOutcome = if (format == ResumeFileFormat.Pdf && !isReadable(bytes, document)) {
            DownloadResumeFileOutcome.Failed.RenderingFailed()
        } else {
            DownloadResumeFileOutcome.Ready(
                naming.fileNameOf(document.header.name, format.extension),
                format.contentType,
                bytes,
            )
        }

        private fun isReadable(bytes: ByteArray, document: ResumeDocument): Boolean =
            rendering.verifier.verify(bytes, document.lines()) is ResumeFileReadabilityOutcome.Readable

        override fun toString(): String = "DownloadResumeFile"

        /**
         * What the read transaction found: nothing, a frozen resume with no copy, or the document to render.
         */
        private sealed interface Reading {
            class Missing : Reading {
                override fun equals(other: Any?): Boolean = other is Missing

                override fun hashCode(): Int = Missing::class.hashCode()

                override fun toString(): String = "Reading.Missing"
            }

            class Broken : Reading {
                override fun equals(other: Any?): Boolean = other is Broken

                override fun hashCode(): Int = Broken::class.hashCode()

                override fun toString(): String = "Reading.Broken"
            }

            class Found(val document: ResumeDocument) : Reading {
                override fun equals(other: Any?): Boolean = other is Found && other.document == document

                override fun hashCode(): Int = document.hashCode()

                override fun toString(): String = "Reading.Found"
            }
        }
    }
}
