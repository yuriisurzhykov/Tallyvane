package tallyvane.vacancymatching.web

import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.server.testing.ApplicationTestBuilder
import tallyvane.experience.contract.model.ExperienceFactView
import tallyvane.experience.contract.model.ExperienceRecordingDraftView
import tallyvane.experience.contract.model.ExperienceRecordingRequestView
import tallyvane.experience.contract.model.WorkExperienceView
import tallyvane.platform.http.APP_ORIGIN
import tallyvane.platform.http.Api
import tallyvane.platform.http.Callers
import tallyvane.platform.http.Surfaces
import tallyvane.platform.http.TraceHeader
import tallyvane.platform.http.fromApp
import tallyvane.platform.http.problems.FailureTranslator
import tallyvane.platform.idempotency.LedgerFake
import tallyvane.platform.kernel.ClockFake
import tallyvane.platform.kernel.IdGeneratorFake
import tallyvane.platform.kernel.TransactionRunnerFake
import tallyvane.platform.kernel.UntrustedText
import tallyvane.vacancies.contract.model.VacancyRequirementView
import tallyvane.vacancies.contract.model.VacancyView
import tallyvane.vacancymatching.application.command.MissingExperienceDeclarationCommandFake
import tallyvane.vacancymatching.application.command.WorkExperienceRecordingCommandFake
import tallyvane.vacancymatching.application.flow.ComparisonExperienceCommands
import tallyvane.vacancymatching.application.flow.ComparisonSources
import tallyvane.vacancymatching.application.model.evaluation.CoverageEvaluationOutcome
import tallyvane.vacancymatching.application.port.evaluation.RequirementCoverageEvaluator
import tallyvane.vacancymatching.application.port.storage.VacancyExperienceComparisonRepositoryFake
import tallyvane.vacancymatching.application.query.VacancyQueryFake
import tallyvane.vacancymatching.application.query.WorkExperienceQueryFake
import tallyvane.vacancymatching.application.usecase.answer.AnswerUncoveredRequirementQuestionUseCase
import tallyvane.vacancymatching.application.usecase.compare.CompareVacancyWithExperienceRequest
import tallyvane.vacancymatching.application.usecase.compare.CompareVacancyWithExperienceUseCase
import tallyvane.vacancymatching.application.usecase.decline.DeclineUncoveredRequirementQuestionUseCase
import tallyvane.vacancymatching.application.usecase.show.ShowVacancyComparisonUseCase
import tallyvane.vacancymatching.domain.coverage.ProposedRequirementCoverage
import tallyvane.vacancymatching.domain.coverage.RequirementCoverageLevel
import tallyvane.vacancymatching.web.factory.VacancyMatchingRoutesFactory
import kotlin.time.Instant
import kotlin.uuid.Uuid

/**
 * The comparison routes over the real use cases and in-memory fakes of every port, behind the real edge. Whenever a use
 * case asks the model, the model answers with [evaluator].
 */
class VacancyMatchingRoutesHarness(private val evaluator: RequirementCoverageEvaluator) {
    val vacancies = VacancyQueryFake()
    val experience = WorkExperienceQueryFake()
    val comparisons = VacancyExperienceComparisonRepositoryFake()

    private val transactions = TransactionRunnerFake()
    private val clock = ClockFake(NOW)
    private val sources = ComparisonSources(vacancies, experience, comparisons)
    private val recording = WorkExperienceRecordingCommandFake(draft(), experience, comparisons)
    private val declarations = MissingExperienceDeclarationCommandFake(experience, comparisons)
    private val commands = ComparisonExperienceCommands(recording, declarations)
    private val compare = CompareVacancyWithExperienceUseCase.CompareVacancyWithExperience(
        sources,
        evaluator,
        transactions,
        clock,
    )
    private val show = ShowVacancyComparisonUseCase.ShowVacancyComparison(sources, transactions)
    private val answer = AnswerUncoveredRequirementQuestionUseCase.AnswerUncoveredRequirementQuestion(
        sources,
        evaluator,
        commands,
        transactions,
        clock,
    )
    private val decline = DeclineUncoveredRequirementQuestionUseCase.DeclineUncoveredRequirementQuestion(
        sources,
        commands,
        transactions,
        clock,
    )

    /**
     * Keeps ADA's vacancy and one fact about Kotlin, and compares them through the use case, so that the stored
     * comparison exists. The harness model must answer with [comparisonOutcome] for this to work.
     */
    suspend fun compared() {
        keepVacancy(ADA, REQUIREMENTS)
        experience.keep(ADA, WorkExperienceView(emptyList(), listOf(kotlinFact()), emptyList(), 1L))
        compare.compare(CompareVacancyWithExperienceRequest(ADA, VACANCY))
    }

    fun keepVacancy(account: Uuid, requirements: List<VacancyRequirementView>) {
        vacancies.keep(account, VacancyView(VACANCY, COMPANY, POSITION, null, "text", NOW, requirements))
    }

    fun api(callers: Callers): Api {
        val routes = VacancyMatchingRoutesFactory()
        return Api(
            routes = listOf(
                routes.comparisonStart(compare),
                routes.comparison(show),
                routes.requirementAnswer(answer),
                routes.requirementDecline(decline),
            ),
            failures = FailureTranslator.Chained(emptyList()),
            trace = TraceHeader(IdGeneratorFake()),
            ledger = LedgerFake(TransactionRunnerFake(), ClockFake(NOW)),
            callers = callers,
            surfaces = Surfaces(APP_ORIGIN, "https://admin.example.test"),
        )
    }

    override fun toString(): String = "VacancyMatchingRoutesHarness"

    companion object {
        val ADA: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000a1")
        val EVE: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000e1")
        val SESSION: Uuid = Uuid.parse("0199a000-0000-7000-8000-0000000000e1")
        val VACANCY: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000b1")
        val KOTLIN_REQUIREMENT_ID: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000c1")
        val KAFKA_REQUIREMENT_ID: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000c2")
        val DOCKER_REQUIREMENT_ID: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000c3")
        val UNKNOWN_REQUIREMENT_ID: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000c9")
        val FACT_ID: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000f1")
        val ENTRY_ID: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000d1")
        val NOW: Instant = Instant.parse("2026-12-04T09:00:00Z")

        const val COMPANY = "Acme"
        const val POSITION = "Backend engineer"
        const val WORDS = "I wrote Kotlin services"

        // Every case sends one request, so one key serves them all.
        private const val KEY = "0199a000-0000-7000-8000-000000000400"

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

        /**
         * The model's answer for [compared]: Kotlin is present, Kafka and Docker are missing.
         */
        val comparisonOutcome: CoverageEvaluationOutcome = CoverageEvaluationOutcome.Evaluated(
            listOf(
                ProposedRequirementCoverage(
                    KOTLIN_REQUIREMENT_ID,
                    RequirementCoverageLevel.Present,
                    listOf(FACT_ID),
                    null,
                ),
                ProposedRequirementCoverage(KAFKA_REQUIREMENT_ID, RequirementCoverageLevel.Missing, emptyList(), null),
                ProposedRequirementCoverage(DOCKER_REQUIREMENT_ID, RequirementCoverageLevel.Missing, emptyList(), null),
            ),
        )

        /**
         * The answer of one recording: the words kept under the requirement answer channel, with no fact.
         */
        fun draft(): ExperienceRecordingDraftView = ExperienceRecordingDraftView(
            ExperienceRecordingRequestView(
                ADA,
                checkNotNull(UntrustedText.of(WORDS)),
                "requirement_answer",
                null,
                null,
            ),
            ENTRY_ID,
            emptyList(),
            emptyList(),
            "heard",
        )

        /**
         * The one fact the experience holds: the person says they wrote Kotlin services.
         */
        fun kotlinFact(): ExperienceFactView = ExperienceFactView(
            FACT_ID,
            null,
            "result",
            "text",
            listOf("I wrote Kotlin services"),
            emptyList(),
            emptyList(),
            listOf("kotlin"),
            NOW,
        )

        /**
         * Posts [body] as JSON, from the app's own origin, with a key of its own.
         */
        suspend fun ApplicationTestBuilder.posting(path: String, body: String): HttpResponse = client.post(path) {
            fromApp()
            header("Idempotency-Key", KEY)
            contentType(ContentType.Application.Json)
            setBody(body)
        }

        /**
         * Posts to [path] with no body, from the app's own origin, with a key of its own.
         */
        suspend fun ApplicationTestBuilder.posting(path: String): HttpResponse = client.post(path) {
            fromApp()
            header("Idempotency-Key", KEY)
        }

        /**
         * Reads [path] without changing anything.
         */
        suspend fun ApplicationTestBuilder.reading(path: String): HttpResponse = client.get(path)
    }
}
