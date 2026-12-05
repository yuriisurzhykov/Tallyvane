package tallyvane.resume.web

import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.server.testing.ApplicationTestBuilder
import tallyvane.experience.contract.model.ExperienceFactView
import tallyvane.experience.contract.model.WorkExperienceView
import tallyvane.experience.contract.model.WorkplaceView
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
import tallyvane.resume.application.command.ResumeBuiltHistoryCommandFake
import tallyvane.resume.application.command.WorkExperienceRecordingCommandFake
import tallyvane.resume.application.flow.ResumeBuildFlow
import tallyvane.resume.application.flow.ResumeFileRendering
import tallyvane.resume.application.flow.ResumeSources
import tallyvane.resume.application.flow.ResumeStorage
import tallyvane.resume.application.model.file.ResumeFileFormat
import tallyvane.resume.application.model.writing.ResumeWritingOutcome
import tallyvane.resume.application.model.writing.WrittenResumeLineView
import tallyvane.resume.application.port.document.ResumeFileReadabilityVerifierFake
import tallyvane.resume.application.port.document.ResumeFileRendererFake
import tallyvane.resume.application.port.model.ResumeLineWriterFake
import tallyvane.resume.application.port.storage.FrozenResumeSnapshotRepositoryFake
import tallyvane.resume.application.port.storage.ResumeRepositoryFake
import tallyvane.resume.application.query.ResumeContactDetailsQueryFake
import tallyvane.resume.application.query.VacancyComparisonQueryFake
import tallyvane.resume.application.query.VacancyQueryFake
import tallyvane.resume.application.query.WorkExperienceQueryFake
import tallyvane.resume.application.usecase.build.BuildResumeForVacancyUseCase
import tallyvane.resume.application.usecase.confirm.ConfirmResumeLineAsNewExperienceUseCase
import tallyvane.resume.application.usecase.download.DownloadResumeFileUseCase
import tallyvane.resume.application.usecase.edit.EditResumeLineTextUseCase
import tallyvane.resume.application.usecase.rewrite.RewriteResumeLineByInstructionUseCase
import tallyvane.resume.application.usecase.show.ShowResumeForVacancyUseCase
import tallyvane.resume.application.usecase.template.ChooseResumeTemplateUseCase
import tallyvane.resume.domain.line.ResumeLine
import tallyvane.resume.domain.line.ResumeLineWritingStyle
import tallyvane.resume.domain.resume.Resume
import tallyvane.resume.domain.resume.ResumeContent
import tallyvane.resume.domain.resume.ResumeKey
import tallyvane.resume.domain.resume.ResumeSection
import tallyvane.resume.web.factory.ResumeRoutesFactory
import tallyvane.vacancies.contract.model.VacancyRequirementView
import tallyvane.vacancies.contract.model.VacancyView
import tallyvane.vacancymatching.contract.model.RequirementCoverageView
import tallyvane.vacancymatching.contract.model.VacancyComparisonView
import kotlin.time.Instant
import kotlin.uuid.Uuid

/**
 * The resume routes over the real use cases and the in-memory fakes of their ports, behind the real edge. The model
 * answers with [answer] whenever a use case asks it for lines.
 */
class ResumeRoutesHarness(
    private val answer: ResumeWritingOutcome = WRITTEN,
    recorded: List<ExperienceFactView> = emptyList(),
    modelStatus: String = "heard",
    files: ResumeFileOutcomes = ResumeFileOutcomes(),
) {
    val vacancies = VacancyQueryFake()
    val comparisons = VacancyComparisonQueryFake()
    val experience = WorkExperienceQueryFake()
    val resumes = ResumeRepositoryFake()

    private val transactions = TransactionRunnerFake()
    private val clock = ClockFake(NOW)
    private val ids = IdGeneratorFake()
    private val writer = ResumeLineWriterFake(answer)
    private val skills = ResumeSkillCatalogFake()
    private val sources = ResumeSources(vacancies, comparisons, experience, ResumeContactDetailsQueryFake())
    private val storage = ResumeStorage(resumes, ResumeBuiltHistoryCommandFake())
    private val recording = WorkExperienceRecordingCommandFake(experience, recorded, modelStatus)

    private val build = BuildResumeForVacancyUseCase.BuildResumeForVacancy(
        sources,
        writer,
        storage,
        transactions,
        ResumeBuildFlow(clock, ids, LINES_PER_WORKPLACE),
    )
    private val show = ShowResumeForVacancyUseCase.ShowResumeForVacancy(sources, resumes, transactions)
    private val edit = EditResumeLineTextUseCase.EditResumeLineText(resumes, experience, skills, transactions)
    private val rewrite = RewriteResumeLineByInstructionUseCase.RewriteResumeLineByInstruction(
        resumes,
        experience,
        writer,
        skills,
        transactions,
    )
    private val confirm = ConfirmResumeLineAsNewExperienceUseCase.ConfirmResumeLineAsNewExperience(
        resumes,
        experience,
        recording,
        transactions,
    )
    private val choose = ChooseResumeTemplateUseCase.ChooseResumeTemplate(resumes, transactions)
    private val snapshots = FrozenResumeSnapshotRepositoryFake()
    private val rendering = ResumeFileRendering(
        listOf(
            ResumeFileRendererFake(ResumeFileFormat.Pdf, files.pdf),
            ResumeFileRendererFake(ResumeFileFormat.Word, files.word),
        ),
        ResumeFileReadabilityVerifierFake(files.readable),
    )
    private val download = DownloadResumeFileUseCase.DownloadResumeFile(
        resumes,
        snapshots,
        ResumeContactDetailsQueryFake(),
        rendering,
        transactions,
    )

    init {
        vacancies.keep(ADA, vacancy())
        comparisons.keep(ADA, comparison(openQuestions = 0, outdated = false))
        experience.keep(ADA, experienceWith(facts()))
    }

    /**
     * Keeps a resume of ADA for [VACANCY] with one line that cites the Kotlin fact, as a build keeps it.
     * [frozen] keeps it as sent.
     */
    fun seedResume(frozen: Boolean = false) {
        val line = ResumeLine(LINE_ID, LINE_TEXT, listOf(KOTLIN_FACT), ResumeLineWritingStyle.Verbatim)
        val section = ResumeSection(SECTION_ID, NEW_WORKPLACE, "Globex", "2021-03 - 2023-06", listOf(line))
        val content = ResumeContent("Backend Engineer", listOf("Kotlin"), listOf(section))
        val resume = Resume.built(ResumeKey(RESUME_ID, ADA, VACANCY), content, NOW)
        resumes.save(if (frozen) resume.frozen(NOW) else resume)
    }

    /**
     * The routes of `resume`, as the composition root mounts them, with [callers] telling who asks.
     */
    fun api(callers: Callers): Api {
        val routes = ResumeRoutesFactory()
        return Api(
            routes = listOf(
                routes.building(build),
                routes.tailoredResume(show),
                routes.lineEditing(edit),
                routes.lineRewrite(rewrite),
                routes.lineConfirmation(confirm),
                routes.template(choose),
                routes.resumeFile(download),
            ),
            failures = FailureTranslator.Chained(emptyList()),
            trace = TraceHeader(IdGeneratorFake()),
            ledger = LedgerFake(TransactionRunnerFake(), ClockFake(NOW)),
            callers = callers,
            surfaces = Surfaces(APP_ORIGIN, "https://admin.example.test"),
        )
    }

    override fun toString(): String = "ResumeRoutesHarness"

    companion object {
        val ADA: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000a1")
        val EVE: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000e1")
        val SESSION: Uuid = Uuid.parse("0199a000-0000-7000-8000-0000000000e1")
        val VACANCY: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000b1")
        val RESUME_ID: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000e0")
        val SECTION_ID: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000c5")
        val LINE_ID: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000e5")
        val KOTLIN_REQUIREMENT: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000d1")
        val KAFKA_REQUIREMENT: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000d2")
        val NEW_WORKPLACE: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000c1")
        val OLD_WORKPLACE: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000c2")
        val KOTLIN_FACT: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000f1")
        val NEW_FACT: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000f7")
        val NOW: Instant = Instant.parse("2026-12-04T10:00:00Z")
        const val LINES_PER_WORKPLACE = 8
        const val LINE_TEXT = "Built the billing service in Kotlin"
        const val NEW_TEXT = "Ran the payments pipeline in Kotlin"

        /**
         * The model's answer that writes the one fact of the person as one line.
         */
        val WRITTEN: ResumeWritingOutcome =
            ResumeWritingOutcome.Written(listOf(WrittenResumeLineView(listOf(KOTLIN_FACT), LINE_TEXT)))

        // Every case sends one request, so one key serves them all.
        private const val KEY = "0199a000-0000-7000-8000-000000000500"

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
         * Puts [body] as JSON, from the app's own origin, with a key of its own.
         */
        suspend fun ApplicationTestBuilder.putting(path: String, body: String): HttpResponse = client.put(path) {
            fromApp()
            header("Idempotency-Key", KEY)
            contentType(ContentType.Application.Json)
            setBody(body)
        }

        /**
         * Reads [path] without changing anything.
         */
        suspend fun ApplicationTestBuilder.reading(path: String): HttpResponse = client.get(path)

        /**
         * The vacancy of ADA: a backend engineer's, which needs Kotlin and nice-to-have Kafka.
         */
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

        /**
         * A comparison of the vacancy with the experience: Kotlin is present, Kafka is missing.
         */
        fun comparison(openQuestions: Int, outdated: Boolean): VacancyComparisonView = VacancyComparisonView(
            VACANCY,
            listOf(
                RequirementCoverageView(KOTLIN_REQUIREMENT, "required", "present", listOf(KOTLIN_FACT), null),
                RequirementCoverageView(KAFKA_REQUIREMENT, "nice_to_have", "missing", emptyList(), null),
            ),
            openQuestions,
            outdated,
        )

        /**
         * The one fact of ADA about Kotlin, said in January 2021 at the first workplace.
         */
        fun facts(): List<ExperienceFactView> = listOf(
            ExperienceFactView(
                KOTLIN_FACT,
                NEW_WORKPLACE,
                "result",
                "Built the billing service in Kotlin",
                listOf("built the billing service in kotlin"),
                listOf("Kotlin"),
                emptyList(),
                listOf("kotlin"),
                Instant.parse("2021-06-01T00:00:00Z"),
            ),
        )

        /**
         * A fact of ADA about Kotlin that a confirmation of a line brings as new experience.
         */
        fun newFact(): ExperienceFactView = ExperienceFactView(
            NEW_FACT,
            NEW_WORKPLACE,
            "result",
            NEW_TEXT,
            listOf(NEW_TEXT.lowercase()),
            listOf("Kotlin"),
            emptyList(),
            listOf("kotlin"),
            NOW,
        )

        /**
         * The experience of ADA with [facts] at two workplaces.
         */
        fun experienceWith(facts: List<ExperienceFactView>): WorkExperienceView = WorkExperienceView(
            listOf(
                WorkplaceView(NEW_WORKPLACE, "Globex", "Senior Developer", "2021-03", "2023-06"),
                WorkplaceView(OLD_WORKPLACE, "Initech", "Developer", "2019", null),
            ),
            facts,
            emptyList(),
            1L,
        )
    }
}
