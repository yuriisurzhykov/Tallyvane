plugins {
    id("tallyvane.pure-module")
}

dependencies {
    // `api`: contact details are kept for an account, named with the kernel's ids.
    api(projects.platform.kernel)

    testImplementation(testFixtures(projects.platform.kernel))
}
