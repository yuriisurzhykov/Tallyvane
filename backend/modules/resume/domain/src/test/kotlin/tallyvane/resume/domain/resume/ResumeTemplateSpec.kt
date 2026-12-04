package tallyvane.resume.domain.resume

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe

class ResumeTemplateSpec :
    StringSpec(
        {
            "only the plain template suits applicant tracking systems" {
                ResumeTemplate.entries.filter { it.suitsApplicantTrackingSystems } shouldBe listOf(ResumeTemplate.Plain)
            }

            "a template is found by the key the API spells" {
                ResumeTemplate.keyed("accent") shouldBe ResumeTemplate.Accent
                ResumeTemplate.keyed("fancy") shouldBe null
            }
        },
    )
