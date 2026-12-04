package tallyvane.platform.http.city

import io.ktor.server.application.ApplicationCall

/**
 * Tells the city a request was sent from, or nothing when the edge did not say which.
 */
public fun interface ClientCityResolver {
    public fun resolve(call: ApplicationCall): ClientCity?
}
