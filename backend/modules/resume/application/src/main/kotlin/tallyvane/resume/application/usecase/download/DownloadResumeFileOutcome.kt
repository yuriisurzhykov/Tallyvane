package tallyvane.resume.application.usecase.download

import tallyvane.platform.kernel.Failure

/**
 * What downloading a resume answers: the file, or the reason there is none.
 */
public sealed interface DownloadResumeFileOutcome {
    /**
     * The file of the resume. [fileName] and [bytes] hold the person's name and the text of the resume, so [toString]
     * shows only the size of the file.
     */
    public class Ready(public val fileName: String, public val contentType: String, public val bytes: ByteArray) :
        DownloadResumeFileOutcome {
        override fun equals(other: Any?): Boolean = other is Ready &&
            other.fileName == fileName &&
            other.contentType == contentType &&
            other.bytes.contentEquals(bytes)

        override fun hashCode(): Int = 31 * listOf(fileName, contentType).hashCode() + bytes.contentHashCode()

        override fun toString(): String = "Ready(${bytes.size} bytes)"
    }

    /**
     * The file was not given.
     */
    public sealed interface Failed :
        DownloadResumeFileOutcome,
        Failure {
        /**
         * No resume has been built for the vacancy of the account, or the vacancy is not theirs.
         */
        public class NotBuiltYet : Failed {
            override fun equals(other: Any?): Boolean = other is NotBuiltYet

            override fun hashCode(): Int = NotBuiltYet::class.hashCode()

            override fun toString(): String = "Failed.NotBuiltYet"
        }

        /**
         * The format asked for is not one a resume is downloaded in.
         */
        public class UnknownFormat : Failed {
            override fun equals(other: Any?): Boolean = other is UnknownFormat

            override fun hashCode(): Int = UnknownFormat::class.hashCode()

            override fun toString(): String = "Failed.UnknownFormat"
        }

        /**
         * The file could not be made, or a PDF could not be read back to the text of the resume, or a frozen resume has
         * no copy to make the file from.
         */
        public class RenderingFailed : Failed {
            override fun equals(other: Any?): Boolean = other is RenderingFailed

            override fun hashCode(): Int = RenderingFailed::class.hashCode()

            override fun toString(): String = "Failed.RenderingFailed"
        }
    }
}
