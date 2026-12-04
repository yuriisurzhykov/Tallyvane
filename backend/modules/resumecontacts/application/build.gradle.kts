plugins {
    id("tallyvane.pure-module")
    `java-test-fixtures`
}

dependencies {
    // `api`: the ports and outcomes speak in the details of the domain.
    api(projects.modules.resumecontacts.domain)
    // `api`: the published query implements the contract, and whoever mounts it needs the type.
    api(projects.modules.resumecontacts.contract)
    // `api`: the subscriber answers `AccountDeleted`, which `identity` publishes through its contract.
    api(projects.modules.identity.contract)
    api(projects.platform.kernel)
    // `implementation`: the subscriber implements the event contract of the platform.
    implementation(projects.platform.events)

    testFixturesApi(projects.platform.kernel)
    testFixturesApi(projects.modules.resumecontacts.domain)
    testFixturesImplementation(testFixtures(projects.platform.kernel))
    testFixturesImplementation(libs.kotest.runner.junit5)
    testFixturesImplementation(libs.kotest.assertions.core)
    testFixturesImplementation(libs.kotlinx.coroutines.core)

    testImplementation(testFixtures(project()))
    testImplementation(testFixtures(projects.platform.kernel))
    testImplementation(libs.kotlinx.coroutines.core)
}
