plugins {
    id("tallyvane.pure-module")
}

dependencies {
    // `api`: `modules.yaml` requires the edge on the domain layer; the configuration uses no kernel type yet.
    api(projects.platform.kernel)
}
