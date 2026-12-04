plugins {
    id("tallyvane.pure-module")
    // The fake is consumed by other modules' tests; `src/test` is not visible across a project boundary and
    // `src/main` would ship it (ADR-044).
    `java-test-fixtures`
}

dependencies {
    api(projects.platform.kernel)
    implementation(libs.kotlinx.coroutines.core)
    // The one outbound call of the platform. Nothing outside this module names it.
    implementation(libs.okhttp)

    // Test-only certificates for the TLS name check against a local HTTPS server.
    testImplementation(libs.okhttp.tls)
    testImplementation(testFixtures(projects.platform.kernel))
}
