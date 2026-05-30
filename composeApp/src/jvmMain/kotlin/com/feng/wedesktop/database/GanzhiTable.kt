package com.feng.wedesktop.database

import org.jetbrains.exposed.sql.Table

object GanzhiTable : Table("ganzhi_readings") {
    val id = integer("id").autoIncrement()
    val userId = integer("user_id")
    val birthYear = integer("birth_year")
    val birthMonth = integer("birth_month")
    val birthDay = integer("birth_day")
    val birthHour = integer("birth_hour")
    val yearPillar = varchar("year_pillar", 10)
    val monthPillar = varchar("month_pillar", 10)
    val dayPillar = varchar("day_pillar", 10)
    val hourPillar = varchar("hour_pillar", 10)
    val wuxingAnalysis = varchar("wuxing_analysis", 200)
    val shengXiao = varchar("sheng_xiao", 10)
    val fortuneSummary = text("fortune_summary")
    val createdAt = varchar("created_at", 30)

    override val primaryKey = PrimaryKey(id)
}
