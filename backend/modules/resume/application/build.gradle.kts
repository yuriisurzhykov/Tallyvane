plugins {
    id("tallyvane.pure-module")
    `java-test-fixtures`
}

dependencies {
    // `api`: the ports and models speak in the resume types of the domain.
    api(projects.modules.resume.domain)
    api(projects.platform.kernel)
    // `api`: the module graph draws the edge to platform events, so the application declares it.
    api(projects.platform.events)
    // `api`: `reads` names these contracts, and the flows take the types they publish.
    api(projects.modules.vacancies.contract)
    api(projects.modules.experience.contract)
    api(projects.modules.vacancymatching.contract)
    api(projects.modules.resumecontacts.contract)
    api(projects.modules.jobapplications.contract)
    // `api`: `reads: [catalog]` names the skill list the line check takes its known names from.
    api(projects.modules.catalog.contract)
    // `api`: the account-deleted subscriber names the event of identity's contract.
    api(projects.modules.identity.contract)

    testFixturesApi(projects.platform.kernel)
    testFixturesApi(projects.modules.resume.domain)
    testFixturesImplementation(testFixtures(projects.platform.kernel))
    testFixturesImplementation(libs.kotest.runner.junit5)
    testFixturesImplementation(libs.kotest.assertions.core)
    testFixturesImplementation(libs.kotlinx.coroutines.core)

    testImplementation(testFixtures(project()))
    testImplementation(testFixtures(projects.modules.catalog.contract))
    testImplementation(testFixtures(projects.platform.kernel))
    testImplementation(libs.kotlinx.coroutines.core)
}
