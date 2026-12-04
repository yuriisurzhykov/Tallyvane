plugins {
    id("tallyvane.pure-module")
}

dependencies {
    // `api`: every contract layer may name the kernel, and `modules.yaml` requires the edge to be drawn.
    api(projects.platform.kernel)
    // `api`: the events of this module are `DomainEvent`s, and whoever listens needs the type.
    api(projects.platform.events)
    // `api`: `reads: [identity]` makes the contract layer name the contract of the module it reads.
    api(projects.modules.identity.contract)
    // `api`: `reads: [catalog]` makes the contract layer name the contract of the module it reads.
    api(projects.modules.catalog.contract)
}
