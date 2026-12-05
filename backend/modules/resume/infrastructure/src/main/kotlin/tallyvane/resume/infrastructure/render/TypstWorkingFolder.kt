package tallyvane.resume.infrastructure.render

import tallyvane.resume.domain.resume.ResumeTemplate
import java.nio.charset.StandardCharsets
import java.nio.file.Files
import java.nio.file.Path

/**
 * The temporary folder in which one Typst run works: the input file, the template and the PDF the run writes.
 *
 * The folder holds the personal text of a resume while it exists, so [delete] removes all of it, and the renderer calls
 * it in a `finally` block.
 */
internal class TypstWorkingFolder(val directory: Path) {
    /**
     * Writes [text] as the input file that the template reads as JSON.
     */
    fun writeInput(text: String) {
        Files.writeString(directory.resolve(inputFile), text, StandardCharsets.UTF_8)
    }

    /**
     * Copies the template for [template] from the resources of this module into the folder, and returns its file name.
     */
    fun copyTemplate(template: ResumeTemplate): String {
        val fileName = listOf(template.key, TEMPLATE_EXTENSION).joinToString(".")
        val resource = "$RESOURCE_FOLDER$fileName"
        val stream = checkNotNull(javaClass.classLoader.getResourceAsStream(resource)) {
            "The Typst template resource is missing from the module."
        }
        stream.use { Files.copy(it, directory.resolve(fileName)) }
        return fileName
    }

    /**
     * Deletes the folder with everything in it.
     */
    fun delete() {
        Files.walk(directory).use { paths ->
            paths.sorted(Comparator.reverseOrder()).forEach { Files.delete(it) }
        }
    }

    override fun toString(): String = "TypstWorkingFolder"

    private companion object {
        val inputFile = listOf("data", "json").joinToString(".")
        const val TEMPLATE_EXTENSION = "typ"
        const val RESOURCE_FOLDER = "typst/"
    }
}
