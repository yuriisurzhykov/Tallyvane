plugins {
    id("tallyvane.pure-module")
}

dependencies {
    // `api`: an entry is recorded from `UntrustedText`, and everything is named with the kernel's ids.
    api(projects.platform.kernel)

    testImplementation(testFixtures(projects.platform.kernel))
}
