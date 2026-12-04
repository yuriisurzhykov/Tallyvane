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
    // `api`: the use cases take the event publisher, and whoever builds them needs the type.
    api(projects.platform.events)

    testFixturesApi(projects.platform.kernel)
    testFixturesApi(projects.platform.events)
    testFixturesApi(projects.modules.experience.domain)
    testFixturesImplementation(testFixtures(projects.platform.kernel))
    testFixturesImplementation(libs.kotest.runner.junit5)
    testFixturesImplementation(libs.kotest.assertions.core)
    testFixturesImplementation(libs.kotlinx.coroutines.core)

    testImplementation(testFixtures(project()))
    testImplementation(testFixtures(projects.modules.catalog.contract))
    testImplementation(testFixtures(projects.platform.kernel))
    testImplementation(libs.kotlinx.coroutines.core)
}
