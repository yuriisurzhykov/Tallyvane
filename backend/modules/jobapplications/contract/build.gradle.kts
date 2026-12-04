plugins {
    id("tallyvane.pure-module")
}

dependencies {
    // `api`: every contract layer may name the kernel, and `modules.yaml` requires the edge to be drawn.
    // `api`: the contract names the accounts of `identity` and the vacancies of `vacancies`, as their contracts do.
    api(projects.modules.identity.contract)
    api(projects.modules.vacancies.contract)
    api(projects.platform.kernel)
    // `api`: the events of this module are `DomainEvent`s, and whoever listens needs the type.
    api(projects.platform.events)
}
