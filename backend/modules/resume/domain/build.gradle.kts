plugins {
    id("tallyvane.pure-module")
}

dependencies {
    // `api`: a resume is made of facts and ids named with the kernel's types.
    api(projects.platform.kernel)

    testImplementation(testFixtures(projects.platform.kernel))
}
