import org.gradle.api.file.ArchiveOperations
import javax.inject.Inject

plugins {
    id("bandalart.lint")
    id("bandalart.kmp")
    id("bandalart.kmp.compose")
}

kotlin {
    js {
        browser()
        binaries.executable()
    }
    @OptIn(org.jetbrains.kotlin.gradle.ExperimentalWasmDsl::class)
    wasmJs {
        browser()
        binaries.executable()
    }

    sourceSets {
        commonMain.dependencies {
            implementation(projects.composeApp)
            implementation(projects.core.common)
            implementation(projects.core.data)
            implementation(projects.core.database)
            implementation(projects.core.datastore)
            implementation(projects.core.designsystem)
            implementation(projects.core.domain)
            implementation(projects.core.ui)
            implementation(libs.androidx.datastore.preferences.core)
            implementation(libs.androidx.navigationevent.compose)
            implementation(libs.androidx.room.runtime)
            implementation(libs.androidx.sqlite.web)
            implementation(libs.apps.`in`.toss.sdk)
            implementation(libs.kotlinx.coroutines.core)
            implementation(libs.napier)
        }
    }
}

interface Archives {
    @get:Inject
    val operations: ArchiveOperations
}

val sdkWebResources by configurations.creating

dependencies {
    sdkWebResources(libs.apps.`in`.toss.sdk) {
        isTransitive = false
        artifact {
            classifier = "web-resources"
            type = "jar"
        }
    }
}

tasks.register<Sync>("prepareAppsInTossBridge") {
    val archives = objects.newInstance<Archives>().operations
    from(sdkWebResources.elements.map { files -> files.map { archives.zipTree(it) } })
    into(layout.buildDirectory.dir("ait-cmp-sdk"))
}
