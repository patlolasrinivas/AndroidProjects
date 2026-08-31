pluginManagement {
    val artifactoryUrl = providers.gradleProperty("artifactoryUrl")
        .orElse(providers.environmentVariable("ARTIFACTORY_URL"))
        .orNull
        ?.trimEnd('/')
        ?.takeIf { it.isNotBlank() }
    val artifactoryUser = providers.gradleProperty("artifactoryUser")
        .orElse(providers.environmentVariable("ARTIFACTORY_USER"))
        .orNull
        ?.takeIf { it.isNotBlank() }
    val artifactoryPassword = providers.gradleProperty("artifactoryPassword")
        .orElse(providers.environmentVariable("ARTIFACTORY_PASSWORD"))
        .orNull
        ?.takeIf { it.isNotBlank() }
    val artifactoryMavenRepo = sequenceOf(
        providers.gradleProperty("artifactoryMavenRepo").orNull,
        providers.environmentVariable("ARTIFACTORY_MAVEN_REPO").orNull
    ).firstOrNull { !it.isNullOrBlank() } ?: "libs-release"

    repositories {
        if (artifactoryUrl != null) {
            maven {
                name = "Artifactory"
                url = uri("$artifactoryUrl/$artifactoryMavenRepo")
                if (!artifactoryUser.isNullOrBlank() && !artifactoryPassword.isNullOrBlank()) {
                    credentials {
                        username = artifactoryUser
                        password = artifactoryPassword
                    }
                }
            }
        }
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
plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}
dependencyResolutionManagement {
    val artifactoryUrl = providers.gradleProperty("artifactoryUrl")
        .orElse(providers.environmentVariable("ARTIFACTORY_URL"))
        .orNull
        ?.trimEnd('/')
        ?.takeIf { it.isNotBlank() }
    val artifactoryUser = providers.gradleProperty("artifactoryUser")
        .orElse(providers.environmentVariable("ARTIFACTORY_USER"))
        .orNull
        ?.takeIf { it.isNotBlank() }
    val artifactoryPassword = providers.gradleProperty("artifactoryPassword")
        .orElse(providers.environmentVariable("ARTIFACTORY_PASSWORD"))
        .orNull
        ?.takeIf { it.isNotBlank() }
    val artifactoryMavenRepo = sequenceOf(
        providers.gradleProperty("artifactoryMavenRepo").orNull,
        providers.environmentVariable("ARTIFACTORY_MAVEN_REPO").orNull
    ).firstOrNull { !it.isNullOrBlank() } ?: "libs-release"

    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        if (artifactoryUrl != null) {
            maven {
                name = "Artifactory"
                url = uri("$artifactoryUrl/$artifactoryMavenRepo")
                if (!artifactoryUser.isNullOrBlank() && !artifactoryPassword.isNullOrBlank()) {
                    credentials {
                        username = artifactoryUser
                        password = artifactoryPassword
                    }
                }
            }
        }
        google()
        mavenCentral()
    }
}

rootProject.name = "GithubWorkflow"
include(":app")
