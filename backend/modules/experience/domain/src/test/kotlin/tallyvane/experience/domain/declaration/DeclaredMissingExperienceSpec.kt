package tallyvane.experience.domain.declaration

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldNotContain
import kotlin.time.Instant
import kotlin.uuid.Uuid

private val ADA = Uuid.parse("00000000-0000-7000-8000-0000000000a1")
private val AT = Instant.parse("2026-03-01T10:00:00Z")

class DeclaredMissingExperienceSpec : StringSpec() {
    private val declared = DeclaredMissingExperience(ADA, "Team Leadership", AT)

    init {
        "covers the same topic, case and extra spaces aside" {
            declared.covers("Team Leadership") shouldBe true
            declared.covers("  team   LEADERSHIP ") shouldBe true
            declared.covers("team leadership") shouldBe true
        }

        "does not cover another topic or a part of its own" {
            declared.covers("Mentoring") shouldBe false
            declared.covers("Leadership") shouldBe false
            declared.covers("TeamLeadership") shouldBe false
        }

        "does not recognise another name for the same thing" {
            DeclaredMissingExperience(ADA, "Kubernetes", AT).covers("K8s") shouldBe false
        }

        "never shows the topic in its own text" {
            declared.toString() shouldNotContain "Leadership"
        }
    }
}
