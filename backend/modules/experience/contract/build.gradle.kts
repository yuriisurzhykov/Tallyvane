plugins {
    id("tallyvane.pure-module")
}

dependencies {
    // `api`: the views and commands speak in the kernel's `UntrustedText`.
    api(projects.platform.kernel)
    // `api`: `WorkExperienceChangedEvent` is a `DomainEvent`, and whoever answers it names that type too.
    api(projects.platform.events)
    // Not used yet; `modules.yaml` requires the edge to every module this one reads.
    api(projects.modules.identity.contract)
    api(projects.modules.catalog.contract)
}
