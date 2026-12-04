package tallyvane.resume.domain.line

/**
 * Who wrote a resume line. [key] is how storage and the API both spell the style.
 */
public enum class ResumeLineWritingStyle(public val key: String) {
    Verbatim("verbatim"),
    RewrittenByModel("rewritten_by_model"),
    Templated("templated"),
    EditedByPerson("edited_by_person"),
    ;

    public companion object {
        /**
         * The style spelled [key], or null for a key no style has.
         */
        public fun keyed(key: String): ResumeLineWritingStyle? = entries.firstOrNull { it.key == key }
    }
}
