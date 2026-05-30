import org.jetbrains.compose.desktop.application.dsl.TargetFormat

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
    alias(libs.plugins.composeHotReload)
    alias(libs.plugins.kotlinxSerialization)
}

kotlin {
    jvm()
    
    sourceSets {
        commonMain.dependencies {
            implementation(libs.compose.runtime)
            implementation(libs.compose.foundation)
            implementation(libs.compose.material3)
            implementation(libs.compose.ui)
            implementation(libs.compose.components.resources)
            implementation(libs.compose.uiToolingPreview)
            implementation(libs.androidx.lifecycle.viewmodelCompose)
            implementation(libs.androidx.lifecycle.runtimeCompose)
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
        }
        jvmMain.dependencies {
            implementation(compose.desktop.currentOs)
            implementation(libs.kotlinx.coroutinesSwing)
            implementation(libs.exposed.core)
            implementation(libs.exposed.dao)
            implementation(libs.exposed.jdbc)
            implementation(libs.sqlite.jdbc)
            implementation(libs.logback.classic)
            implementation(libs.kotlinx.serialization.json)
        }
    }
}


compose.desktop {
    application {
        mainClass = "com.feng.wedesktop.MainKt"

        jvmArgs("--enable-native-access=ALL-UNNAMED", "-Xmx2048m")

        nativeDistributions {
            targetFormats(TargetFormat.Msi)
            packageName = "WeDesktop"
            packageVersion = "1.0.0"
            description = "WeDesktop - 桌面应用程序"
            vendor = "Feng"

            windows {
                menuGroup = "WeDesktop"
                upgradeUuid = "a1b2c3d4-e5f6-7890-abcd-ef1234567890"
                dirChooser = true
                perUserInstall = true
                shortcut = true
            }
        }
    }
}

// 解决 Compose Hot Reload 原生库访问警告
// Hot Reload 通过 argfile 传参给应用进程，configureEach 设置 jvmArgs 不会写入 argfile
// 所以需要在 argfile 生成后追加参数
afterEvaluate {
    tasks.configureEach {
        if (name.endsWith("Argfile") && this is org.gradle.api.DefaultTask) {
            val argFilePath = layout.buildDirectory.file("run/jvmMain/jvmMain.argfile")
            doLast {
                val argFile = argFilePath.get().asFile
                if (argFile.exists()) {
                    val nativeAccessArg = "--enable-native-access=ALL-UNNAMED"
                    val content = argFile.readText()
                    if (!content.contains(nativeAccessArg)) {
                        argFile.appendText("\"$nativeAccessArg\"\n")
                        logger.lifecycle("Added $nativeAccessArg to ${argFile.absolutePath}")
                    }
                }
            }
        }
    }
}
