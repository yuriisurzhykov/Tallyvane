plugins {
    id("tallyvane.pure-module")
    `java-test-fixtures`
}

dependencies {
    // `api`: the ports and outcomes speak in the comparisons of the domain.
    api(projects.modules.vacancymatching.domain)
    // `api`: the published query implements the contract, and whoever mounts it needs the type.
    api(projects.modules.vacancymatching.contract)
    // `api`: `reads: [identity, vacancies, experience]` makes the application layer name the contracts of all three.
    api(projects.modules.identity.contract)
    api(projects.modules.vacancies.contract)
    api(projects.modules.experience.contract)
    api(projects.platform.kernel)
    // `api`: the subscribers are `EventSubscriber`s, and whoever registers them needs the type.
    api(projects.platform.events)

    testFixturesApi(projects.platform.kernel)
    testFixturesApi(projects.platform.events)
    testFixturesApi(projects.modules.vacancymatching.domain)
    testFixturesImplementation(testFixtures(projects.platform.kernel))
    testFixturesImplementation(libs.kotest.runner.junit5)
    testFixturesImplementation(libs.kotest.assertions.core)
    testFixturesImplementation(libs.kotlinx.coroutines.core)

    testImplementation(testFixtures(project()))
    testImplementation(testFixtures(projects.platform.kernel))
    testImplementation(libs.kotlinx.coroutines.core)
}
