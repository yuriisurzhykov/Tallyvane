package tallyvane.resume.application.usecase.download

import kotlin.uuid.Uuid

/**
 * Asks for the resume of the vacancy [vacancyId] of [account] as a file. [format] is the format as the API spells it,
 * such as `pdf` or `word`.
 */
public class DownloadResumeFileRequest(
    public val account: Uuid,
    public val vacancyId: Uuid,
    public val format: String,
) {
    override fun equals(other: Any?): Boolean = other is DownloadResumeFileRequest &&
        other.account == account &&
        other.vacancyId == vacancyId &&
        other.format == format

    override fun hashCode(): Int = listOf(account, vacancyId, format).hashCode()

    override fun toString(): String = "DownloadResumeFileRequest($vacancyId)"
}
