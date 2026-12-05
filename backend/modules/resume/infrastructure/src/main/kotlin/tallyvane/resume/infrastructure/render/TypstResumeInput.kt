package tallyvane.resume.infrastructure.render

import kotlinx.serialization.Serializable

/**
 * The JSON that the Typst templates read as `data.json`: the values to print, in the order the templates print them.
 *
 * A value that is empty stays empty, and the template prints nothing for it. The text is never the markup of the
 * template: a template prints each value as plain text.
 */
@Serializable
internal class TypstResumeInput(
    val name: String,
    val headline: String,
    val contactLine: String,
    val skillLine: String,
    val sections: List<TypstResumeSection>,
) {
    override fun toString(): String = "TypstResumeInput(${sections.size} sections)"
}
