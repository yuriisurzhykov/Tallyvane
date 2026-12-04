plugins {
    id("tallyvane.pure-module")
}

dependencies {
    // `api`: applications are named with the kernel's ids, clocks and failures.
    api(projects.platform.kernel)

    testImplementation(testFixtures(projects.platform.kernel))
}
