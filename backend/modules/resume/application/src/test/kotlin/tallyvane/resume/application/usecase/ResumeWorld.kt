package tallyvane.resume.application.usecase

import tallyvane.experience.contract.model.ExperienceFactView
import tallyvane.experience.contract.model.WorkExperienceView
import tallyvane.experience.contract.model.WorkplaceView
import tallyvane.platform.kernel.ClockFake
import tallyvane.platform.kernel.IdGeneratorFake
import tallyvane.platform.kernel.TransactionRunnerFake
import tallyvane.resume.application.command.ResumeBuiltHistoryCommandFake
import tallyvane.resume.application.flow.ResumeBuildFlow
import tallyvane.resume.application.flow.ResumeSources
import tallyvane.resume.application.flow.ResumeStorage
import tallyvane.resume.application.model.writing.ResumeWritingOutcome
import tallyvane.resume.application.model.writing.WrittenResumeLineView
import tallyvane.resume.application.port.model.ResumeLineWriter
import tallyvane.resume.application.port.model.ResumeLineWriterFake
import tallyvane.resume.application.port.storage.ResumeRepositoryFake
import tallyvane.resume.application.query.ResumeContactDetailsQueryFake
import tallyvane.resume.application.query.VacancyComparisonQueryFake
import tallyvane.resume.application.query.VacancyQueryFake
import tallyvane.resume.application.query.WorkExperienceQueryFake
import tallyvane.resume.application.usecase.build.BuildResumeForVacancyUseCase
import tallyvane.resume.application.usecase.show.ShowResumeForVacancyUseCase
import tallyvane.vacancies.contract.model.VacancyRequirementView
import tallyvane.vacancies.contract.model.VacancyView
import tallyvane.vacancymatching.contract.model.RequirementCoverageView
import tallyvane.vacancymatching.contract.model.VacancyComparisonView
import kotlin.time.Instant
import kotlin.uuid.Uuid

/**
 * A small world for the resume use cases: one person, one vacancy with two requirements, a comparison that meets the
 * required one, and the fakes of every port the use cases read or write.
 */
class ResumeWorld {
    val vacancies = VacancyQueryFake()
    val comparisons = VacancyComparisonQueryFake()
    val experience = WorkExperienceQueryFake()
    val resumes = ResumeRepositoryFake()
    val history = ResumeBuiltHistoryCommandFake()
    val transactions = TransactionRunnerFake()
    private val clock = ClockFake(NOW)
    private val ids = IdGeneratorFake()

    init {
        vacancies.keep(ADA, vacancy())
        experience.keep(ADA, experienceWith(facts()))
        comparisons.keep(ADA, comparison(openQuestions = 0))
    }

    /**
     * The build use case, asking [writer] for lines.
     */
    fun buildUseCase(writer: ResumeLineWriter): BuildResumeForVacancyUseCase.BuildResumeForVacancy =
        BuildResumeForVacancyUseCase.BuildResumeForVacancy(
            sources(),
            writer,
            ResumeStorage(resumes, history),
            transactions,
            ResumeBuildFlow(clock, ids, LINES_PER_WORKPLACE),
        )

    /**
     * The build use case, asking a model that answers [outcome].
     */
    fun buildUseCase(outcome: ResumeWritingOutcome): BuildResumeForVacancyUseCase.BuildResumeForVacancy =
        buildUseCase(ResumeLineWriterFake(outcome))

    /**
     * The show use case.
     */
    fun showUseCase(): ShowResumeForVacancyUseCase.ShowResumeForVacancy =
        ShowResumeForVacancyUseCase.ShowResumeForVacancy(sources(), resumes, transactions)

    private fun sources(): ResumeSources =
        ResumeSources(vacancies, comparisons, experience, ResumeContactDetailsQueryFake())

    /**
     * Keeps the facts of the person as the experience, replacing the ones there were.
     */
    fun keepFacts(facts: List<ExperienceFactView>) {
        experience.keep(ADA, experienceWith(facts))
    }

    /**
     * Keeps [comparison] as the comparison of the person with the vacancy.
     */
    fun keepComparison(comparison: VacancyComparisonView) {
        comparisons.keep(ADA, comparison)
    }

    /**
     * Forgets the comparison of the person with the vacancy, as if it was never made.
     */
    fun forgetComparison() {
        comparisons.forget(ADA, VACANCY)
    }

    companion object {
        val ADA: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000a1")
        val EVE: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000e1")
        val VACANCY: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000b1")
        val KOTLIN_REQUIREMENT: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000d1")
        val KAFKA_REQUIREMENT: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000d2")
        val NEW_WORKPLACE: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000c1")
        val OLD_WORKPLACE: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000c2")
        val KOTLIN_FACT: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000f1")
        val TEAM_FACT: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000f2")
        val OLD_FACT: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000f3")
        val LOOSE_FACT: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000f4")
        const val KOTLIN_QUOTE = "built the billing service in kotlin"
        val NOW: Instant = Instant.parse("2026-12-04T10:00:00Z")
        const val LINES_PER_WORKPLACE = 8

        fun vacancy(): VacancyView = VacancyView(
            VACANCY,
            "Acme",
            "Backend Engineer",
            null,
            "We need Kotlin and Kafka.",
            NOW,
            listOf(
                VacancyRequirementView(KOTLIN_REQUIREMENT, "Kotlin", 0, 6, "Kotlin", "required", listOf("kotlin")),
                VacancyRequirementView(KAFKA_REQUIREMENT, "Kafka", 11, 16, "Kafka", "nice_to_have", listOf("kafka")),
            ),
        )

        fun comparison(openQuestions: Int, outdated: Boolean = false): VacancyComparisonView = VacancyComparisonView(
            VACANCY,
            listOf(
                RequirementCoverageView(KOTLIN_REQUIREMENT, "required", "present", listOf(KOTLIN_FACT), null),
                RequirementCoverageView(KAFKA_REQUIREMENT, "nice_to_have", "missing", emptyList(), null),
            ),
            openQuestions,
            outdated,
        )

        fun facts(): List<ExperienceFactView> = listOf(
            fact(KOTLIN_FACT, NEW_WORKPLACE, "Built the billing service in Kotlin", "2021-06"),
            fact(TEAM_FACT, NEW_WORKPLACE, "Led a team of 4 engineers", "2022-01"),
            fact(OLD_FACT, OLD_WORKPLACE, "Maintained a Java monolith", "2019-05"),
        )

        // The quote is the fact's own text in lower case, so a fact is proved by the words it was made from.
        fun fact(id: Uuid, workplace: Uuid?, text: String, said: String): ExperienceFactView = ExperienceFactView(
            id,
            workplace,
            "result",
            text,
            listOf(text.lowercase()),
            technologiesOf(text),
            emptyList(),
            listOf(if (text.contains("Kotlin")) "kotlin" else "leadership"),
            Instant.parse("$said-01T00:00:00Z"),
        )

        private fun technologiesOf(text: String): List<String> = when {
            text.contains("Kotlin") -> listOf("Kotlin")
            text.contains("Java") -> listOf("Java")
            else -> emptyList()
        }

        fun experienceWith(facts: List<ExperienceFactView>): WorkExperienceView = WorkExperienceView(
            listOf(
                WorkplaceView(NEW_WORKPLACE, "Globex", "Senior Developer", "2021-03", "2023-06"),
                WorkplaceView(OLD_WORKPLACE, "Initech", "Developer", "2019", null),
            ),
            facts,
            emptyList(),
            1L,
        )

        fun scripted(vararg lines: Pair<List<Uuid>, String>): ResumeWritingOutcome.Written =
            ResumeWritingOutcome.Written(lines.map { WrittenResumeLineView(it.first, it.second) })
    }
}
