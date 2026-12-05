package tallyvane.resume.infrastructure.model

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe

class ModelTextCleanerSpec : StringSpec() {
    init {
        "turns line breaks and tabs into spaces" {
            ModelTextCleaner().clean("Built\nthe\ttool.") shouldBe "Built the tool."
        }

        "removes control and format characters" {
            ModelTextCleaner().clean("a\u0000b${Char(0x202E)}c") shouldBe "abc"
        }

        "removes lone surrogates and keeps a pair" {
            ModelTextCleaner().clean("x\uD800y😀z\uDC00") shouldBe "xy😀z"
        }
    }
}
