package tallyvane.platform.webpage.html

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe

private const val PAGE_WITH_CODE =
    "<html><head><style>p { color: red; }</style><script>var x = 1 < 2;</script></head>" +
        "<body><p>Hello</p><p>World</p></body></html>"

class VisibleTextExtractionSpec :
    StringSpec({
        val extraction = VisibleTextExtraction()

        "keeps the visible words and drops script and style code" {
            extraction.textOf(PAGE_WITH_CODE) shouldBe "Hello\n\nWorld"
        }

        "drops noscript content with the tags" {
            extraction.textOf("<p>Shown</p><noscript>Enable scripts</noscript>") shouldBe "Shown"
        }

        "drops an unclosed script to the end of the page" {
            extraction.textOf("<p>Hi</p><script>alert(1)") shouldBe "Hi"
        }

        "drops comments" {
            extraction.textOf("<p>a</p><!-- secret -->") shouldBe "a"
        }

        "separates block elements with a line break" {
            extraction.textOf("<div>One</div><div>Two</div>") shouldBe "One\n\nTwo"
        }

        "keeps inline text together across inline tags" {
            extraction.textOf("<span>Senior</span> <b>engineer</b>") shouldBe "Senior engineer"
        }

        "decodes named and numeric entities" {
            extraction.textOf("Tom &amp; Jerry &lt;3 &quot;x&quot; it&#39;s&nbsp;fine &#x41;&#66;") shouldBe
                "Tom & Jerry <3 \"x\" it's fine AB"
        }

        "does not decode an escaped entity twice" {
            extraction.textOf("&amp;lt;") shouldBe "&lt;"
        }

        "keeps a less-than sign that is not a tag" {
            extraction.textOf("1 < 2 and 3 > 2") shouldBe "1 < 2 and 3 > 2"
        }

        "collapses runs of blank lines" {
            extraction.textOf("<p>a</p><br><br><br><p>b</p>") shouldBe "a\n\nb"
        }
    })
