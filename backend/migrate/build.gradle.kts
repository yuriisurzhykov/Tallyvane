plugins {
    id("tallyvane.kotlin-module")
    id("application")
}

application {
    mainClass.set("tallyvane.migrate.MigrateKt")
}

dependencies {
    implementation(projects.platform.persistence)
    // A module's migrations are found on the classpath (ADR-059), so the module that owns them has to
    // be on this one. Nothing is called from it: this command only applies what it carries.
    runtimeOnly(projects.modules.authentication.infrastructure)
    runtimeOnly(projects.modules.identity.infrastructure)
    runtimeOnly(projects.modules.journal.infrastructure)
    runtimeOnly(projects.modules.sessions.infrastructure)
    runtimeOnly(projects.platform.llm)
    runtimeOnly(projects.modules.stories.infrastructure)
    runtimeOnly(projects.modules.experience.infrastructure)
    runtimeOnly(projects.modules.career.infrastructure)
    runtimeOnly(projects.modules.jobpreferences.infrastructure)
    runtimeOnly(projects.modules.resumecontacts.infrastructure)
    runtimeOnly(projects.modules.vacancies.infrastructure)
    runtimeOnly(projects.modules.jobapplications.infrastructure)
    runtimeOnly(projects.modules.vacancymatching.infrastructure)
    runtimeOnly(projects.modules.nextstep.infrastructure)
    runtimeOnly(projects.modules.resume.infrastructure)
    runtimeOnly(libs.postgresql)
    runtimeOnly(libs.flyway.database.postgresql)
}
