plugins {
    id("tallyvane.pure-module")
}

dependencies {
    // `api`: the port and the outcome speak in the configuration of the domain.
    api(projects.modules.speechrecognition.domain)
    // `api`: the use case implements the kernel's marker, and whoever mounts it needs the type.
    api(projects.platform.kernel)
    // Not used yet; `modules.yaml` requires the edge on every application layer.
    implementation(projects.platform.events)
}
