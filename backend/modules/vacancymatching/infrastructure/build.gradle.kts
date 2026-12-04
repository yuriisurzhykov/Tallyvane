plugins {
    id("tallyvane.adapter-module")
    id("tallyvane.integration-test")
    // Reads the model's JSON answers.
    alias(libs.plugins.kotlin.serialization)
}

dependencies {
    implementation(projects.modules.vacancymatching.application)
    // Not used yet; `modules.yaml` requires the edge on every infrastructure layer.
    implementation(projects.modules.vacancymatching.contract)
    // `implementation`: the coverage is asked of the language model, and the spec of that call is written here.
    implementation(projects.platform.llm)
    implementation(libs.exposed.core)
    implementation(libs.exposed.jdbc)
    implementation(libs.exposed.kotlin.datetime)
    implementation(libs.kotlinx.serialization.json)

    testImplementation(testFixtures(projects.modules.vacancymatching.application))
    testImplementation(testFixtures(projects.platform.kernel))
    testImplementation(testFixtures(projects.platform.llm))

    integrationTestImplementation(testFixtures(projects.modules.vacancymatching.application))
    integrationTestImplementation(testFixtures(projects.platform.persistence))
    integrationTestImplementation(testFixtures(projects.platform.kernel))
    integrationTestImplementation(projects.platform.persistence)
    integrationTestImplementation(projects.platform.kernel)
    integrationTestImplementation(libs.kotest.runner.junit5)
    integrationTestImplementation(libs.kotest.assertions.core)
    integrationTestImplementation(libs.kotlinx.coroutines.core)
    integrationTestRuntimeOnly(libs.postgresql)
}
