pluginManagement {
    repositories {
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

rootProject.name = "PoswalNoor"

include(":app")
include(":core:design", ":core:model", ":core:network", ":core:database", ":core:data", ":core:prayer")
include(":feature:home", ":feature:quran", ":feature:more")
