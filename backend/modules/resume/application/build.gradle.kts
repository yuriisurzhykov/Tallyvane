plugins {
    id("tallyvane.pure-module")
    `java-test-fixtures`
}

dependencies {
    // `api`: the ports and models speak in the resume types of the domain.
    api(projects.modules.resume.domain)
    api(projects.platform.kernel)
    // `api`: the module graph draws the edge to platform events, so the application declares it.
    api(projects.platform.events)

    testFixturesApi(projects.platform.kernel)
    testFixturesApi(projects.modules.resume.domain)
    testFixturesImplementation(testFixtures(projects.platform.kernel))
    testFixturesImplementation(libs.kotest.runner.junit5)
    testFixturesImplementation(libs.kotest.assertions.core)
    testFixturesImplementation(libs.kotlinx.coroutines.core)

    testImplementation(testFixtures(project()))
    testImplementation(testFixtures(projects.platform.kernel))
    testImplementation(libs.kotlinx.coroutines.core)
}
