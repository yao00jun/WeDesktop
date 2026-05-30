package com.feng.wedesktop.util

import org.slf4j.Logger
import org.slf4j.LoggerFactory

/**
 * 统一日志入口，按模块分 Logger
 */
object AppLogger {
    val db: Logger = LoggerFactory.getLogger("com.feng.wedesktop.database")
    val auth: Logger = LoggerFactory.getLogger("com.feng.wedesktop.auth")
    val user: Logger = LoggerFactory.getLogger("com.feng.wedesktop.user")
    val app: Logger = LoggerFactory.getLogger("com.feng.wedesktop.app")
}
