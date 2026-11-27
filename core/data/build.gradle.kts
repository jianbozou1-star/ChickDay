plugins {
    alias(libs.plugins.kotlinMultiplatform)
    id("kmp.library")
    alias(libs.plugins.sqldelight)
}

// 纯 common 模块：只面向接口编程，不含任何平台源集。
// 平台实现（SharedPreferences / Properties / localStorage）集中在 shared 模块。
kotlin {
    sourceSets {
        commonMain.dependencies {
            api(project(":core:model"))
            implementation(libs.kotlinx.coroutinesCore)
            api(libs.sqldelight.runtime)
            implementation(libs.sqldelight.async)
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
        }
    }
}

sqldelight {
    databases {
        create("ExampleDatabase") {
            packageName.set("com.example.oneclient.core.data.database")
            generateAsync.set(true)
        }
    }
}
