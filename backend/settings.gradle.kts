rootProject.name = "tallyvane"

enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")

pluginManagement {
    includeBuild("build-logic")
    repositories {
        gradlePluginPortal()
        mavenCentral()
    }
}

includeBuild("build-logic")

dependencyResolutionManagement {
    repositories {
        mavenCentral()
        gradlePluginPortal()
    }
}

// ---------------------------------------------------------------------------
// Platform — technical capabilities. Zero business logic, zero knowledge of
// any feature module. Nothing here may ever depend on modules/*.
// ---------------------------------------------------------------------------
include(":platform:kernel")
include(":platform:events")
include(":platform:persistence")
include(":platform:idempotency")
include(":platform:http")
include(":platform:outbox")
include(":platform:llm")
include(":platform:storage")
include(":platform:exec")
include(":platform:observability")
include(":platform:health")
include(":platform:mail")
include(":platform:notification")
include(":platform:worddocument")
include(":platform:webpage")

// ---------------------------------------------------------------------------
// Composition root and architecture tests.
// ---------------------------------------------------------------------------
include(":server")
include(":arch-tests")

// The one-shot migration command ADR-051 calls for: run by the deploy, never by the
// application at startup. Outside modules.yaml for the same reason `server` and
// `arch-tests` are — it is not a platform capability and not a feature.
include(":migrate")

// ---------------------------------------------------------------------------
// Spikes — code written to answer one question, kept so the answer stays
// checkable. Outside the Konsist scopes and outside modules.yaml on purpose;
// `check` compiles them and nothing else. See playground/README.md.
// ---------------------------------------------------------------------------
include(":playground:transactions")
include(":playground:isolation")
include(":playground:ddl-locks")
include(":playground:timeout-bounds")
include(":playground:pool-occupancy")
include(":playground:health")
include(":playground:http")

// ---------------------------------------------------------------------------
// Feature modules — one include per layer, added as each capability is built.
// The authoritative dependency manifest is modules.yaml; the shape to copy is
// modules/_template, which is deliberately NOT included here so Gradle ignores
// it.
// ---------------------------------------------------------------------------
include(":modules:identity:contract")
include(":modules:identity:domain")
include(":modules:identity:application")
include(":modules:identity:infrastructure")
include(":modules:identity:web")
include(":modules:journal:contract")
include(":modules:journal:domain")
include(":modules:journal:application")
include(":modules:journal:infrastructure")
include(":modules:journal:web")
include(":modules:authentication:contract")
include(":modules:authentication:domain")
include(":modules:authentication:application")
include(":modules:authentication:infrastructure")
include(":modules:authentication:web")
include(":modules:sessions:domain")
include(":modules:sessions:application")
include(":modules:sessions:infrastructure")
include(":modules:sessions:web")
include(":modules:catalog:contract")
include(":modules:catalog:application")
include(":modules:catalog:infrastructure")
include(":modules:models:application")
include(":modules:models:infrastructure")
include(":modules:models:web")
include(":modules:career:application")
include(":modules:career:infrastructure")
include(":modules:career:web")
include(":modules:stories:contract")
include(":modules:stories:domain")
include(":modules:stories:application")
include(":modules:stories:infrastructure")
include(":modules:stories:web")
include(":modules:experience:contract")
include(":modules:experience:domain")
include(":modules:experience:application")
include(":modules:experience:infrastructure")
include(":modules:experience:web")
include(":modules:jobpreferences:domain")
include(":modules:jobpreferences:application")
include(":modules:jobpreferences:infrastructure")
include(":modules:jobpreferences:web")
include(":modules:resumecontacts:contract")
include(":modules:resumecontacts:domain")
include(":modules:resumecontacts:application")
include(":modules:resumecontacts:infrastructure")
include(":modules:resumecontacts:web")
include(":modules:vacancies:contract")
include(":modules:vacancies:domain")
include(":modules:vacancies:application")
include(":modules:vacancies:infrastructure")
include(":modules:vacancies:web")
include(":modules:jobapplications:contract")
include(":modules:jobapplications:domain")
include(":modules:jobapplications:application")
include(":modules:jobapplications:infrastructure")
include(":modules:jobapplications:web")
include(":modules:vacancymatching:contract")
include(":modules:vacancymatching:domain")
include(":modules:vacancymatching:application")
include(":modules:vacancymatching:infrastructure")
include(":modules:vacancymatching:web")
include(":modules:resume:domain")
include(":modules:resume:application")
include(":modules:resume:infrastructure")
include(":modules:resume:web")
include(":modules:speechrecognition:domain")
include(":modules:speechrecognition:application")
include(":modules:speechrecognition:infrastructure")
include(":modules:speechrecognition:web")
include(":modules:nextstep:domain")
include(":modules:nextstep:application")
include(":modules:nextstep:infrastructure")
include(":modules:interviewpreparation:domain")
