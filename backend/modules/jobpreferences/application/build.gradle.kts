plugins {
    id("tallyvane.pure-module")
    // The fakes and the conformance suite of the repository are run by the infrastructure tests too (ADR-046).
    `java-test-fixtures`
}

dependencies {
    // `api`: the ports and outcomes speak in the preferences of the domain.
    api(projects.modules.jobpreferences.domain)
    // `api`: the subscriber answers `AccountDeleted`, which `identity` publishes through its contract.
    api(projects.modules.identity.contract)
    api(projects.platform.kernel)
    // `implementation`: the subscriber implements the event contract of the platform.
    implementation(projects.platform.events)

    testFixturesApi(projects.platform.kernel)
    testFixturesApi(projects.modules.jobpreferences.domain)
    testFixturesImplementation(testFixtures(projects.platform.kernel))
    testFixturesImplementation(libs.kotest.runner.junit5)
    testFixturesImplementation(libs.kotest.assertions.core)
    testFixturesImplementation(libs.kotlinx.coroutines.core)

    testImplementation(testFixtures(project()))
    testImplementation(testFixtures(projects.platform.kernel))
    testImplementation(libs.kotlinx.coroutines.core)
}
