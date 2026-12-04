plugins {
    id("tallyvane.pure-module")
    `java-test-fixtures`
}

dependencies {
    // `api`: the ports and outcomes speak in the vacancies of the domain.
    api(projects.modules.vacancies.domain)
    // `api`: the published query implements the contract, and whoever mounts it needs the type.
    api(projects.modules.vacancies.contract)
    // `api`: the subscriber answers `AccountDeleted`, which `identity` publishes through its contract.
    api(projects.modules.identity.contract)
    // `api`: the vacancy ports name the contract of the catalog, the list of skills the model may credit.
    api(projects.modules.catalog.contract)
    api(projects.platform.kernel)
    // `api`: the use cases take the event publisher, and whoever builds them needs the type.
    api(projects.platform.events)

    testFixturesApi(projects.platform.kernel)
    testFixturesApi(projects.platform.events)
    testFixturesApi(projects.modules.vacancies.domain)
    testFixturesImplementation(testFixtures(projects.platform.kernel))
    testFixturesImplementation(libs.kotest.runner.junit5)
    testFixturesImplementation(libs.kotest.assertions.core)
    testFixturesImplementation(libs.kotlinx.coroutines.core)

    testImplementation(testFixtures(project()))
    testImplementation(testFixtures(projects.modules.catalog.contract))
    testImplementation(testFixtures(projects.platform.kernel))
    testImplementation(libs.kotlinx.coroutines.core)
}
