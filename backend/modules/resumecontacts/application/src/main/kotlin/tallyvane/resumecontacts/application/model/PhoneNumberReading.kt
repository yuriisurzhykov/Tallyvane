package tallyvane.resumecontacts.application.model

/**
 * What reading a typed phone number answers: the number in E.164 when it is a valid number that can be kept as it is,
 * or [Unreadable] when it cannot be kept without losing something.
 */
public sealed interface PhoneNumberReading {
    /**
     * A valid number, written in E.164, such as `+12065550100`.
     */
    public class Read(public val international: String) : PhoneNumberReading {
        override fun equals(other: Any?): Boolean = other is Read && other.international == international

        override fun hashCode(): Int = international.hashCode()

        override fun toString(): String = "Read"
    }

    /**
     * The text is not a phone number, is not valid, or carries an extension that E.164 cannot hold.
     */
    public class Unreadable : PhoneNumberReading {
        override fun equals(other: Any?): Boolean = other is Unreadable

        override fun hashCode(): Int = Unreadable::class.hashCode()

        override fun toString(): String = "Unreadable"
    }
}
