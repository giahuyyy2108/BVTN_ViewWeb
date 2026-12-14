pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}
plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
        // GeckoView (engine Firefox) được phát hành trên Maven của Mozilla
        maven { url = uri("https://maven.mozilla.org/maven2/") }
    }
}

rootProject.name = "BVTN View Web"
include(":app")
 