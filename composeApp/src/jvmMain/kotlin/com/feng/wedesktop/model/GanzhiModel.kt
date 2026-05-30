package com.feng.wedesktop.model

// 十天干
enum class TianGan(val hanzi: String, val wuxing: String, val yinYang: String) {
    JIA("甲", "木", "阳"),
    YI("乙", "木", "阴"),
    BING("丙", "火", "阳"),
    DING("丁", "火", "阴"),
    WU("戊", "土", "阳"),
    JI("己", "土", "阴"),
    GENG("庚", "金", "阳"),
    XIN("辛", "金", "阴"),
    REN("壬", "水", "阳"),
    GUI("癸", "水", "阴")
}

// 十二地支
enum class DiZhi(val hanzi: String, val wuxing: String, val shengXiao: String, val hours: String) {
    ZI("子", "水", "鼠", "23-01"),
    CHOU("丑", "土", "牛", "01-03"),
    YIN("寅", "木", "虎", "03-05"),
    MAO("卯", "木", "兔", "05-07"),
    CHEN("辰", "土", "龙", "07-09"),
    SI("巳", "火", "蛇", "09-11"),
    WU("午", "火", "马", "11-13"),
    WEI("未", "土", "羊", "13-15"),
    SHEN("申", "金", "猴", "15-17"),
    YOU("酉", "金", "鸡", "17-19"),
    XU("戌", "土", "狗", "19-21"),
    HAI("亥", "水", "猪", "21-23")
}

data class Pillar(val tianGan: TianGan, val diZhi: DiZhi) {
    override fun toString() = "${tianGan.hanzi}${diZhi.hanzi}"
}

data class BaZi(
    val yearPillar: Pillar,
    val monthPillar: Pillar,
    val dayPillar: Pillar,
    val hourPillar: Pillar
) {
    fun allPillars() = listOf(yearPillar, monthPillar, dayPillar, hourPillar)
}

data class WuxingCount(
    val wood: Int,
    val fire: Int,
    val earth: Int,
    val metal: Int,
    val water: Int
) {
    val total get() = wood + fire + earth + metal + water
    fun dominant(): String {
        val map = mapOf("木" to wood, "火" to fire, "土" to earth, "金" to metal, "水" to water)
        return map.maxByOrNull { it.value }?.key ?: "土"
    }
    fun weakest(): String {
        val map = mapOf("木" to wood, "火" to fire, "土" to earth, "金" to metal, "水" to water)
        return map.minByOrNull { it.value }?.key ?: "水"
    }
}

data class GanzhiReading(
    val id: Int = 0,
    val userId: Int,
    val birthYear: Int,
    val birthMonth: Int,
    val birthDay: Int,
    val birthHour: Int,
    val bazi: BaZi,
    val wuxing: WuxingCount,
    val shengXiao: String,
    val fortuneSummary: String,
    val createdAt: String
)
