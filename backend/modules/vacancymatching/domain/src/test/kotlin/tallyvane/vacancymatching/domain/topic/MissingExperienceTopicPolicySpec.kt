package tallyvane.vacancymatching.domain.topic

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import tallyvane.vacancymatching.domain.coverage.RequirementCoveragePriority
import tallyvane.vacancymatching.domain.coverage.RequirementToCover
import kotlin.uuid.Uuid

private val REQUIREMENT_ID: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000a1")

private fun requirement(skills: List<String>) = RequirementToCover(
    REQUIREMENT_ID,
    "Writes Kotlin services for payments",
    "Kotlin services",
    RequirementCoveragePriority.Required,
    skills,
)

class MissingExperienceTopicPolicySpec :
    StringSpec(
        {
            "uses the single skill as the topic when the requirement has exactly one" {
                val policy = MissingExperienceTopicPolicy()

                policy.topicOf(requirement(listOf("Kotlin"))) shouldBe "Kotlin"
            }

            "uses the phrase as the topic when the requirement has several skills" {
                val policy = MissingExperienceTopicPolicy()

                policy.topicOf(requirement(listOf("Kotlin", "Ktor"))) shouldBe "Writes Kotlin services for payments"
            }

            "covers a requirement by its single skill ignoring case and extra spaces" {
                val policy = MissingExperienceTopicPolicy()

                policy.covers(requirement(listOf("Kotlin")), listOf("  kotlin   ")) shouldBe true
            }

            "covers a requirement by its summary ignoring case" {
                val policy = MissingExperienceTopicPolicy()

                policy.covers(requirement(listOf("Kotlin", "Ktor")), listOf("KOTLIN services")) shouldBe true
            }

            "does not cover a requirement by a topic that names something else" {
                val policy = MissingExperienceTopicPolicy()

                policy.covers(requirement(listOf("Kotlin")), listOf("Java")) shouldBe false
            }

            "does not cover a requirement when no topics are given" {
                val policy = MissingExperienceTopicPolicy()

                policy.covers(requirement(listOf("Kotlin")), emptyList()) shouldBe false
            }
        },
    )
