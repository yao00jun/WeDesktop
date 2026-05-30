package com.feng.wedesktop.database

import org.jetbrains.exposed.sql.Table

object TarotReadingTable : Table("tarot_readings") {
    val id = integer("id").autoIncrement()
    val userId = integer("user_id")
    val spread = varchar("spread", 20)
    val question = varchar("question", 500)
    val cardsJson = text("cards_json")
    val createdAt = varchar("created_at", 30)

    override val primaryKey = PrimaryKey(id)
}
