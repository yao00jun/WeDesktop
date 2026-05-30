package com.feng.wedesktop

import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.WindowPosition
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import com.feng.wedesktop.database.DatabaseFactory
import com.feng.wedesktop.util.AppLogger

fun main() {
    AppLogger.app.info("应用启动")
    try {
        DatabaseFactory.init()
    } catch (e: Exception) {
        AppLogger.app.error("数据库初始化失败", e)
        return
    }
    application {
        val windowState = rememberWindowState(
            width = 1600.dp,
            height = 1000.dp,
            position = WindowPosition.PlatformDefault
        )
        Window(
            onCloseRequest = {
                AppLogger.app.info("应用退出")
                exitApplication()
            },
            title = "WeDesktop",
            state = windowState
        ) {
            App()
        }
    }
}
