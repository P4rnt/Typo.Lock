pluginManagement {
    repositories {
        // Plain google() — AGP's plugin classpath pulls com.google.*
        // transitive artifacts (e.g. com.google.testing.platform) that a
        // mavenContent group filter would block.
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "TypoLock"

include(":app")
include(":core:common")
include(":core:designsystem")
include(":core:database")
include(":core:platform")
include(":domain")
include(":data")
include(":feature:onboarding")
include(":feature:focus")
include(":feature:blocker")
include(":feature:habits")
include(":feature:planner")
include(":feature:notes")
include(":feature:profile")
