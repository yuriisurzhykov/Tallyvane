package tallyvane.server

import tallyvane.platform.events.EventSubscriber
import tallyvane.platform.http.RouteModule
import tallyvane.platform.llm.masking.PersonalValuesProvider
import tallyvane.resumecontacts.application.published.PublishedResumeContactDetailsQuery
import tallyvane.resumecontacts.application.subscriber.EraseResumeContactDetailsOnAccountDeletedSubscriber
import tallyvane.resumecontacts.application.usecase.save.SaveResumeContactDetailsUseCase
import tallyvane.resumecontacts.application.usecase.show.ShowResumeContactDetailsUseCase
import tallyvane.resumecontacts.contract.query.ResumeContactDetailsQuery
import tallyvane.resumecontacts.infrastructure.factory.ResumeContactsInfrastructureFactory
import tallyvane.resumecontacts.web.factory.ResumeContactsRoutesFactory

/**
 * `resumecontacts`: the contact details a person puts in the header of their résumé. They are shown and saved, never
 * sent to the model, and forgotten when their account is deleted.
 *
 * Nothing here touches a database until a request or an event asks for it; the adapters run inside the transaction of
 * whoever asks.
 */
public class ResumeContactsWiring(private val platform: PlatformWiring) {
    private val storage = ResumeContactsInfrastructureFactory()

    private val show: ShowResumeContactDetailsUseCase by lazy {
        ShowResumeContactDetailsUseCase.ShowResumeContactDetails(
            storage.repository(),
            platform.persistence.transactions,
        )
    }

    private val save: SaveResumeContactDetailsUseCase by lazy {
        SaveResumeContactDetailsUseCase.SaveResumeContactDetails(
            storage.repository(),
            platform.persistence.transactions,
            storage.phoneNumbers(),
        )
    }

    /**
     * The contact details of an account, for the module that builds a résumé header.
     */
    public val query: ResumeContactDetailsQuery by lazy { PublishedResumeContactDetailsQuery(storage.repository()) }

    /**
     * The personal values the model layer hides from the model when it asks about an account.
     */
    public val personalValues: PersonalValuesProvider by lazy {
        storage.personalValues(storage.repository(), platform.persistence.bookkeeping)
    }

    /**
     * The routes this module serves.
     */
    public val routes: List<RouteModule> by lazy {
        val factory = ResumeContactsRoutesFactory()
        listOf(factory.resumeContactDetails(show), factory.savingResumeContactDetails(save))
    }

    /**
     * What this module answers when other modules say something happened: an account being deleted erases its
     * contact details, in the transaction of the deletion (ADR-090).
     */
    public val subscribers: List<EventSubscriber<*>> by lazy {
        listOf(EraseResumeContactDetailsOnAccountDeletedSubscriber(storage.repository()))
    }

    override fun toString(): String = "ResumeContactsWiring"
}
