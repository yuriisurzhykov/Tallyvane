plugins {
    id("tallyvane.pure-module")
}

dependencies {
    // `api`: every contract layer may name the kernel, and `modules.yaml` requires the edge to be drawn.
    // `api`: `modules.yaml` declares this edge, and the graph check requires it drawn; the flows name account ids.
    api(projects.modules.identity.contract)
    // `api`: `modules.yaml` declares this edge, and the graph check requires it drawn; the flows name vacancies.
    api(projects.modules.vacancies.contract)
    // `api`: `modules.yaml` declares this edge, and the graph check requires it drawn; the flows name work experience.
    api(projects.modules.experience.contract)
    api(projects.platform.kernel)
    // `api`: `modules.yaml` allows a contract layer to name the events edge, and the graph check requires it to be drawn.
    api(projects.platform.events)
}
