plugins {
    id("tallyvane.kotlin-module")
    id("tallyvane.integration-test")
    id("application")
}

application {
    // The class, not `ApplicationKt`: `no-top-level-functions` covers `server/`, and ADR-010
    // records why a recorded exception was not spent on the entry point.
    mainClass.set("tallyvane.server.Application")
}

dependencies {
    // `health` brings `http`, `observability` and `kernel` with it as `api`, but naming them
    // here anyway: a composition root that depends on a platform module only by accident of
    // someone else's `api` edge is a root whose dependencies are not reviewable.
    implementation(projects.platform.kernel)
    implementation(projects.platform.events)
    implementation(projects.platform.idempotency)
    implementation(projects.platform.persistence)
    implementation(projects.platform.observability)
    implementation(projects.platform.http)
    implementation(projects.platform.health)
    implementation(projects.platform.notification)
    // The root names the process runner it hands to the résumé wiring, which starts the Typst program.
    implementation(projects.platform.exec)
    // Each capability the process serves, by the layers the root wires: the use cases, the adapters that
    // keep their state, and the routes.
    implementation(projects.modules.identity.contract)
    implementation(projects.modules.identity.application)
    implementation(projects.modules.identity.infrastructure)
    implementation(projects.modules.identity.web)
    implementation(projects.modules.journal.contract)
    implementation(projects.modules.journal.application)
    implementation(projects.modules.journal.infrastructure)
    implementation(projects.modules.journal.web)
    implementation(projects.modules.authentication.contract)
    implementation(projects.modules.authentication.application)
    implementation(projects.modules.authentication.infrastructure)
    implementation(projects.modules.authentication.web)
    implementation(projects.modules.sessions.domain)
    implementation(projects.modules.sessions.application)
    implementation(projects.modules.sessions.infrastructure)
    implementation(projects.modules.sessions.web)
    implementation(projects.platform.llm)
    implementation(projects.modules.catalog.contract)
    implementation(projects.modules.catalog.infrastructure)
    implementation(projects.modules.stories.contract)
    implementation(projects.modules.stories.domain)
    implementation(projects.modules.stories.application)
    implementation(projects.modules.stories.infrastructure)
    implementation(projects.modules.stories.web)
    implementation(projects.modules.career.application)
    implementation(projects.modules.career.infrastructure)
    implementation(projects.modules.career.web)
    implementation(projects.modules.models.application)
    implementation(projects.modules.models.infrastructure)
    implementation(projects.modules.models.web)
    implementation(projects.modules.jobpreferences.application)
    implementation(projects.modules.jobpreferences.infrastructure)
    implementation(projects.modules.jobpreferences.web)
    implementation(projects.modules.resumecontacts.contract)
    implementation(projects.modules.resumecontacts.application)
    implementation(projects.modules.resumecontacts.infrastructure)
    implementation(projects.modules.resumecontacts.web)
    implementation(projects.modules.vacancies.contract)
    implementation(projects.modules.vacancies.application)
    implementation(projects.modules.vacancies.infrastructure)
    implementation(projects.modules.vacancies.web)
    implementation(projects.platform.webpage)
    implementation(projects.modules.experience.contract)
    implementation(projects.modules.experience.application)
    implementation(projects.modules.experience.infrastructure)
    implementation(projects.modules.experience.web)
    implementation(projects.modules.jobapplications.contract)
    implementation(projects.modules.jobapplications.application)
    implementation(projects.modules.jobapplications.infrastructure)
    implementation(projects.modules.jobapplications.web)
    implementation(projects.modules.vacancymatching.contract)
    implementation(projects.modules.vacancymatching.application)
    implementation(projects.modules.vacancymatching.infrastructure)
    implementation(projects.modules.vacancymatching.web)
    implementation(projects.modules.resume.application)
    implementation(projects.modules.resume.infrastructure)
    implementation(projects.modules.resume.web)
    implementation(projects.modules.speechrecognition.application)
    implementation(projects.modules.speechrecognition.infrastructure)
    implementation(projects.modules.speechrecognition.web)
    implementation(libs.kotlinx.coroutines.core)
    implementation(libs.ktor.server.core)
    implementation(libs.ktor.server.cio)
    // The composition root is the one place allowed to know which logging backend is installed:
    // slf4j has no API for setting a level, and ADR-056 puts the level under configuration.
    implementation(libs.logback.classic)
    runtimeOnly(libs.postgresql)
    runtimeOnly(libs.flyway.database.postgresql)

    testImplementation(testFixtures(projects.platform.kernel))

    integrationTestImplementation(testFixtures(projects.platform.persistence))
    integrationTestImplementation(testFixtures(projects.platform.kernel))
    // A case mounts the real edge over the real database with a route of its own, so it names the
    // edge, the ledger it asks and the engine it runs on, as `Wiring` does.
    integrationTestImplementation(projects.platform.http)
    // A case that signs somebody in plants what a completed sign-in would have left, through the same
    // adapters the process reads with.
    integrationTestImplementation(projects.modules.identity.contract)
    integrationTestImplementation(projects.modules.identity.application)
    integrationTestImplementation(projects.modules.identity.infrastructure)
    integrationTestImplementation(projects.modules.sessions.domain)
    integrationTestImplementation(projects.modules.sessions.application)
    integrationTestImplementation(projects.modules.sessions.infrastructure)
    integrationTestImplementation(projects.platform.idempotency)
    integrationTestImplementation(libs.ktor.server.cio)
    // The suite talks HTTP, so it names statuses in Ktor's vocabulary rather than as bare numbers.
    integrationTestImplementation(libs.ktor.server.core)
    integrationTestImplementation(libs.kotest.runner.junit5)
    integrationTestImplementation(libs.kotest.assertions.core)
    integrationTestImplementation(libs.kotlinx.coroutines.core)
    integrationTestImplementation(libs.testcontainers.postgresql)
    // A case that closes the pool has to issue a real statement to notice: an empty transaction
    // never asks the pool for a connection, so Exposed is named here rather than borrowed.
    integrationTestImplementation(libs.exposed.core)
    integrationTestImplementation(libs.exposed.jdbc)
    integrationTestRuntimeOnly(libs.postgresql)
}
