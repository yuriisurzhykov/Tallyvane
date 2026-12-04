plugins {
    id("tallyvane.adapter-module")
    id("tallyvane.integration-test")
}

dependencies {
    implementation(projects.modules.resumecontacts.application)
    implementation(projects.modules.resumecontacts.contract)
    // The model layer hides the contact details from the model; the provider is implemented here.
    implementation(projects.platform.llm)
    implementation(libs.exposed.core)
    implementation(libs.exposed.jdbc)
    implementation(libs.exposed.kotlin.datetime)
    // Reads a typed phone number and gives it back in E.164; the domain never sees the library.
    implementation(libs.libphonenumber)

    testImplementation(testFixtures(projects.modules.resumecontacts.application))
    testImplementation(testFixtures(projects.platform.kernel))

    integrationTestImplementation(testFixtures(projects.modules.resumecontacts.application))
    integrationTestImplementation(testFixtures(projects.platform.persistence))
    integrationTestImplementation(testFixtures(projects.platform.kernel))
    integrationTestImplementation(projects.platform.persistence)
    integrationTestImplementation(projects.platform.kernel)
    integrationTestImplementation(libs.kotest.runner.junit5)
    integrationTestImplementation(libs.kotest.assertions.core)
    integrationTestImplementation(libs.kotlinx.coroutines.core)
    integrationTestRuntimeOnly(libs.postgresql)
}
