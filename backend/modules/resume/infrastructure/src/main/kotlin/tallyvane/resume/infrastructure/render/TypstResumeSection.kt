package tallyvane.resume.infrastructure.render

import kotlinx.serialization.Serializable

/**
 * One section in the JSON that the Typst templates read: its heading, its period and the lines said about it.
 */
@Serializable
internal class TypstResumeSection(val heading: String, val period: String, val lines: List<String>) {
    override fun toString(): String = "TypstResumeSection(${lines.size} lines)"
}
