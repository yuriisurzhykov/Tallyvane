package tallyvane.experience.application

import tallyvane.catalog.contract.SkillCatalogFake
import tallyvane.experience.application.flow.ExperienceRecordingFlow
import tallyvane.experience.application.flow.ExperienceRepositories
import tallyvane.experience.application.model.ExperienceExtractionOutcome
import tallyvane.experience.application.model.HeardExperienceWorkplace
import tallyvane.experience.application.usecase.correct.CorrectExperienceFactUseCase
import tallyvane.experience.application.usecase.record.ExperienceWordsSource
import tallyvane.experience.application.usecase.record.RecordWorkExperienceFromWordsOutcome
import tallyvane.experience.application.usecase.record.RecordWorkExperienceFromWordsRequest
import tallyvane.experience.application.usecase.record.RecordWorkExperienceFromWordsUseCase
import tallyvane.experience.domain.entry.ExperienceEntryProcessingState
import tallyvane.experience.domain.fact.ExperienceFactCategory
import tallyvane.experience.domain.fact.ProposedExperienceFact
import tallyvane.experience.domain.workplace.WorkMonthText
import tallyvane.experience.domain.workplace.WorkPeriod
import tallyvane.experience.domain.workplace.Workplace
import tallyvane.platform.kernel.ClockFake
import tallyvane.platform.kernel.IdGeneratorFake
import tallyvane.platform.kernel.TransactionRunnerFake
import kotlin.time.Instant
import kotlin.uuid.Uuid

/**
 * The use cases of the module over in-memory ports, with the short ways the specs set them up.
 */
class ExperienceApplicationWorld {
    val entries = ExperienceEntryRepositoryFake()
    val workplaces = WorkplaceRepositoryFake()
    val facts = ExperienceFactRepositoryFake()
    val repositories = ExperienceRepositories(entries, workplaces, facts)
    val declarations = DeclaredMissingExperienceRepositoryFake()
    val extractor = ExperienceFactExtractorFake()
    val questions = FollowUpQuestionWriterFake()
    val events = EventPublisherFake()
    val transactions = TransactionRunnerFake()
    val ids = IdGeneratorFake()
    private val clock = ClockFake(NOW)
    val flow = ExperienceRecordingFlow(repositories, extractor, SkillCatalogFake(), ids, clock, events)
    val recording = RecordWorkExperienceFromWordsUseCase.RecordWorkExperienceFromWords(
        flow,
        repositories,
        questions,
        transactions,
    )
    val correction = CorrectExperienceFactUseCase.CorrectExperienceFact(
        repositories,
        extractor,
        SkillCatalogFake(),
        transactions,
        ids,
        clock,
        events,
    )

    fun processingStates(account: Uuid = ADA): List<ExperienceEntryProcessingState> {
        val states = mutableListOf<ExperienceEntryProcessingState>()
        entries.ofAccount(account).forEach { entry -> entry.writeTo { _, _, _, _, _, state -> states.add(state) } }
        return states
    }

    fun commits(): Int = transactions.endings.count { it == TransactionRunnerFake.Ending.Committed }

    fun hears(vararg unplaced: ProposedExperienceFact) {
        extractor.answers(ExperienceExtractionOutcome.Extracted(emptyList(), unplaced.toList()))
    }

    fun hearsAt(vararg places: HeardExperienceWorkplace) {
        extractor.answers(ExperienceExtractionOutcome.Extracted(places.toList(), emptyList()))
    }

    fun workplace(
        company: String?,
        position: String? = null,
        started: String? = null,
        account: Uuid = ADA,
    ): Workplace {
        val period = WorkPeriod(WorkMonthText().read(started), null)
        val workplace = Workplace.restore(Uuid.random(), account, company, position, period)
        workplaces.save(workplace)
        return workplace
    }

    suspend fun record(
        words: String,
        workplaceId: Uuid? = null,
        answeringDetail: String? = null,
        answeringEntryId: Uuid? = null,
        account: Uuid = ADA,
    ): RecordWorkExperienceFromWordsOutcome {
        val source = ExperienceWordsSource("typed", answeringDetail, workplaceId, answeringEntryId)
        return recording.record(RecordWorkExperienceFromWordsRequest(account, words, source))
    }

    companion object {
        val ADA: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000a1")
        val EVE: Uuid = Uuid.parse("00000000-0000-7000-8000-0000000000e1")
        val NOW: Instant = Instant.parse("2026-12-04T09:00:00Z")

        fun fact(
            quote: String,
            text: String = quote,
            category: ExperienceFactCategory = ExperienceFactCategory.Project,
            figures: List<Double> = emptyList(),
        ): ProposedExperienceFact =
            ProposedExperienceFact(category, text, listOf(quote), figures, emptyList(), emptyList())

        fun place(
            company: String?,
            vararg facts: ProposedExperienceFact,
            position: String? = null,
            started: String? = null,
        ): HeardExperienceWorkplace = HeardExperienceWorkplace(
            company,
            position,
            WorkPeriod(WorkMonthText().read(started), null),
            facts.toList(),
        )
    }
}
