package com.feng.wedesktop.repository

import com.feng.wedesktop.database.DatabaseFactory.sha256
import com.feng.wedesktop.database.UserTable
import com.feng.wedesktop.database.dbQuery
import com.feng.wedesktop.model.User
import com.feng.wedesktop.model.UserForm
import com.feng.wedesktop.model.UserRole
import com.feng.wedesktop.model.UserStatus
import com.feng.wedesktop.util.AppLogger
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq

object UserRepository {

    private fun rowToUser(row: ResultRow) = User(
        id = row[UserTable.id],
        name = row[UserTable.name],
        email = row[UserTable.email],
        phone = row[UserTable.phone],
        role = UserRole.valueOf(row[UserTable.role]),
        status = UserStatus.valueOf(row[UserTable.status])
    )

    suspend fun getAllUsers(): List<User> = dbQuery {
        UserTable.selectAll().map(::rowToUser)
    }

    suspend fun getUserByEmail(email: String): User? = dbQuery {
        UserTable.selectAll()
            .where { UserTable.email eq email }
            .singleOrNull()
            ?.let(::rowToUser)
    }

    suspend fun login(email: String, password: String): User? {
        AppLogger.auth.info("登录尝试: email={}", email)
        val user = dbQuery {
            UserTable.selectAll()
                .where { (UserTable.email eq email) and (UserTable.passwordHash eq sha256(password)) }
                .singleOrNull()
                ?.let(::rowToUser)
        }
        if (user != null) {
            AppLogger.auth.info("登录成功: email={}, role={}", email, user.role)
        } else {
            AppLogger.auth.warn("登录失败: email={}", email)
        }
        return user
    }

    suspend fun register(form: UserForm, password: String): Boolean {
        AppLogger.auth.info("注册尝试: email={}", form.email)
        val exists = getUserByEmail(form.email) != null
        if (exists) {
            AppLogger.auth.warn("注册失败，邮箱已存在: email={}", form.email)
            return false
        }
        dbQuery {
            UserTable.insert {
                it[name] = form.name
                it[email] = form.email
                it[phone] = form.phone
                it[role] = form.role.name
                it[status] = form.status.name
                it[passwordHash] = sha256(password)
            }
        }
        AppLogger.auth.info("注册成功: email={}", form.email)
        return true
    }

    suspend fun createUser(form: UserForm, password: String = "changeme123"): User? {
        val success = register(form, password)
        if (!success) return null
        return getUserByEmail(form.email)
    }

    suspend fun updateUser(form: UserForm): Boolean {
        AppLogger.user.info("更新用户: id={}, email={}", form.id, form.email)
        val updated = dbQuery {
            UserTable.update({ UserTable.id eq form.id!! }) {
                it[name] = form.name
                it[email] = form.email
                it[phone] = form.phone
                it[role] = form.role.name
                it[status] = form.status.name
            } > 0
        }
        if (updated) AppLogger.user.info("用户更新成功: id={}", form.id)
        else AppLogger.user.warn("用户更新失败，未找到: id={}", form.id)
        return updated
    }

    suspend fun deleteUser(id: Int): Boolean {
        AppLogger.user.info("删除用户: id={}", id)
        val deleted = dbQuery {
            UserTable.deleteWhere { UserTable.id eq id } > 0
        }
        if (deleted) AppLogger.user.info("用户删除成功: id={}", id)
        else AppLogger.user.warn("用户删除失败，未找到: id={}", id)
        return deleted
    }
}
