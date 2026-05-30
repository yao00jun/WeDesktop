package com.feng.wedesktop.model

enum class Zodiac(
    val chineseName: String,
    val englishName: String,
    val dateRange: String,
    val element: String,
    val rulingPlanet: String,
    val symbol: String
) {
    ARIES("白羊座", "Aries", "3/21 - 4/19", "火", "火星", "♈"),
    TAURUS("金牛座", "Taurus", "4/20 - 5/20", "土", "金星", "♉"),
    GEMINI("双子座", "Gemini", "5/21 - 6/21", "风", "水星", "♊"),
    CANCER("巨蟹座", "Cancer", "6/22 - 7/22", "水", "月亮", "♋"),
    LEO("狮子座", "Leo", "7/23 - 8/22", "火", "太阳", "♌"),
    VIRGO("处女座", "Virgo", "8/23 - 9/22", "土", "水星", "♍"),
    LIBRA("天秤座", "Libra", "9/23 - 10/23", "风", "金星", "♎"),
    SCORPIO("天蝎座", "Scorpio", "10/24 - 11/22", "水", "冥王星", "♏"),
    SAGITTARIUS("射手座", "Sagittarius", "11/23 - 12/21", "火", "木星", "♐"),
    CAPRICORN("摩羯座", "Capricorn", "12/22 - 1/19", "土", "土星", "♑"),
    AQUARIUS("水瓶座", "Aquarius", "1/20 - 2/18", "风", "天王星", "♒"),
    PISCES("双鱼座", "Pisces", "2/19 - 3/20", "水", "海王星", "♓");

    companion object {
        fun fromBirthday(month: Int, day: Int): Zodiac = when {
            (month == 3 && day >= 21) || (month == 4 && day <= 19) -> ARIES
            (month == 4 && day >= 20) || (month == 5 && day <= 20) -> TAURUS
            (month == 5 && day >= 21) || (month == 6 && day <= 21) -> GEMINI
            (month == 6 && day >= 22) || (month == 7 && day <= 22) -> CANCER
            (month == 7 && day >= 23) || (month == 8 && day <= 22) -> LEO
            (month == 8 && day >= 23) || (month == 9 && day <= 22) -> VIRGO
            (month == 9 && day >= 23) || (month == 10 && day <= 23) -> LIBRA
            (month == 10 && day >= 24) || (month == 11 && day <= 22) -> SCORPIO
            (month == 11 && day >= 23) || (month == 12 && day <= 21) -> SAGITTARIUS
            (month == 12 && day >= 22) || (month == 1 && day <= 19) -> CAPRICORN
            (month == 1 && day >= 20) || (month == 2 && day <= 18) -> AQUARIUS
            else -> PISCES
        }
    }
}

enum class FortuneType(val displayName: String) {
    DAILY("今日运势"),
    WEEKLY("本周运势"),
    MONTHLY("本月运势")
}

data class ZodiacFortune(
    val zodiac: Zodiac,
    val type: FortuneType,
    val overall: Int,        // 总运 1-5
    val love: Int,           // 爱情
    val career: Int,         // 事业
    val wealth: Int,         // 财运
    val health: Int,         // 健康
    val summary: String,     // 运势总结
    val advice: String,      // 建议
    val luckyColor: String,  // 幸运色
    val luckyNumber: Int,    // 幸运数字
    val date: String         // 日期
)
