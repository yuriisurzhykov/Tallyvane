package tallyvane.journal.domain

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe

/**
 * Which devices count as the same kind, for "first sign-in from a device".
 */
class DeviceLabelSpec :
    StringSpec(
        {
            "is the same kind when the browser, the system and phone-or-not match, whatever the name and the city" {
                DeviceLabel("chrome", "windows", false, "Work", "Seattle")
                    .sameKindAs(DeviceLabel("chrome", "windows", false, null, "Portland")) shouldBe true
            }

            "is another kind on another browser" {
                DeviceLabel("chrome", "windows", false, null, null)
                    .sameKindAs(DeviceLabel("firefox", "windows", false, null, null)) shouldBe false
            }

            "is another kind on another system" {
                DeviceLabel("chrome", "windows", false, null, null)
                    .sameKindAs(DeviceLabel("chrome", "macos", false, null, null)) shouldBe false
            }

            "is another kind when one is a phone and the other is not" {
                DeviceLabel("chrome", "android", true, null, null)
                    .sameKindAs(DeviceLabel("chrome", "android", false, null, null)) shouldBe false
            }

            "is not equal when only the city differs, and is equal when only the city is the same" {
                DeviceLabel("chrome", "windows", false, "Work", "Seattle") shouldBe
                    DeviceLabel("chrome", "windows", false, "Work", "Seattle")
                DeviceLabel("chrome", "windows", false, "Work", "Seattle") shouldBe
                    DeviceLabel("chrome", "windows", false, "Work", "Seattle")
                (
                    DeviceLabel("chrome", "windows", false, "Work", "Seattle") ==
                        DeviceLabel("chrome", "windows", false, "Work", "Portland")
                    ) shouldBe false
            }

            "tells what it is, the city included" {
                val told = mutableListOf<String>()
                DeviceLabel("safari", "ios", true, "Phone", "Kyiv").writeTo { browser, platform, mobile, name, city ->
                    told += "$browser $platform $mobile $name $city"
                }

                told shouldBe listOf("safari ios true Phone Kyiv")
            }
        },
    )
