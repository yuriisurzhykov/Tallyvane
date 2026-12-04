plugins {
    id("tallyvane.adapter-module")
    id("tallyvane.integration-test")
    // Reads the model's JSON answers.
    alias(libs.plugins.kotlin.serialization)
}

dependencies {
    implementation(projects.modules.experience.application)
    implementation(projects.modules.experience.contract)
    implementation(projects.platform.llm)
    implementation(libs.exposed.core)
    implementation(libs.exposed.jdbc)
    implementation(libs.exposed.kotlin.datetime)
    implementation(libs.kotlinx.serialization.json)

    testImplementation(testFixtures(projects.modules.experience.application))
    testImplementation(testFixtures(projects.platform.kernel))
    testImplementation(testFixtures(projects.platform.llm))

    integrationTestImplementation(testFixtures(projects.modules.experience.application))
    integrationTestImplementation(testFixtures(projects.platform.persistence))
    integrationTestImplementation(testFixtures(projects.platform.kernel))
    integrationTestImplementation(projects.platform.persistence)
    integrationTestImplementation(projects.platform.kernel)
    integrationTestImplementation(libs.kotest.runner.junit5)
    integrationTestImplementation(libs.kotest.assertions.core)
    integrationTestImplementation(libs.kotlinx.coroutines.core)
    integrationTestRuntimeOnly(libs.postgresql)
}
