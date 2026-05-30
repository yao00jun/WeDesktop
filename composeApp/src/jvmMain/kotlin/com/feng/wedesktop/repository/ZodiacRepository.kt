package com.feng.wedesktop.repository

import com.feng.wedesktop.model.FortuneType
import com.feng.wedesktop.model.Zodiac
import com.feng.wedesktop.model.ZodiacFortune
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import kotlin.math.abs

object ZodiacRepository {

    private val luckyColors = listOf("深蓝", "紫罗兰", "翡翠绿", "玫瑰金", "珊瑚橙", "银白", "天蓝", "绛红", "金黄", "薰衣草紫")

    // 各星座基础运势模板（按 Zodiac.ordinal 索引）
    private val summaries = mapOf(
        Zodiac.ARIES to listOf(
            "冲劲十足，今日适合主动出击，把握机遇。",
            "能量满满，行动力强，勇敢追求心中所想。",
            "有些急躁，注意情绪管理，放慢脚步效果更佳。"
        ),
        Zodiac.TAURUS to listOf(
            "脚踏实地，稳步推进，今日收获颇丰。",
            "财运亨通，适合理财规划，慢而稳的节奏最适合你。",
            "有些固执，尝试接受新想法，柔软带来转机。"
        ),
        Zodiac.GEMINI to listOf(
            "思维活跃，沟通顺畅，社交运势极佳。",
            "创意迸发，适合头脑风暴，多角度看问题。",
            "容易分心，专注最重要的一件事效率翻倍。"
        ),
        Zodiac.CANCER to listOf(
            "情感细腻，直觉敏锐，今日适合关注家人。",
            "内心平静带来智慧，感情运势温暖上升。",
            "情绪波动需注意，给自己留出独处空间。"
        ),
        Zodiac.LEO to listOf(
            "光芒四射，领导力突出，今日是你的舞台。",
            "自信满满，大胆展示才华，贵人相助运强。",
            "注意过于强势，适当倾听他人意见。"
        ),
        Zodiac.VIRGO to listOf(
            "细致入微，计划完善，今日工作效率极高。",
            "分析力强，适合处理复杂事务，注重细节见成效。",
            "完美主义稍作收敛，接受适当的不完美。"
        ),
        Zodiac.LIBRA to listOf(
            "和谐顺畅，人际关系融洽，合作运势大吉。",
            "审美品味出众，艺术灵感涌现，感情甜蜜。",
            "优柔寡断时，相信直觉，果断做决定。"
        ),
        Zodiac.SCORPIO to listOf(
            "洞察力强，今日适合深度思考和调查研究。",
            "神秘魅力爆发，吸引力十足，感情有新进展。",
            "控制欲适当放松，信任他人带来意外收获。"
        ),
        Zodiac.SAGITTARIUS to listOf(
            "乐观开朗，冒险精神强，今日适合拓展视野。",
            "学习运旺盛，旅行或探索新领域大有收获。",
            "注意言辞直接可能伤人，多一分体贴。"
        ),
        Zodiac.CAPRICORN to listOf(
            "脚踏实地，事业运强劲，今日努力必有回报。",
            "责任感强，领导认可度高，财运稳步上升。",
            "工作之余记得放松，劳逸结合效率更高。"
        ),
        Zodiac.AQUARIUS to listOf(
            "创新思维活跃，今日适合提出新方案。",
            "独立个性吸引人，友情运和事业运双丰收。",
            "过于理性时，让情感温暖决策。"
        ),
        Zodiac.PISCES to listOf(
            "直觉灵敏，艺术感强，今日梦想照进现实。",
            "慈悲心温暖周围，感情运浪漫升温。",
            "注意边界感，适当拒绝消耗你能量的事物。"
        )
    )

    private val advices = listOf(
        "把握当下，行动胜于一切。",
        "保持耐心，好事多磨。",
        "与信任的人多沟通。",
        "关注内心感受，给自己充电。",
        "保持乐观，阳光自来。",
        "专注目标，减少干扰。",
        "相信自己，你比想象中更强大。",
        "今日适合静心冥想，清空思绪。",
        "一步一个脚印，积累带来质变。",
        "开放心态迎接新机遇。"
    )

    fun getFortune(zodiac: Zodiac, type: FortuneType): ZodiacFortune {
        val today = LocalDate.now()
        // 用星座序号+日期生成伪随机种子，保证同一天同星座结果一致
        val seed = (zodiac.ordinal + 1) * when (type) {
            FortuneType.DAILY -> today.dayOfYear
            FortuneType.WEEKLY -> today.dayOfYear / 7
            FortuneType.MONTHLY -> today.monthValue
        }
        val r = { range: Int -> abs(seed.hashCode() % range) }

        val summaryList = summaries[zodiac] ?: listOf("运势平稳，顺势而为。")

        return ZodiacFortune(
            zodiac = zodiac,
            type = type,
            overall = (r(3) + 3),
            love = (r(4) + 2),
            career = (r(4) + 2),
            wealth = (r(4) + 2),
            health = (r(3) + 3),
            summary = summaryList[r(summaryList.size)],
            advice = advices[r(advices.size)],
            luckyColor = luckyColors[r(luckyColors.size)],
            luckyNumber = r(9) + 1,
            date = today.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"))
        )
    }
}
