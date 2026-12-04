package tallyvane.experience.domain.entry

import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe

class TextFragmentPositionSpec :
    StringSpec({
        "keeps where a fragment starts and ends" {
            val position = TextFragmentPosition(0, 3)

            position.start shouldBe 0
            position.end shouldBe 3
        }

        "refuses a start before the text" {
            shouldThrow<IllegalArgumentException> { TextFragmentPosition(-1, 3) }
        }

        "refuses a fragment with no characters" {
            shouldThrow<IllegalArgumentException> { TextFragmentPosition(3, 3) }
            shouldThrow<IllegalArgumentException> { TextFragmentPosition(4, 3) }
        }
    })
