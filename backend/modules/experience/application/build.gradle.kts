plugins {
    id("tallyvane.pure-module")
    // The fakes and the conformance suites of the ports are run by the infrastructure tests too (ADR-046).
    `java-test-fixtures`
}

dependencies {
    api(projects.modules.experience.domain)
    api(projects.modules.experience.contract)
    // `api`: `reads: [identity, catalog]` makes the application layer name the contracts of both.
    api(projects.modules.identity.contract)
    api(projects.modules.catalog.contract)
    api(projects.platform.kernel)
    // Not used yet; `modules.yaml` requires the edge on every application layer.
    implementation(projects.platform.events)

    testFixturesApi(projects.platform.kernel)
    testFixturesApi(projects.modules.experience.domain)
    testFixturesImplementation(testFixtures(projects.platform.kernel))
    testFixturesImplementation(libs.kotest.runner.junit5)
    testFixturesImplementation(libs.kotest.assertions.core)
    testFixturesImplementation(libs.kotlinx.coroutines.core)

    testImplementation(testFixtures(project()))
    testImplementation(testFixtures(projects.platform.kernel))
    testImplementation(libs.kotlinx.coroutines.core)
}
