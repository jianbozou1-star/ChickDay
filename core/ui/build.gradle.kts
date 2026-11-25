plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidMultiplatformLibrary)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
    id("kmp.library")
}

kotlin {
    android {
        namespace = "com.example.oneclient.core.ui"
        compileSdk = libs.versions.android.compileSdk.get().toInt()
        minSdk = libs.versions.android.minSdk.get().toInt()
        compilerOptions {
            jvmTarget = org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_11
        }
        // 必须开启：CMP 资源以 assets 形式打进 AAR/APK，AGP-KMP 默认关闭会导致运行时 MissingResourceException
        androidResources {
            enable = true
        }
    }
    sourceSets {
        commonMain.dependencies {
            api(project(":core:model"))
            api(libs.compose.components.resources)
            implementation(libs.compose.runtime)
            implementation(libs.compose.foundation)
            implementation(libs.compose.material3)
            implementation(libs.compose.ui)
            implementation(libs.compose.uiToolingPreview)
        }
        androidMain.dependencies {
            implementation(libs.compose.uiTooling)
        }
    }
}

// 统一资源中心：字符串/图片/主题/尺寸令牌全部收敛在 core:ui，
// feature 层只允许引用 Res.string.* / Res.drawable.* 与 theme 令牌，禁止硬编码。
compose.resources {
    publicResClass = true
    packageOfResClass = "com.example.oneclient.core.ui.res"
    generateResClass = always
}
