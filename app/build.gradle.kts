import java.net.HttpURLConnection
import java.net.URI
import java.util.Base64

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "com.example.githubworkflow"
    compileSdk {
        version = release(36) {
            minorApiLevel = 1
        }
    }

    defaultConfig {
        applicationId = "com.example.githubworkflow"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            optimization {
                enable = false
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        compose = true
    }
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons.core)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    testImplementation(libs.junit)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
}

tasks.register("publishReleaseAabToArtifactory") {
    group = "publishing"
    description = "Uploads the release Android App Bundle to an Artifactory generic repository"
    dependsOn("bundleRelease")
    notCompatibleWithConfigurationCache("Publishes the AAB over HTTP")

    doLast {
        val baseUrl = (
            System.getenv("ARTIFACTORY_URL")
                ?: findProperty("artifactoryUrl") as String?
            )?.trimEnd('/')
            ?.takeIf { it.isNotBlank() }
            ?: error("Set ARTIFACTORY_URL or artifactoryUrl")
        val repo = sequenceOf(
            System.getenv("ARTIFACTORY_GENERIC_REPO"),
            findProperty("artifactoryGenericRepo") as String?
        ).firstOrNull { !it.isNullOrBlank() } ?: "generic-android"
        val user = System.getenv("ARTIFACTORY_USER")
            ?: findProperty("artifactoryUser") as String?
            ?: error("Set ARTIFACTORY_USER or artifactoryUser")
        val password = System.getenv("ARTIFACTORY_PASSWORD")
            ?: findProperty("artifactoryPassword") as String?
            ?: error("Set ARTIFACTORY_PASSWORD or artifactoryPassword")

        val aabDir = layout.buildDirectory.dir("outputs/bundle/release").get().asFile
        val aab = aabDir.listFiles { _, name -> name.endsWith(".aab") }?.singleOrNull()
            ?: error("Expected one .aab in ${aabDir.path}")

        val versionName = android.defaultConfig.versionName ?: "0"
        val target = "$baseUrl/$repo/com/example/githubworkflow/$versionName/${aab.name}"
        val connection = URI(target).toURL().openConnection() as HttpURLConnection
        connection.requestMethod = "PUT"
        connection.doOutput = true
        connection.setRequestProperty(
            "Authorization",
            "Basic " + Base64.getEncoder()
                .encodeToString("$user:$password".toByteArray(Charsets.UTF_8))
        )
        connection.setRequestProperty("Content-Type", "application/octet-stream")
        aab.inputStream().use { input ->
            connection.outputStream.use { output -> input.copyTo(output) }
        }
        val code = connection.responseCode
        connection.disconnect()
        check(code in 200..299) { "Artifactory upload failed: HTTP $code for $target" }
        logger.lifecycle("Published ${aab.name} to $target")
    }
}