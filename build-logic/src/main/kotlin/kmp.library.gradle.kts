import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension

// KMP 库模块统一约定：声明 jvm / js / wasmJs 三个目标（android 目标由各模块按需配置 namespace）
// 各模块在应用本插件前需先应用 kotlin-multiplatform 插件
extensions.configure<KotlinMultiplatformExtension> {
    jvm {
        compilerOptions {
            jvmTarget = JvmTarget.JVM_11
        }
    }
    js {
        browser()
    }
    @OptIn(ExperimentalWasmDsl::class)
    wasmJs {
        browser()
    }
}
