package com.nexters.bandalart.buildlogic.configure

import org.gradle.api.Project
import org.gradle.api.artifacts.MinimalExternalModuleDependency
import org.gradle.api.provider.Provider
import org.gradle.kotlin.dsl.configure
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension

internal fun Project.kotlin(action: KotlinMultiplatformExtension.() -> Unit) {
    extensions.configure(action)
}

internal fun Project.kspKmp(
    artifact: Provider<MinimalExternalModuleDependency>,
) {
    configurations
        .matching { it.name in kspConfigurations }
        .configureEach { dependencies.addLater(artifact) }
}

// 웹 타깃은 일부 모듈에만 있어 존재하는 설정에만 추가한다.
private val kspConfigurations = setOf("kspAndroid", "kspIosArm64", "kspIosSimulatorArm64", "kspJs", "kspWasmJs")
