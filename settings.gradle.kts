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
        maven { url = uri("https://maven.juspay.in/hyper-sdk/") }
    }
}

rootProject.name = "demo-app"
include(":app")
include(":modular-3ds-api")
include(":modular-3ds-mock")
include(":modular-3ds-netcetera")
include(":modular-3ds-trident")
