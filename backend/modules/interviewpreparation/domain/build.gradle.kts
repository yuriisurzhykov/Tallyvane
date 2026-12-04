plugins {
    id("tallyvane.pure-module")
}

dependencies {
    // `api`: the briefing is named with the kernel's ids, as every domain layer is; the graph check requires it.
    api(projects.platform.kernel)

    testImplementation(testFixtures(projects.platform.kernel))
}
