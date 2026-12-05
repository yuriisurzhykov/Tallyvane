package tallyvane.resume.infrastructure.persistence.document

import kotlinx.serialization.Serializable

/**
 * The JSON shape of one line of a resume copy: its id and its fact ids as text, its text, and the key of its style.
 */
@Serializable
internal data class StoredResumeLine(val id: String, val text: String, val factIds: List<String>, val style: String) {
    override fun toString(): String = "StoredResumeLine"
}
