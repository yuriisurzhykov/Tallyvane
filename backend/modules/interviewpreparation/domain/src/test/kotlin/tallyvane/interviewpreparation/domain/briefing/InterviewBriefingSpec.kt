package tallyvane.interviewpreparation.domain.briefing

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import kotlin.uuid.Uuid

private val ADA: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000a1")
private val APPLICATION: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000b1")
private val FACT: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000f1")

class InterviewBriefingSpec :
    StringSpec(
        {
            val parts = InterviewBriefingSections(
                aboutYou = listOf(InterviewBriefingPoint("Led the team", listOf(FACT), emptyList())),
                aboutCompany = emptyList(),
                toClose = emptyList(),
                questionToAsk = "What is the on-call rota?",
            )

            "a briefing is still valid only for the input fingerprint it was written from" {
                val briefing = InterviewBriefing.made(ADA, APPLICATION, parts, "fingerprint-1")

                briefing.isStillValidFor("fingerprint-1") shouldBe true
                briefing.isStillValidFor("fingerprint-2") shouldBe false
            }

            "the state is handed out only through the record, in the same order it was written" {
                val briefing = InterviewBriefing.made(ADA, APPLICATION, parts, "fingerprint-1")
                val written = mutableListOf<Any>()

                briefing.writeTo(
                    object : InterviewBriefing.Record {
                        override fun briefing(account: Uuid, applicationId: Uuid, inputFingerprint: String) {
                            written.add(listOf(account, applicationId, inputFingerprint))
                        }

                        override fun sections(sections: InterviewBriefingSections) {
                            written.add(sections)
                        }
                    },
                )

                written shouldBe listOf(listOf(ADA, APPLICATION, "fingerprint-1"), parts)
            }

            "a restored briefing equals the one that was written" {
                val original = InterviewBriefing.made(ADA, APPLICATION, parts, "fingerprint-1")
                val restored = InterviewBriefing.restore(ADA, APPLICATION, parts, "fingerprint-1")

                restored shouldBe original
            }

            "a point does not show its text in its description" {
                val point = InterviewBriefingPoint("secret wording", listOf(FACT), emptyList())

                (point.toString().contains("secret wording")) shouldBe false
            }
        },
    )
