plugins {
    id("tallyvane.pure-module")
}

dependencies {
    // `api`: the graph check requires every domain layer to declare the kernel, as the other domain modules do.
    api(projects.platform.kernel)
}
