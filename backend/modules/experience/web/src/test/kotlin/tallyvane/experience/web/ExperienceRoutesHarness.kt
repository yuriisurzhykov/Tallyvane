package tallyvane.experience.web

import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.server.testing.ApplicationTestBuilder
import tallyvane.catalog.contract.RoleTrack
import tallyvane.catalog.contract.SkillCatalog
import tallyvane.catalog.contract.SkillName
import tallyvane.experience.application.EventPublisherFake
import tallyvane.experience.application.ExperienceEntryRepositoryFake
import tallyvane.experience.application.ExperienceFactExtractorFake
import tallyvane.experience.application.ExperienceFactRepositoryFake
import tallyvane.experience.application.FollowUpQuestionWriterFake
import tallyvane.experience.application.WorkplaceRepositoryFake
import tallyvane.experience.application.flow.ExperienceRecordingFlow
import tallyvane.experience.application.flow.ExperienceRepositories
import tallyvane.experience.application.model.ExperienceExtractionOutcome
import tallyvane.experience.application.model.HeardExperienceWorkplace
import tallyvane.experience.application.usecase.correct.CorrectExperienceFactUseCase
import tallyvane.experience.application.usecase.record.ExperienceWordsSource
import tallyvane.experience.application.usecase.record.RecordWorkExperienceFromWordsRequest
import tallyvane.experience.application.usecase.record.RecordWorkExperienceFromWordsUseCase
import tallyvane.experience.application.usecase.showoverview.ShowWorkExperienceOverviewUseCase
import tallyvane.experience.application.usecase.showworkplaceentries.ShowWorkplaceExperienceEntriesUseCase
import tallyvane.experience.domain.fact.ExperienceFactCategory
import tallyvane.experience.domain.fact.ProposedExperienceFact
import tallyvane.experience.domain.workplace.WorkMonth
import tallyvane.experience.domain.workplace.WorkPeriod
import tallyvane.experience.web.factory.ExperienceRoutesFactory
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
import kotlin.time.Instant
import kotlin.uuid.Uuid

/**
 * The experience routes over the real use cases and in-memory fakes of every port, behind the real edge.
 */
class ExperienceRoutesHarness {
    val entries = ExperienceEntryRepositoryFake()
    val workplaces = WorkplaceRepositoryFake()
    val facts = ExperienceFactRepositoryFake()
    val extractor = ExperienceFactExtractorFake()

    private val repositories = ExperienceRepositories(entries, workplaces, facts)
    private val transactions = TransactionRunnerFake()
    private val ids = IdGeneratorFake()
    private val clock = ClockFake(AT)
    private val events = EventPublisherFake()
    private val record = RecordWorkExperienceFromWordsUseCase.RecordWorkExperienceFromWords(
        ExperienceRecordingFlow(repositories, extractor, NoSkillsCatalog, ids, clock, events),
        repositories,
        FollowUpQuestionWriterFake(),
        transactions,
    )
    private val correct = CorrectExperienceFactUseCase.CorrectExperienceFact(
        repositories,
        extractor,
        NoSkillsCatalog,
        transactions,
        ids,
        clock,
        events,
    )

    fun api(callers: Callers): Api {
        val routes = ExperienceRoutesFactory()
        return Api(
            routes = listOf(
                routes.recording(record),
                routes.workExperience(
                    ShowWorkExperienceOverviewUseCase.ShowWorkExperienceOverview(repositories, transactions),
                ),
                routes.workplaceExperience(
                    ShowWorkplaceExperienceEntriesUseCase.ShowWorkplaceExperienceEntries(repositories, transactions),
                ),
                routes.factCorrection(correct),
            ),
            failures = FailureTranslator.Chained(emptyList()),
            trace = TraceHeader(IdGeneratorFake()),
            ledger = LedgerFake(TransactionRunnerFake(), ClockFake(AT)),
            callers = callers,
            surfaces = Surfaces(APP_ORIGIN, "https://admin.example.test"),
        )
    }

    /**
     * Has the model hear [quote] as one fact at [company], or at no place when [company] is null.
     */
    fun hears(quote: String, company: String? = null) {
        val fact = ProposedExperienceFact(
            ExperienceFactCategory.Project,
            quote,
            listOf(quote),
            emptyList(),
            emptyList(),
            emptyList(),
        )
        val outcome = if (company == null) {
            ExperienceExtractionOutcome.Extracted(emptyList(), listOf(fact))
        } else {
            val period = WorkPeriod(WorkMonth.ofMonth(2021, 6), null)
            ExperienceExtractionOutcome.Extracted(
                listOf(HeardExperienceWorkplace(company, null, period, listOf(fact))),
                emptyList(),
            )
        }
        extractor.answers(outcome)
    }

    /**
     * Records [words] for [account] without going through HTTP, to set a case up.
     */
    suspend fun told(words: String, account: Uuid, company: String? = null) {
        hears(words, company)
        val source = ExperienceWordsSource("voice", null, null, null)
        record.record(RecordWorkExperienceFromWordsRequest(account, words, source))
    }

    override fun toString(): String = "ExperienceRoutesHarness"

    companion object {
        val ADA: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000a1")
        val EVE: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000e1")
        val SESSION: Uuid = Uuid.parse("0199a000-0000-7000-8000-0000000000e1")

        // The facts of these cases credit no skill.
        private val NoSkillsCatalog = object : SkillCatalog {
            override fun skills(): List<SkillName> = emptyList()

            override fun roles(): List<RoleTrack> = emptyList()

            override fun role(slug: String): RoleTrack? = null
        }

        private val AT: Instant = Instant.parse("2026-12-04T09:00:00Z")

        // Every case has a ledger of its own and sends one request, so one key serves them all.
        private const val KEY = "0199a000-0000-7000-8000-000000000400"

        suspend fun ApplicationTestBuilder.posting(path: String, body: String): HttpResponse = client.post(path) {
            fromApp()
            header("Idempotency-Key", KEY)
            contentType(ContentType.Application.Json)
            setBody(body)
        }
    }
}
