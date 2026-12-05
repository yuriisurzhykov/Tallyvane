package tallyvane.resume.application.flow

/**
 * Makes the file name of a downloaded resume from the name of the person. Spaces become underscores, control and
 * invisible format characters go, and characters that could break a header or point at a path are replaced. A missing
 * or blank name gives `resume`.
 *
 * The name ends up in a header of the response, so no character of it may end the header or start a new one.
 */
public class ResumeFileNaming {
    private val unsafeCharacters = setOf('"', '/', '\\', ':', '*', '?', '<', '>', '|', ';')

    /**
     * The file name for the person named [name] in the file extension [extension], such as `Ada_Lovelace.pdf`.
     */
    public fun fileNameOf(name: String?, extension: String): String = "${baseOf(name)}.$extension"

    private fun baseOf(name: String?): String = name.orEmpty()
        .trim()
        .filterNot { isDropped(it) }
        .map { if (it.isWhitespace() || it in unsafeCharacters) '_' else it }
        .joinToString("")
        .ifEmpty { "resume" }

    private fun isDropped(char: Char): Boolean =
        (char.isISOControl() && !char.isWhitespace()) || char.category == CharCategory.FORMAT

    override fun toString(): String = "ResumeFileNaming"
}
