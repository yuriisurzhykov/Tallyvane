package tallyvane.vacancies.application.model

/**
 * What reading a vacancy page came to: the text it shows, with the link it was read from, or a refusal to read it.
 */
public sealed interface VacancyPageOutcome {
    /**
     * The page was read, and [text] is what a person sees on it.
     */
    public class Read(public val text: String, public val link: String) : VacancyPageOutcome {
        override fun equals(other: Any?): Boolean = other is Read && other.text == text && other.link == link

        override fun hashCode(): Int = listOf(text, link).hashCode()

        override fun toString(): String = "VacancyPageOutcome.Read(${text.length} characters)"
    }

    /**
     * The page could not be read: a refused address, a missing page, or no text on it.
     */
    public class Unreadable : VacancyPageOutcome {
        override fun equals(other: Any?): Boolean = other is Unreadable

        override fun hashCode(): Int = Unreadable::class.hashCode()

        override fun toString(): String = "VacancyPageOutcome.Unreadable"
    }
}
