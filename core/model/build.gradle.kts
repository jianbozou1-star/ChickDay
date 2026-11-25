plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidMultiplatformLibrary)
    id("kmp.library")
}

kotlin {
    android {
        namespace = "com.example.oneclient.core.model"
        compileSdk = libs.versions.android.compileSdk.get().toInt()
        minSdk = libs.versions.android.minSdk.get().toInt()
        compilerOptions {
            jvmTarget = org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_11
        }
        androidResources {
            enable = true
        }
    }
    sourceSets {
        commonMain.dependencies {
            // 纯数据模型无需额外依赖（kotlin-multiplatform 插件自动带上 stdlib）
        }
    }
}
