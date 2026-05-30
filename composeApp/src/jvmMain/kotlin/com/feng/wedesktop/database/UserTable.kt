package com.feng.wedesktop.database

import org.jetbrains.exposed.sql.Table

object UserTable : Table("users") {
    val id = integer("id").autoIncrement()
    val name = varchar("name", 100)
    val email = varchar("email", 200)
    val phone = varchar("phone", 20)
    val role = varchar("role", 20)
    val status = varchar("status", 20)
    val passwordHash = varchar("password_hash", 64)

    override val primaryKey = PrimaryKey(id)
}
