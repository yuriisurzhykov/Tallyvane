plugins {
    id("tallyvane.web-module")
    // Generates the serializer of the response body.
    alias(libs.plugins.kotlin.serialization)
}

dependencies {
    // `api`: the composition root builds the routes from the use case they call.
    api(projects.modules.speechrecognition.application)
    // `api`: every route here is a `RouteModule`, and whoever mounts one needs the type.
    api(projects.platform.http)
    implementation(projects.platform.kernel)
    implementation(projects.platform.idempotency)
    implementation(libs.ktor.server.core)
    implementation(libs.kotlinx.serialization.json)

    testImplementation(libs.ktor.server.test.host)
    testImplementation(libs.ktor.server.cio)
    testImplementation(libs.ktor.server.content.negotiation)
    testImplementation(libs.ktor.serialization.kotlinx.json)
    testImplementation(testFixtures(projects.platform.http))
    testImplementation(testFixtures(projects.platform.kernel))
    testImplementation(testFixtures(projects.platform.idempotency))
}
