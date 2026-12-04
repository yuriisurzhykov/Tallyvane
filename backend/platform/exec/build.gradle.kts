plugins {
    id("tallyvane.kotlin-module")
    // The fake is consumed by other modules' tests; `src/test` is not visible across a project
    // boundary and `src/main` would ship it (ADR-044).
    `java-test-fixtures`
}

dependencies {
    api(projects.platform.kernel)
    implementation(libs.kotlinx.coroutines.core)
}
