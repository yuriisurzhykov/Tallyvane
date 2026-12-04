plugins {
    id("tallyvane.pure-module")
    `java-test-fixtures`
}

dependencies {
    // `api`: the ports and the policies speak in the steps and reminders of the domain.
    api(projects.modules.nextstep.domain)
    // `api`: `reads: [identity, experience, jobapplications, vacancymatching]` makes the application layer name the
    // contracts of all four.
    api(projects.modules.identity.contract)
    api(projects.modules.experience.contract)
    api(projects.modules.jobapplications.contract)
    api(projects.modules.vacancymatching.contract)
    api(projects.platform.kernel)
    // `api`: the subscriber is an `EventSubscriber`, and whoever registers it needs the type.
    api(projects.platform.events)
    // The reminder sweep waits between passes with `delay`.
    implementation(libs.kotlinx.coroutines.core)

    testFixturesApi(projects.platform.kernel)
    testFixturesApi(projects.modules.nextstep.domain)
    testFixturesApi(projects.modules.experience.contract)
    testFixturesApi(projects.modules.jobapplications.contract)
    testFixturesApi(projects.modules.vacancymatching.contract)
    testFixturesImplementation(testFixtures(projects.platform.kernel))
    testFixturesImplementation(libs.kotest.runner.junit5)
    testFixturesImplementation(libs.kotest.assertions.core)
    testFixturesImplementation(libs.kotlinx.coroutines.core)

    testImplementation(testFixtures(project()))
    testImplementation(testFixtures(projects.platform.kernel))
    testImplementation(libs.kotlinx.coroutines.core)
}
