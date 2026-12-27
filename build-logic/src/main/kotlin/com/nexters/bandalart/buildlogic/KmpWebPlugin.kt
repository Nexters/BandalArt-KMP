package com.nexters.bandalart.buildlogic

import com.nexters.bandalart.buildlogic.configure.kotlin
import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl

@OptIn(ExperimentalWasmDsl::class)
internal class KmpWebPlugin : BuildLogicPlugin(
    {
        kotlin {
            // WasmGC가 없는 iOS 18.2 미만에서는 js로 열린다.
            // 실행 파일 선언이 없으면 Compose가 웹 테스트 설정 검사에서 allTests를 실패시킨다.
            js {
                browser()
                binaries.executable()
            }
            wasmJs {
                browser()
                binaries.executable()
            }
        }
    },
)
