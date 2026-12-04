package tallyvane.platform.webpage

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import java.net.URI

private const val PAGE = "https://example.com/jobs/42"

class WebPageAddressSpec :
    StringSpec({
        "accepts an https address and keeps it as written" {
            WebPageAddress.of(PAGE)!!.uri shouldBe URI(PAGE)
        }

        "accepts an http address with an upper case scheme" {
            WebPageAddress.of("HTTP://Example.com").shouldNotBeNull()
        }

        "refuses a file address" {
            WebPageAddress.of("file:///etc/passwd").shouldBeNull()
        }

        "refuses an ftp address" {
            WebPageAddress.of("ftp://x").shouldBeNull()
        }

        "refuses an address with user information" {
            WebPageAddress.of("http://user:pass@host").shouldBeNull()
        }

        "refuses an address without a host name" {
            WebPageAddress.of("https://").shouldBeNull()
        }

        "refuses text that is not an address" {
            WebPageAddress.of("not a link").shouldBeNull()
        }

        "two addresses to the same page are equal" {
            WebPageAddress.of(PAGE) shouldBe WebPageAddress.of(PAGE)
        }

        "says nothing of the address in its text form" {
            WebPageAddress.of(PAGE).toString() shouldBe "WebPageAddress"
        }
    })
