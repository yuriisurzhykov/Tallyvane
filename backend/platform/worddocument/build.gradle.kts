plugins {
    id("tallyvane.pure-module")
}

dependencies {
    api(projects.platform.kernel)
    // Kept off the compile classpath of every consumer: no module can name a POI type, so the library can be replaced here alone.
    implementation(libs.apache.poi.ooxml)
}
