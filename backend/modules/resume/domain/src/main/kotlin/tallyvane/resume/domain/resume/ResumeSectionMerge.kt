package tallyvane.resume.domain.resume

/**
 * Merges freshly built sections into the sections a resume already had. A fresh section takes the edited lines of the
 * previous section of the same workplace. A previous section the fresh content no longer has keeps only its edited
 * lines, so the person never loses a line they wrote.
 */
internal class ResumeSectionMerge(private val previous: List<ResumeSection>) {
    /**
     * The fresh sections, each rebuilt over its previous section, then the edited lines of the previous sections the
     * fresh content no longer has.
     */
    fun merge(fresh: List<ResumeSection>): List<ResumeSection> {
        val rebuilt = fresh.map { section ->
            val before = previous.firstOrNull { it.workplaceId == section.workplaceId }
            before?.let { section.rebuiltOver(it) } ?: section
        }
        val leftEdited = previous
            .filter { before -> fresh.none { it.workplaceId == before.workplaceId } }
            .map { it.editedOnly() }
            .filter { it.lines.isNotEmpty() }
        return rebuilt + leftEdited
    }
}
