package tallyvane.platform.http

import io.ktor.http.HttpMethod
import io.ktor.server.application.install
import io.ktor.server.routing.HttpMethodRouteSelector
import io.ktor.server.routing.Route
import io.ktor.server.routing.RouteSelector
import io.ktor.server.routing.RouteSelectorEvaluation
import io.ktor.server.routing.RoutingNode
import io.ktor.server.routing.RoutingResolveContext
import io.ktor.server.routing.getAllRoutes
import io.ktor.server.routing.route

/**
 * Mounts the modules, several of them on one base path where that is safe.
 *
 * A module that is alone on its base path is mounted exactly as it always was. Two or more may share
 * one, so `GET /x` and `PUT /x` can live in two modules, when they agree on [RouteModule.access] and
 * [RouteModule.door], and no HTTP method is registered by two of them and none of them has a handler
 * without a method. Each sharing module gets its own branch of the route tree, which keeps the methods
 * it registered apart from the others, and the methods are checked once the modules have registered them.
 *
 * @param routes the modules to mount, each under its own base path.
 * @param surfaces the application's two doors, handed to [DoorOnly] for every module that names one.
 */
internal class MountedRoutes(private val routes: List<RouteModule>, private val surfaces: Surfaces) {
    private val groups: Map<BasePath, List<RouteModule>> = routes.groupBy { module -> module.basePath }

    init {
        groups.forEach { (basePath, modules) -> requireSameAccessAndDoor(basePath, modules) }
    }

    /**
     * Registers every group on [root], each under its own base path.
     */
    fun mountUnder(root: Route) {
        groups.forEach { (basePath, modules) ->
            root.route(basePath.value) { mountGroup(basePath, modules) }
        }
    }

    private fun requireSameAccessAndDoor(basePath: BasePath, modules: List<RouteModule>) {
        require(modules.map { module -> module.access }.distinct().size <= 1) {
            "Modules at ${basePath.value} must share one access to share a base path, " +
                "but they differ: ${modules.joinToString { module -> module.javaClass.name }}"
        }
        require(modules.map { module -> module.door }.distinct().size <= 1) {
            "Modules at ${basePath.value} must share one door to share a base path, " +
                "but they differ: ${modules.joinToString { module -> module.javaClass.name }}"
        }
    }

    private fun Route.mountGroup(basePath: BasePath, modules: List<RouteModule>) {
        modules.first().door?.let { door ->
            install(DoorOnly) {
                this.door = door
                this.surfaces = this@MountedRoutes.surfaces
            }
        }
        if (modules.size == 1) {
            modules.single().install(this)
        } else {
            mountShared(basePath, modules)
        }
    }

    private fun Route.mountShared(basePath: BasePath, modules: List<RouteModule>) {
        val claimed = mutableSetOf<HttpMethod>()
        modules.forEach { module ->
            val branch = createChild(OwnBranch())
            module.install(branch)
            methodsOf(basePath, branch).forEach { method ->
                require(claimed.add(method)) {
                    "Two modules at ${basePath.value} both register ${method.value}, " +
                        "so one of them would never answer it"
                }
            }
        }
    }

    /**
     * The HTTP method of every handler [branch] holds, found by walking up from each handler to the branch.
     * A handler with no method above it is refused, because nothing could tell which module it belongs to.
     */
    private fun methodsOf(basePath: BasePath, branch: Route): List<HttpMethod> =
        (branch as RoutingNode).getAllRoutes().map { handler ->
            val method = methodAbove(handler, branch)
            require(method != null) {
                "A module at ${basePath.value} has a handler with no HTTP method, which cannot share its base path"
            }
            method
        }

    private fun methodAbove(handler: Route, branch: Route): HttpMethod? {
        var node: Route? = handler
        while (node != null && node !== branch) {
            (node.selector as? HttpMethodRouteSelector)?.let { selector -> return selector.method }
            node = node.parent
        }
        return null
    }

    /**
     * The branch one sharing module registers its routes under. It matches without consuming a path segment,
     * and each instance is equal only to itself, so [Route.createChild] gives every module a node of its own.
     */
    private class OwnBranch : RouteSelector() {
        public override suspend fun evaluate(
            context: RoutingResolveContext,
            segmentIndex: Int,
        ): RouteSelectorEvaluation = RouteSelectorEvaluation.Transparent

        override fun toString(): String = "OwnBranch"
    }

    override fun toString(): String = "MountedRoutes"
}
