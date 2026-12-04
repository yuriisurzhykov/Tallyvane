plugins {
    id("tallyvane.adapter-module")
    id("tallyvane.integration-test")
    alias(libs.plugins.kotlin.serialization)
}

dependencies {
    implementation(projects.modules.vacancies.application)
    implementation(projects.modules.vacancies.contract)
    // `implementation`: the model answers are read here, and the spec of each call is written here.
    implementation(projects.platform.llm)
    // `implementation`: the page fetcher is the one the platform builds, and this adapter wraps it.
    implementation(projects.platform.webpage)
    implementation(libs.exposed.core)
    implementation(libs.exposed.jdbc)
    implementation(libs.exposed.kotlin.datetime)
    implementation(libs.kotlinx.serialization.json)

    testImplementation(testFixtures(projects.modules.vacancies.application))
    testImplementation(testFixtures(projects.platform.kernel))
    testImplementation(testFixtures(projects.platform.llm))
    testImplementation(testFixtures(projects.platform.webpage))

    integrationTestImplementation(testFixtures(projects.modules.vacancies.application))
    integrationTestImplementation(testFixtures(projects.platform.persistence))
    integrationTestImplementation(testFixtures(projects.platform.kernel))
    integrationTestImplementation(projects.platform.persistence)
    integrationTestImplementation(projects.platform.kernel)
    integrationTestImplementation(libs.kotest.runner.junit5)
    integrationTestImplementation(libs.kotest.assertions.core)
    integrationTestImplementation(libs.kotlinx.coroutines.core)
    integrationTestRuntimeOnly(libs.postgresql)
}
