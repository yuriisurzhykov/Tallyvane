package tallyvane.server

import tallyvane.jobpreferences.application.subscriber.EraseJobSearchPreferencesOnAccountDeletedSubscriber
import tallyvane.jobpreferences.application.usecase.save.SaveJobSearchPreferencesUseCase
import tallyvane.jobpreferences.application.usecase.show.ShowJobSearchPreferencesUseCase
import tallyvane.jobpreferences.infrastructure.factory.JobPreferencesInfrastructureFactory
import tallyvane.jobpreferences.web.factory.JobPreferencesRoutesFactory
import tallyvane.platform.events.EventSubscriber
import tallyvane.platform.http.RouteModule

/**
 * `jobpreferences`: the job a signed-in person is looking for, kept and shown, and forgotten when their account is
 * deleted.
 *
 * Nothing here touches a database until a request or an event asks for it; the adapters run inside the transaction of
 * whoever asks.
 */
public class JobPreferencesWiring(private val platform: PlatformWiring) {
    private val storage = JobPreferencesInfrastructureFactory()

    private val show: ShowJobSearchPreferencesUseCase by lazy {
        ShowJobSearchPreferencesUseCase.ShowJobSearchPreferences(
            storage.preferences(),
            platform.persistence.transactions,
        )
    }

    private val save: SaveJobSearchPreferencesUseCase by lazy {
        SaveJobSearchPreferencesUseCase.SaveJobSearchPreferences(
            storage.preferences(),
            platform.persistence.transactions,
        )
    }

    /**
     * The routes this module serves.
     */
    public val routes: List<RouteModule> by lazy {
        val factory = JobPreferencesRoutesFactory()
        listOf(factory.jobSearchPreferences(show), factory.savingJobSearchPreferences(save))
    }

    /**
     * What this module answers when other modules say something happened: an account being deleted erases its
     * job preferences, in the transaction of the deletion (ADR-090).
     */
    public val subscribers: List<EventSubscriber<*>> by lazy {
        listOf(EraseJobSearchPreferencesOnAccountDeletedSubscriber(storage.preferences()))
    }

    override fun toString(): String = "JobPreferencesWiring"
}
