package tallyvane.resume.web.request

import kotlinx.serialization.Serializable

/**
 * The body of `POST /resumes`: the vacancy whose resume is to be built. It is read as text, so a value that is not an
 * identifier is answered as a missing vacancy and not as a malformed body.
 */
@Serializable
internal class TailoredResumeBuildHttpRequest(val vacancyId: String) {
    override fun toString(): String = "TailoredResumeBuildHttpRequest"
}
