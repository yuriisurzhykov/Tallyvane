package tallyvane.journal.contract

/**
 * What a person would call the thing they signed in on, as `sessions` knows it at that moment: the
 * browser and the system in the words the API uses for them, whether it is a phone or a tablet, the name
 * the person gave it, if they did (ADR-095), and the city the sign-in came from, if the network said so.
 *
 * The journal keeps a copy, so a later rename or sign-out of the device changes nothing it said.
 */
public class DeviceFacts(
    private val browser: String,
    private val platform: String,
    private val mobile: Boolean,
    private val name: String?,
    private val city: String?,
) {
    /**
     * Tells [record] what the device is.
     */
    public fun writeTo(record: Record) {
        record.device(browser, platform, mobile, name, city)
    }

    override fun equals(other: Any?): Boolean = other is DeviceFacts &&
        other.browser == browser &&
        other.platform == platform &&
        other.mobile == mobile &&
        other.name == name &&
        other.city == city

    override fun hashCode(): Int = listOf(browser, platform, mobile, name, city).hashCode()

    override fun toString(): String = "DeviceFacts($browser on $platform)"

    /**
     * Whoever keeps a device, told what it is.
     */
    public fun interface Record {
        @Suppress("LongParameterList") // The facts of one device, told to a record all at once.
        public fun device(browser: String, platform: String, mobile: Boolean, name: String?, city: String?)
    }
}
