plugins {
    id("tallyvane.adapter-module")
    id("tallyvane.integration-test")
    // Reads the model's JSON answers.
    alias(libs.plugins.kotlin.serialization)
}

dependencies {
    implementation(projects.modules.resume.application)
    // The language model writes the lines, and the specs of those calls are written in this module.
    implementation(projects.platform.llm)
    // Word files are written by the platform writer, and a PDF is read back with PDFBox to check it.
    implementation(projects.platform.worddocument)
    // The PDF is made by the Typst compiler, which is started through the platform's external process runner.
    implementation(projects.platform.exec)
    implementation(libs.kotlinx.coroutines.core)
    implementation(libs.pdfbox)
    implementation(libs.exposed.core)
    implementation(libs.exposed.jdbc)
    implementation(libs.exposed.kotlin.datetime)
    implementation(libs.kotlinx.serialization.json)

    testImplementation(testFixtures(projects.modules.resume.application))
    testImplementation(testFixtures(projects.platform.kernel))
    testImplementation(testFixtures(projects.platform.llm))

    integrationTestImplementation(testFixtures(projects.modules.resume.application))
    integrationTestImplementation(testFixtures(projects.platform.persistence))
    integrationTestImplementation(testFixtures(projects.platform.kernel))
    integrationTestImplementation(projects.platform.persistence)
    integrationTestImplementation(projects.platform.kernel)
    integrationTestImplementation(libs.kotest.runner.junit5)
    integrationTestImplementation(libs.kotest.assertions.core)
    integrationTestImplementation(libs.kotlinx.coroutines.core)
    integrationTestRuntimeOnly(libs.postgresql)
}
