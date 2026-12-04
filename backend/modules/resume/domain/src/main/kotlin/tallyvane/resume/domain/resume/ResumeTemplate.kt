package tallyvane.resume.domain.resume

/**
 * The layout a resume is written in. [key] is how storage and the API both spell the template.
 */
public enum class ResumeTemplate(public val key: String) {
    Accent("accent"),
    Plain("plain"),
    Compact("compact"),
    ;

    /**
     * Whether applicant tracking systems read this layout reliably: only the plain one, one column in black, does.
     */
    public val suitsApplicantTrackingSystems: Boolean
        get() = this == Plain

    public companion object {
        /**
         * The template spelled [key], or null for a key no template has.
         */
        public fun keyed(key: String): ResumeTemplate? = entries.firstOrNull { it.key == key }
    }
}
