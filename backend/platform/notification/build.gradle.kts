plugins {
    id("tallyvane.pure-module")
    // `NotificationSenderFake` is consumed by other modules' tests; `src/test` is not visible across a
    // project boundary and `src/main` would ship the fake (ADR-044).
    `java-test-fixtures`
}

dependencies {
    api(projects.platform.kernel)
    api(libs.slf4j.api)
    api(libs.kotlinx.coroutines.core)

    testImplementation(testFixtures(projects.platform.kernel))
}
