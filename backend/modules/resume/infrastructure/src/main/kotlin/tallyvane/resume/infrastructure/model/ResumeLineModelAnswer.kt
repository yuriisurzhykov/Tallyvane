package tallyvane.resume.infrastructure.model

import kotlinx.serialization.Serializable

/**
 * One line as the specs answer it: its text and the short ids of the facts it rests on. Both come from the model, so
 * neither appears in [toString].
 */
@Serializable
internal data class ResumeLineModelAnswer(val text: String, val facts: List<String>) {
    override fun toString(): String = "ResumeLineModelAnswer(${facts.size})"
}
