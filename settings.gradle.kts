pluginManagement {
    repositories {
        google {
            mavenContent {
                includeGroupAndSubgroups("androidx")
                includeGroupAndSubgroups("com.android")
                includeGroupAndSubgroups("com.google.android")
            }
        }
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
