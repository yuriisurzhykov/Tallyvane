plugins {
    id("tallyvane.pure-module")
}

dependencies {
    // `api`: comparisons are made for accounts and vacancies, named with the kernel's ids.
    api(projects.platform.kernel)

    testImplementation(testFixtures(projects.platform.kernel))
}
