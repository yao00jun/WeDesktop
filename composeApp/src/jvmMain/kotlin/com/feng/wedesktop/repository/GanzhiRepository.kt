package com.feng.wedesktop.repository

import com.feng.wedesktop.database.dbQuery
import com.feng.wedesktop.database.GanzhiTable
import com.feng.wedesktop.model.*
import org.jetbrains.exposed.sql.insert
import org.jetbrains.exposed.sql.selectAll
import org.jetbrains.exposed.sql.SortOrder
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

object GanzhiRepository {

    // 计算年柱：以1900年(庚子年)为基准
    private fun yearPillar(year: Int): Pillar {
        val base = 1900 // 庚子年
        val offset = (year - base).let { if (it < 0) it + 60 * ((-it / 60) + 1) else it }
        val gan = TianGan.entries[offset % 10]
        val zhi = DiZhi.entries[offset % 12]
        return Pillar(gan, zhi)
    }

    // 计算月柱：以节气月为准，简化版取自然月
    private fun monthPillar(year: Int, month: Int): Pillar {
        // 月干公式：年干序号*2 + 月数
        val yearGanIndex = (year - 1900).let { if (it < 0) it + 60 * ((-it / 60) + 1) else it } % 10
        val monthOffset = (yearGanIndex % 5) * 2 + (month - 1)
        val gan = TianGan.entries[monthOffset % 10]
        // 月支从寅月(2月)开始：寅=2，卯=3...，1月=丑
        val zhiIndex = ((month + 1) % 12)
        val zhi = DiZhi.entries[zhiIndex]
        return Pillar(gan, zhi)
    }

    // 计算日柱：以儒略日数为基准
    private fun dayPillar(year: Int, month: Int, day: Int): Pillar {
        // 蔡勒公式计算从基准日(1900-01-01 甲子日)起的天数
        var y = year
        var m = month
        if (m <= 2) { y--; m += 12 }
        val a = y / 100
        val b = 2 - a + a / 4
        val jd = (365.25 * (y + 4716)).toInt() + (30.6001 * (m + 1)).toInt() + day + b - 1524
        // 1900-01-31 = JD 2415080, 甲子日 offset=0
        val base = 2415080
        val offset = (jd - base).let { if (it < 0) it + 60 * ((-it / 60) + 1) else it }
        val gan = TianGan.entries[offset % 10]
        val zhi = DiZhi.entries[offset % 12]
        return Pillar(gan, zhi)
    }

    // 计算时柱
    private fun hourPillar(dayGanIndex: Int, hour: Int): Pillar {
        val zhiIndex = ((hour + 1) / 2) % 12
        val ganIndex = (dayGanIndex % 5) * 2 + zhiIndex
        val gan = TianGan.entries[ganIndex % 10]
        val zhi = DiZhi.entries[zhiIndex]
        return Pillar(gan, zhi)
    }

    fun calculate(year: Int, month: Int, day: Int, hour: Int): BaZi {
        val yp = yearPillar(year)
        val mp = monthPillar(year, month)
        val dp = dayPillar(year, month, day)
        val hp = hourPillar(TianGan.entries.indexOf(dp.tianGan), hour)
        return BaZi(yp, mp, dp, hp)
    }

    fun countWuxing(bazi: BaZi): WuxingCount {
        val all = bazi.allPillars().flatMap { listOf(it.tianGan.wuxing, it.diZhi.wuxing) }
        return WuxingCount(
            wood = all.count { it == "木" },
            fire = all.count { it == "火" },
            earth = all.count { it == "土" },
            metal = all.count { it == "金" },
            water = all.count { it == "水" }
        )
    }

    fun generateFortune(bazi: BaZi, wuxing: WuxingCount): String {
        val dominant = wuxing.dominant()
        val weakest = wuxing.weakest()
        val dayMaster = bazi.dayPillar.tianGan
        val fortunes = mapOf(
            "木" to "生机勃勃，适合开拓进取，今年事业有新突破。",
            "火" to "热情洋溢，人缘极佳，感情与创意方面大展拳脚。",
            "土" to "稳重踏实，财运稳步，适合积累资产与沉淀自我。",
            "金" to "果断刚毅，执行力强，适合在竞争中脱颖而出。",
            "水" to "智慧灵动，直觉敏锐，适合学习与规划长远未来。"
        )
        val advice = mapOf(
            "木" to "多接触水属性事物（黑色、北方）以滋养木气。",
            "火" to "适当补充木气（绿色、东方）以生火助旺。",
            "土" to "善用火气（红色、南方）温暖土地，增强运势。",
            "金" to "借助土气（黄色、中央）厚积薄发，固本培元。",
            "水" to "金气（白色、西方）为水之源，多接触金属与西方。"
        )
        return "日主${dayMaster.hanzi}（${dayMaster.wuxing}），五行偏旺${dominant}，缺${weakest}。" +
            "${fortunes[dominant] ?: "运势平稳。"}建议：${advice[weakest] ?: "均衡五行，顺势而为。"}"
    }

    suspend fun saveReading(reading: GanzhiReading): Int = dbQuery {
        GanzhiTable.insert {
            it[userId] = reading.userId
            it[birthYear] = reading.birthYear
            it[birthMonth] = reading.birthMonth
            it[birthDay] = reading.birthDay
            it[birthHour] = reading.birthHour
            it[yearPillar] = reading.bazi.yearPillar.toString()
            it[monthPillar] = reading.bazi.monthPillar.toString()
            it[dayPillar] = reading.bazi.dayPillar.toString()
            it[hourPillar] = reading.bazi.hourPillar.toString()
            it[wuxingAnalysis] = with(reading.wuxing) { "木$wood 火$fire 土$earth 金$metal 水$water" }
            it[shengXiao] = reading.shengXiao
            it[fortuneSummary] = reading.fortuneSummary
            it[createdAt] = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))
        }[GanzhiTable.id]
    }

    suspend fun getReadingsByUser(userId: Int): List<GanzhiReading> = dbQuery {
        GanzhiTable.selectAll()
            .where { GanzhiTable.userId eq userId }
            .orderBy(GanzhiTable.id, SortOrder.DESC)
            .limit(20)
            .map { row ->
                val yp = parsePillar(row[GanzhiTable.yearPillar])
                val mp = parsePillar(row[GanzhiTable.monthPillar])
                val dp = parsePillar(row[GanzhiTable.dayPillar])
                val hp = parsePillar(row[GanzhiTable.hourPillar])
                val wuxingStr = row[GanzhiTable.wuxingAnalysis]
                GanzhiReading(
                    id = row[GanzhiTable.id],
                    userId = row[GanzhiTable.userId],
                    birthYear = row[GanzhiTable.birthYear],
                    birthMonth = row[GanzhiTable.birthMonth],
                    birthDay = row[GanzhiTable.birthDay],
                    birthHour = row[GanzhiTable.birthHour],
                    bazi = BaZi(yp, mp, dp, hp),
                    wuxing = parseWuxing(wuxingStr),
                    shengXiao = row[GanzhiTable.shengXiao],
                    fortuneSummary = row[GanzhiTable.fortuneSummary],
                    createdAt = row[GanzhiTable.createdAt]
                )
            }
    }

    private fun parsePillar(s: String): Pillar {
        val ganHanzi = s.take(1)
        val zhiHanzi = s.drop(1).take(1)
        val gan = TianGan.entries.first { it.hanzi == ganHanzi }
        val zhi = DiZhi.entries.first { it.hanzi == zhiHanzi }
        return Pillar(gan, zhi)
    }

    private fun parseWuxing(s: String): WuxingCount {
        // format: "木N 火N 土N 金N 水N"
        fun extract(key: String): Int {
            val idx = s.indexOf(key)
            if (idx < 0) return 0
            return s.substring(idx + 1).takeWhile { it.isDigit() }.toIntOrNull() ?: 0
        }
        return WuxingCount(extract("木"), extract("火"), extract("土"), extract("金"), extract("水"))
    }
}
