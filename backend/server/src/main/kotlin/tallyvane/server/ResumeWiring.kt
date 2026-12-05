package tallyvane.server

import tallyvane.catalog.infrastructure.CatalogFactory
import tallyvane.platform.events.EventSubscriber
import tallyvane.platform.exec.factory.ExternalProcessRunnerFactory
import tallyvane.platform.http.RouteModule
import tallyvane.platform.kernel.Clock
import tallyvane.platform.llm.core.Model
import tallyvane.resume.application.flow.ResumeBuildFlow
import tallyvane.resume.application.flow.ResumeFileRendering
import tallyvane.resume.application.flow.ResumeSources
import tallyvane.resume.application.flow.ResumeStorage
import tallyvane.resume.application.subscriber.EraseResumesOnAccountDeletedSubscriber
import tallyvane.resume.application.subscriber.FreezeResumeOnJobApplicationSentSubscriber
import tallyvane.resume.application.subscriber.UnfreezeResumeOnJobApplicationReturnedToNotSentSubscriber
import tallyvane.resume.application.usecase.build.BuildResumeForVacancyUseCase
import tallyvane.resume.application.usecase.confirm.ConfirmResumeLineAsNewExperienceUseCase
import tallyvane.resume.application.usecase.download.DownloadResumeFileUseCase
import tallyvane.resume.application.usecase.edit.EditResumeLineTextUseCase
import tallyvane.resume.application.usecase.rewrite.RewriteResumeLineByInstructionUseCase
import tallyvane.resume.application.usecase.show.ShowResumeForVacancyUseCase
import tallyvane.resume.application.usecase.template.ChooseResumeTemplateUseCase
import tallyvane.resume.infrastructure.factory.ResumeInfrastructureFactory
import tallyvane.resume.web.factory.ResumeRoutesFactory
import tallyvane.server.config.ResumeConfiguration

/**
 * `resume`: the résumé of one vacancy, built from the facts and the contact details of a person, edited by them, and
 * frozen with a copy when the application is sent. Nothing here touches a database until a request or an event asks
 * for it; each adapter runs inside the transaction of whoever asks.
 *
 * The file download is served in Word always, and in PDF only when the deploy names a Typst program. Without one the
 * PDF download answers 503, so a file is never handed out that was not made.
 *
 * It publishes no event, so it takes no event bus; its subscribers are handed to the bus of the root.
 */
// Each neighbour is a wiring the root already holds; a holder type would only rename them.
@Suppress("LongParameterList")
public class ResumeWiring(
    private val platform: PlatformWiring,
    private val model: Model,
    private val settings: ResumeConfiguration,
    private val vacancies: VacanciesWiring,
    private val vacancyMatching: VacancyMatchingWiring,
    private val experience: ExperienceWiring,
    private val resumeContacts: ResumeContactsWiring,
    private val jobApplications: JobApplicationsWiring,
) {
    private val storage = ResumeInfrastructureFactory()
    private val clock = Clock.Wall()
    private val transactions get() = platform.persistence.transactions
    private val catalog by lazy { CatalogFactory().catalog() }
    private val resumes by lazy { storage.resumes() }
    private val snapshots by lazy { storage.frozenSnapshots() }
    private val writer by lazy { storage.resumeLineWriter(model) }
    private val sources by lazy {
        ResumeSources(vacancies.query, vacancyMatching.query, experience.query, resumeContacts.query)
    }
    private val resumeStorage by lazy { ResumeStorage(resumes, jobApplications.resumeBuiltHistory) }
    private val flow by lazy { ResumeBuildFlow(clock, platform.ids, settings.linesPerWorkplace) }

    private val build by lazy {
        BuildResumeForVacancyUseCase.BuildResumeForVacancy(sources, writer, resumeStorage, transactions, flow)
    }

    private val show by lazy {
        ShowResumeForVacancyUseCase.ShowResumeForVacancy(sources, resumes, transactions)
    }

    private val edit by lazy {
        EditResumeLineTextUseCase.EditResumeLineText(resumes, experience.query, catalog, transactions)
    }

    private val rewrite by lazy {
        RewriteResumeLineByInstructionUseCase.RewriteResumeLineByInstruction(
            resumes,
            experience.query,
            writer,
            catalog,
            transactions,
        )
    }

    private val confirm by lazy {
        ConfirmResumeLineAsNewExperienceUseCase.ConfirmResumeLineAsNewExperience(
            resumes,
            experience.query,
            experience.recording,
            transactions,
        )
    }

    private val choose by lazy {
        ChooseResumeTemplateUseCase.ChooseResumeTemplate(resumes, transactions)
    }

    private val processes by lazy { ExternalProcessRunnerFactory().jvm() }

    // Built once per process, so the PDF renderer is made once and not again on each download.
    private val fileRendering by lazy {
        ResumeFileRendering(
            renderers = listOfNotNull(
                storage.wordResumeFileRenderer(),
                settings.typstProgram?.let { storage.typstPdfResumeFileRenderer(processes, it) },
            ),
            verifier = storage.resumeFileReadabilityVerifier(),
        )
    }

    private val download by lazy {
        DownloadResumeFileUseCase.DownloadResumeFile(
            resumes,
            snapshots,
            resumeContacts.query,
            fileRendering,
            transactions,
        )
    }

    /**
     * The routes this module serves: building, showing, editing, rewriting and confirming a line, choosing a template,
     * and downloading the file.
     */
    public val routes: List<RouteModule> by lazy {
        val factory = ResumeRoutesFactory()
        listOf(
            factory.building(build),
            factory.tailoredResume(show),
            factory.lineEditing(edit),
            factory.lineRewrite(rewrite),
            factory.lineConfirmation(confirm),
            factory.template(choose),
            factory.resumeFile(download),
        )
    }

    /**
     * What this module answers when other modules say something happened: a sent application freezes its resume, a
     * returned one unfreezes it, and a deleted account has its resumes and frozen copies erased.
     */
    public val subscribers: List<EventSubscriber<*>> by lazy {
        listOf(
            FreezeResumeOnJobApplicationSentSubscriber(resumes, snapshots, resumeContacts.query),
            UnfreezeResumeOnJobApplicationReturnedToNotSentSubscriber(resumes, snapshots),
            EraseResumesOnAccountDeletedSubscriber(resumes, snapshots),
        )
    }

    override fun toString(): String = "ResumeWiring"
}
