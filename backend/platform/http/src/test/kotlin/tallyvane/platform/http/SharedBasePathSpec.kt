package tallyvane.platform.http

import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.string.shouldContain
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.put
import io.ktor.client.statement.bodyAsText
import io.ktor.http.HttpStatusCode
import io.ktor.server.response.respondText
import io.ktor.server.routing.Route
import io.ktor.server.routing.get
import io.ktor.server.routing.put
import io.ktor.server.testing.testApplication
import tallyvane.platform.http.problems.FailureTranslator
import tallyvane.platform.idempotency.LedgerFake
import tallyvane.platform.kernel.ClockFake
import tallyvane.platform.kernel.IdGeneratorFake
import tallyvane.platform.kernel.Surface
import tallyvane.platform.kernel.TransactionRunnerFake
import kotlin.time.Instant
import kotlin.uuid.Uuid

private val PERSON = Uuid.parse("00000000-0000-7000-8000-00000000000a")
private val SESSION = Uuid.parse("00000000-0000-7000-8000-0000000000e1")

private const val ADMIN_HOST = "admin.example.test"
private const val ADMIN_ORIGIN = "https://$ADMIN_HOST"
private const val KEY = "00000000-0000-0000-0000-000000000003"

/**
 * Reads the shared address with GET.
 */
private class Reader : RouteModule {
    override val basePath: BasePath = BasePath("/shared")

    override fun install(route: Route) {
        route.get { call.respondText("read") }
    }
}

/**
 * Writes the shared address with PUT.
 */
private class Writer : RouteModule {
    override val basePath: BasePath = BasePath("/shared")

    override fun install(route: Route) {
        route.put { call.respondText("written") }
    }
}

/**
 * Also reads the shared address with GET, so a GET clashes with [Reader].
 */
private class SecondReader : RouteModule {
    override val basePath: BasePath = BasePath("/shared")

    override fun install(route: Route) {
        route.get { call.respondText("read again") }
    }
}

/**
 * Reads the shared address with GET, but is open to anyone, so it differs from [Reader] in access.
 */
private class OpenReader : RouteModule {
    override val basePath: BasePath = BasePath("/shared")

    override val access: Access = Access.Public

    override fun install(route: Route) {
        route.get { call.respondText("open") }
    }
}

/**
 * Writes the shared address with PUT, but only through the administrators' door.
 */
private class AdminWriter : RouteModule {
    override val basePath: BasePath = BasePath("/shared")

    override val door: Surface = Surface.Admin

    override fun install(route: Route) {
        route.put { call.respondText("administered") }
    }
}

/**
 * Answers the shared address with no HTTP method at all.
 */
private class AnyMethod : RouteModule {
    override val basePath: BasePath = BasePath("/shared")

    override fun install(route: Route) {
        route.handle { call.respondText("any") }
    }
}

private fun api(vararg modules: RouteModule): Api = Api(
    routes = modules.toList(),
    failures = FailureTranslator.Chained(emptyList()),
    trace = TraceHeader(IdGeneratorFake()),
    ledger = LedgerFake(TransactionRunnerFake(), ClockFake(Instant.parse("2026-12-03T09:00:00Z"))),
    callers = Callers { Caller.Signed(PERSON, SESSION) },
    surfaces = Surfaces(APP_ORIGIN, ADMIN_ORIGIN),
)

class SharedBasePathSpec :
    StringSpec(
        {
            "two modules on one path answer their own methods, GET and PUT" {
                testApplication {
                    application { api(Reader(), Writer()).install(this) }

                    val read = client.get("/api/v1/shared")
                    val written = client.put("/api/v1/shared") {
                        header("Idempotency-Key", KEY)
                        fromApp()
                    }

                    read.status shouldBe HttpStatusCode.OK
                    read.bodyAsText() shouldBe "read"
                    written.status shouldBe HttpStatusCode.OK
                    written.bodyAsText() shouldBe "written"
                }
            }

            "a method nobody registered on a shared path is not answered 200" {
                testApplication {
                    application { api(Reader(), Writer()).install(this) }

                    val answer = client.delete("/api/v1/shared") {
                        header("Idempotency-Key", KEY)
                        fromApp()
                    }

                    answer.status shouldNotBe HttpStatusCode.OK
                }
            }

            "two modules registering the same method on one path are refused" {
                val refused = shouldThrow<IllegalArgumentException> {
                    testApplication {
                        application { api(Reader(), SecondReader()).install(this) }
                        startApplication()
                    }
                }

                refused.message.orEmpty() shouldContain "/shared"
            }

            "modules with different access on one path are refused" {
                val refused = shouldThrow<IllegalArgumentException> { api(Reader(), OpenReader()) }

                refused.message.orEmpty() shouldContain "/shared"
            }

            "modules with different doors on one path are refused" {
                val refused = shouldThrow<IllegalArgumentException> { api(Reader(), AdminWriter()) }

                refused.message.orEmpty() shouldContain "/shared"
            }

            "a method-less handler on a shared path is refused" {
                val refused = shouldThrow<IllegalArgumentException> {
                    testApplication {
                        application { api(Reader(), AnyMethod()).install(this) }
                        startApplication()
                    }
                }

                refused.message.orEmpty() shouldContain "/shared"
            }
        },
    )
