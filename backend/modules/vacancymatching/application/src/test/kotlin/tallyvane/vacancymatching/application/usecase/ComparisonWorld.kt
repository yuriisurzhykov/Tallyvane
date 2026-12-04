package tallyvane.vacancymatching.application.usecase

import tallyvane.experience.contract.model.ExperienceFactView
import tallyvane.experience.contract.model.WorkExperienceView
import tallyvane.experience.contract.model.WorkplaceView
import tallyvane.platform.kernel.ClockFake
import tallyvane.platform.kernel.TransactionRunnerFake
import tallyvane.vacancies.contract.model.VacancyRequirementView
import tallyvane.vacancies.contract.model.VacancyView
import tallyvane.vacancymatching.application.flow.ComparisonSources
import tallyvane.vacancymatching.application.model.reading.VacancyExperienceComparisonReading
import tallyvane.vacancymatching.application.port.evaluation.RequirementCoverageEvaluator
import tallyvane.vacancymatching.application.port.storage.VacancyExperienceComparisonRepositoryFake
import tallyvane.vacancymatching.application.query.VacancyQueryFake
import tallyvane.vacancymatching.application.query.WorkExperienceQueryFake
import tallyvane.vacancymatching.application.usecase.compare.CompareVacancyWithExperienceUseCase
import tallyvane.vacancymatching.application.usecase.show.ShowVacancyComparisonUseCase
import tallyvane.vacancymatching.domain.coverage.ProposedRequirementCoverage
import tallyvane.vacancymatching.domain.coverage.RequirementCoverage
import tallyvane.vacancymatching.domain.coverage.RequirementCoverageLevel
import kotlin.time.Instant
import kotlin.uuid.Uuid

/**
 * The comparison use cases over in-memory ports and queries, with the short ways the specs set them up.
 */
class ComparisonWorld {
    val vacancyQuery = VacancyQueryFake()
    val experienceQuery = WorkExperienceQueryFake()
    val comparisonRepository = VacancyExperienceComparisonRepositoryFake()
    val transactions = TransactionRunnerFake()
    private val sources = ComparisonSources(vacancyQuery, experienceQuery, comparisonRepository)

    fun compareWith(evaluator: RequirementCoverageEvaluator): CompareVacancyWithExperienceUseCase =
        CompareVacancyWithExperienceUseCase.CompareVacancyWithExperience(
            sources,
            evaluator,
            transactions,
            ClockFake(NOW),
        )

    fun showUseCase(): ShowVacancyComparisonUseCase = ShowVacancyComparisonUseCase.ShowVacancyComparison(
        sources,
        transactions,
    )

    fun commits(): Int = transactions.endings.count { it == TransactionRunnerFake.Ending.Committed }

    fun keepVacancy(account: Uuid, requirements: List<VacancyRequirementView> = REQUIREMENTS) {
        vacancyQuery.keep(account, VacancyView(VACANCY, COMPANY, POSITION, null, "text", NOW, requirements))
    }

    fun keepExperience(account: Uuid, experience: WorkExperienceView) {
        experienceQuery.keep(account, experience)
    }

    fun storedCoverages(account: Uuid): List<RequirementCoverage> = comparisonRepository.find(account, VACANCY)
        ?.let { VacancyExperienceComparisonReading.of(it).coverages }
        .orEmpty()

    override fun toString(): String = "ComparisonWorld"

    companion object {
        val ADA: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000a1")
        val EVE: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000a2")
        val VACANCY: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000b1")
        val KOTLIN_REQUIREMENT_ID: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000c1")
        val KAFKA_REQUIREMENT_ID: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000c2")
        val DOCKER_REQUIREMENT_ID: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000c3")
        val YEARS_REQUIREMENT_ID: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000c4")
        val KOTLIN_FACT_ID: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000f1")
        val KAFKA_FACT_ID: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000f2")
        val WORKPLACE_ID: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000e1")
        val NOW: Instant = Instant.parse("2026-12-04T09:00:00Z")
        const val COMPANY = "Acme"
        const val POSITION = "Backend engineer"
        const val KOTLIN_QUOTE = "I wrote Kotlin services"

        val REQUIREMENTS: List<VacancyRequirementView> = listOf(
            VacancyRequirementView(
                KOTLIN_REQUIREMENT_ID,
                "Kotlin in production",
                0,
                20,
                "Kotlin in production",
                "required",
                listOf("kotlin"),
            ),
            VacancyRequirementView(KAFKA_REQUIREMENT_ID, "Kafka", 22, 27, "Kafka", "required", listOf("kafka")),
            VacancyRequirementView(DOCKER_REQUIREMENT_ID, "Docker", 29, 35, "Docker", "nice_to_have", listOf("docker")),
        )

        val YEARS: VacancyRequirementView = VacancyRequirementView(
            YEARS_REQUIREMENT_ID,
            "5+ years of backend work",
            0,
            24,
            "5+ years of backend work",
            "required",
            emptyList(),
        )

        fun fact(
            id: Uuid,
            skills: List<String>,
            workplaceId: Uuid? = null,
            quotes: List<String> = listOf(KOTLIN_QUOTE),
        ): ExperienceFactView = ExperienceFactView(
            id,
            workplaceId,
            "result",
            "text",
            quotes,
            emptyList(),
            emptyList(),
            skills,
            NOW,
        )

        fun workplace(id: Uuid, started: String?, ended: String?): WorkplaceView =
            WorkplaceView(id, COMPANY, null, started, ended)

        fun experience(
            facts: List<ExperienceFactView>,
            revision: Long,
            workplaces: List<WorkplaceView> = emptyList(),
        ): WorkExperienceView = WorkExperienceView(workplaces, facts, emptyList(), revision)

        fun proposal(
            requirementId: Uuid,
            level: RequirementCoverageLevel,
            facts: List<Uuid> = emptyList(),
        ): ProposedRequirementCoverage = ProposedRequirementCoverage(requirementId, level, facts, null)
    }
}
