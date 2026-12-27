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
            implementation(projects.core.database)
            implementation(projects.core.datastore)
            implementation(libs.androidx.datastore.preferences.core)
            implementation(libs.androidx.room.runtime)
            implementation(libs.androidx.sqlite.web)
            implementation(libs.apps.`in`.toss.sdk)
            implementation(libs.kotlinx.coroutines.core)
        }
    }
}

// core:designsystem에 웹 타깃이 생기기 전까지 한글 폰트 하나만 가져온다.
val copyFont by tasks.registering(Sync::class) {
    from(rootProject.file("core/designsystem/src/commonMain/composeResources/font/pretendard_regular.otf")) {
        into("font")
    }
    into(layout.buildDirectory.dir("fontResources"))
}

compose.resources {
    packageOfResClass = "com.nexters.bandalart.appsintoss.resources"
    customDirectory(
        sourceSetName = "commonMain",
        directoryProvider = layout.dir(copyFont.map { it.destinationDir }),
    )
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
