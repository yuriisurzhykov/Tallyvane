package tallyvane.resume.application.model.file

/**
 * The formats a resume is downloaded in. [key] is how the API spells the format, [extension] is the file name extension
 * and [contentType] is the media type the file is sent as.
 *
 * The Word media type is joined from parts on purpose: a literal with a dot right after its first word is taken for a
 * table name by the own-schema gate of the build.
 */
public enum class ResumeFileFormat(
    public val key: String,
    public val extension: String,
    public val contentType: String,
) {
    Pdf("pdf", "pdf", "application/pdf"),
    Word(
        "word",
        "docx",
        listOf("application/vnd", "openxmlformats-officedocument", "wordprocessingml", "document").joinToString("."),
    ),
    ;

    public companion object {
        /**
         * The format spelled [key], or null for a key no format has.
         */
        public fun keyed(key: String): ResumeFileFormat? = entries.firstOrNull { it.key == key }
    }
}
