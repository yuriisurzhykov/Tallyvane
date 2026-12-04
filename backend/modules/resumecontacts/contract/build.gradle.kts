plugins {
    id("tallyvane.pure-module")
}

dependencies {
    // `api`: every contract layer may name the kernel, and `modules.yaml` requires the edge to be drawn.
    api(projects.platform.kernel)
    // `api`: the contract layer of a module that publishes or answers events names the events edge.
    api(projects.platform.events)
    // `api`: `reads: [identity]` makes the contract layer name the contract of the module it reads.
    api(projects.modules.identity.contract)
}
