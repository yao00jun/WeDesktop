package com.feng.wedesktop.database

import com.feng.wedesktop.database.TarotReadingTable
import com.feng.wedesktop.database.GanzhiTable
import com.feng.wedesktop.model.UserRole
import com.feng.wedesktop.model.UserStatus
import com.feng.wedesktop.util.AppLogger
import kotlinx.coroutines.Dispatchers
import org.jetbrains.exposed.sql.Database
import org.jetbrains.exposed.sql.SchemaUtils
import org.jetbrains.exposed.sql.insert
import org.jetbrains.exposed.sql.selectAll
import org.jetbrains.exposed.sql.transactions.experimental.newSuspendedTransaction
import org.jetbrains.exposed.sql.transactions.transaction
import java.io.File
import java.security.MessageDigest

object DatabaseFactory {

    fun init() {
        val dbDir = File(System.getProperty("user.home"), ".wedesktop")
        dbDir.mkdirs()
        val dbFile = File(dbDir, "app.db")

        AppLogger.db.info("初始化数据库: {}", dbFile.absolutePath)

        Database.connect(
            url = "jdbc:sqlite:${dbFile.absolutePath}",
            driver = "org.sqlite.JDBC"
        )

        transaction {
            SchemaUtils.create(UserTable, TarotReadingTable, GanzhiTable)
            seedAdminIfNeeded()
        }

        AppLogger.db.info("数据库初始化完成")
    }

    private fun seedAdminIfNeeded() {
        val count = UserTable.selectAll().count()
        if (count == 0L) {
            AppLogger.db.info("首次启动，创建默认管理员账号")
            UserTable.insert {
                it[name] = "管理员"
                it[email] = "admin@wedesktop.com"
                it[phone] = "13800000000"
                it[role] = UserRole.ADMIN.name
                it[status] = UserStatus.ACTIVE.name
                it[passwordHash] = sha256("admin123")
            }
        }
    }

    fun sha256(input: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest(input.toByteArray())
        return bytes.joinToString("") { "%02x".format(it) }
    }
}

suspend fun <T> dbQuery(block: () -> T): T =
    newSuspendedTransaction(Dispatchers.IO) { block() }
