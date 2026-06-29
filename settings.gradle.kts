pluginManagement {
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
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

rootProject.name = "SecureScan AI"

include(":app")

// Core modules
include(":core:designsystem")
include(":core:model")
include(":core:domain")
include(":core:data")
include(":core:database")
include(":core:network")

// Feature modules
include(":feature:scan")
include(":feature:summary")
include(":feature:history")
include(":feature:settings")
