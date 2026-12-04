package tallyvane.journal.domain

/**
 * The device an entry happened on, as it was then: the browser and the system in the words the API uses, whether
 * it is a phone or a tablet, the name its person gave it, and the city it was signed in from, if known.
 *
 * A copy, not a reference: renaming or signing out the device later does not change what the journal said.
 */
public class DeviceLabel(
    private val browser: String,
    private val platform: String,
    private val mobile: Boolean,
    private val name: String?,
    private val city: String?,
) {
    /**
     * Whether [other] is the same kind of device: the same browser, the same system, a phone or not. The name
     * and the city do not count, because a person can change the name and a city changes with the network.
     */
    public fun sameKindAs(other: DeviceLabel): Boolean =
        other.browser == browser && other.platform == platform && other.mobile == mobile

    /**
     * Tells [record] what the device is.
     */
    public fun writeTo(record: Record) {
        record.device(browser, platform, mobile, name, city)
    }

    override fun equals(other: Any?): Boolean = other is DeviceLabel &&
        sameKindAs(other) &&
        other.name == name &&
        other.city == city

    override fun hashCode(): Int = listOf(browser, platform, mobile, name, city).hashCode()

    override fun toString(): String = "DeviceLabel($browser on $platform)"

    /**
     * Whoever keeps a device label, told what it is.
     */
    public fun interface Record {
        @Suppress("LongParameterList") // The facts of one device, told to a record all at once.
        public fun device(browser: String, platform: String, mobile: Boolean, name: String?, city: String?)
    }
}
