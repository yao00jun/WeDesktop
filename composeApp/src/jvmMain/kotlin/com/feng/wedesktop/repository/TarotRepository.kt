package com.feng.wedesktop.repository

import com.feng.wedesktop.database.TarotReadingTable
import com.feng.wedesktop.database.dbQuery
import com.feng.wedesktop.model.*
import com.feng.wedesktop.util.AppLogger
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.serialization.decodeFromString
import org.jetbrains.exposed.sql.insert
import org.jetbrains.exposed.sql.selectAll
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

object TarotRepository {

    private val json = Json { ignoreUnknownKeys = true }

    // ── 22 张大阿卡纳牌库 ──────────────────────────────────────────
    val majorArcana: List<TarotCard> = listOf(
        TarotCard(0, "愚者", "The Fool", Arcana.MAJOR,
            "新的开始，冒险精神，无限可能，天真纯粹",
            "鲁莽冲动，缺乏计划，逃避责任",
            "风", listOf("自由", "开始", "冒险")),
        TarotCard(1, "魔法师", "The Magician", Arcana.MAJOR,
            "意志力，技能，创造力，行动力",
            "操纵，欺骗，能力未发挥",
            "风/火", listOf("技能", "意志", "创造")),
        TarotCard(2, "女祭司", "The High Priestess", Arcana.MAJOR,
            "直觉，潜意识，内在智慧，神秘",
            "隐藏的秘密，忽视直觉，表面化",
            "水", listOf("直觉", "神秘", "智慧")),
        TarotCard(3, "女皇", "The Empress", Arcana.MAJOR,
            "丰盛，母性，自然，创造力，繁荣",
            "依赖，停滞，创作阻碍",
            "土", listOf("丰盛", "母性", "自然")),
        TarotCard(4, "皇帝", "The Emperor", Arcana.MAJOR,
            "权威，稳定，秩序，领导力，保护",
            "独裁，控制欲，缺乏弹性",
            "火", listOf("权威", "稳定", "秩序")),
        TarotCard(5, "教皇", "The Hierophant", Arcana.MAJOR,
            "传统，精神指引，机构，智慧传授",
            "打破传统，叛逆，个人信仰",
            "土", listOf("传统", "信仰", "指引")),
        TarotCard(6, "恋人", "The Lovers", Arcana.MAJOR,
            "爱情，和谐，选择，价值观统一",
            "失衡，错误选择，价值观冲突",
            "风", listOf("爱情", "选择", "和谐")),
        TarotCard(7, "战车", "The Chariot", Arcana.MAJOR,
            "意志力，胜利，控制，决心，前进",
            "失控，方向迷失，强行为之",
            "水", listOf("胜利", "控制", "前进")),
        TarotCard(8, "力量", "Strength", Arcana.MAJOR,
            "内在力量，勇气，耐心，慈悲",
            "软弱，自我怀疑，缺乏自信",
            "火", listOf("力量", "勇气", "耐心")),
        TarotCard(9, "隐者", "The Hermit", Arcana.MAJOR,
            "内省，孤独，寻求真理，智慧引导",
            "孤立，拒绝帮助，迷失方向",
            "土", listOf("内省", "智慧", "孤独")),
        TarotCard(10, "命运之轮", "Wheel of Fortune", Arcana.MAJOR,
            "命运转变，机遇，循环，好运降临",
            "厄运，抗拒变化，命运不顺",
            "火", listOf("命运", "转变", "机遇")),
        TarotCard(11, "正义", "Justice", Arcana.MAJOR,
            "公平，真相，因果，责任，法律",
            "不公正，逃避责任，失衡",
            "风", listOf("公平", "真相", "因果")),
        TarotCard(12, "倒吊人", "The Hanged Man", Arcana.MAJOR,
            "暂停，牺牲，新视角，接受，等待",
            "拖延，执念，无谓牺牲",
            "水", listOf("暂停", "牺牲", "视角")),
        TarotCard(13, "死神", "Death", Arcana.MAJOR,
            "结束与开始，转化，放下，过渡",
            "抗拒变化，停滞，无法释怀",
            "水", listOf("转化", "结束", "重生")),
        TarotCard(14, "节制", "Temperance", Arcana.MAJOR,
            "平衡，耐心，适度，融合，愈合",
            "失衡，过度，缺乏耐心",
            "火", listOf("平衡", "适度", "耐心")),
        TarotCard(15, "恶魔", "The Devil", Arcana.MAJOR,
            "束缚，物质，阴暗面，执念，诱惑",
            "解脱束缚，觉醒，释放恐惧",
            "土", listOf("束缚", "执念", "阴暗")),
        TarotCard(16, "塔", "The Tower", Arcana.MAJOR,
            "突变，崩塌，启示，解放，重建",
            "逃避危机，拒绝改变，延迟灾难",
            "火", listOf("变革", "崩塌", "启示")),
        TarotCard(17, "星星", "The Star", Arcana.MAJOR,
            "希望，灵感，平静，信念，愈合",
            "绝望，失去信念，幻灭",
            "风", listOf("希望", "灵感", "信念")),
        TarotCard(18, "月亮", "The Moon", Arcana.MAJOR,
            "幻觉，潜意识，恐惧，直觉，迷惑",
            "困惑消散，恐惧克服，真相大白",
            "水", listOf("幻觉", "潜意识", "恐惧")),
        TarotCard(19, "太阳", "The Sun", Arcana.MAJOR,
            "成功，活力，喜悦，清晰，积极",
            "暂时挫折，过度乐观，失去活力",
            "火", listOf("成功", "喜悦", "活力")),
        TarotCard(20, "审判", "Judgement", Arcana.MAJOR,
            "觉醒，重生，召唤，宽恕，反思",
            "自我怀疑，拒绝觉醒，不原谅",
            "火", listOf("觉醒", "重生", "反思")),
        TarotCard(21, "世界", "The World", Arcana.MAJOR,
            "完成，整合，圆满，成就，旅程终点",
            "未完成，延迟，缺乏完结",
            "土", listOf("完成", "圆满", "成就"))
    )

    private val spreadPositions = mapOf(
        SpreadType.SINGLE to listOf("当下处境"),
        SpreadType.THREE_CARD to listOf("过去", "现在", "未来"),
        SpreadType.CELTIC_CROSS to listOf(
            "当前处境", "阻碍/助力", "远因", "近因",
            "可能结果", "近未来", "你自己", "外部影响",
            "希望与恐惧", "最终结果"
        )
    )

    fun drawCards(spread: SpreadType): List<DrawnCard> {
        val positions = spreadPositions[spread]!!
        val shuffled = majorArcana.shuffled()
        return positions.mapIndexed { index, position ->
            val card = shuffled[index]
            val isReversed = (0..1).random() == 1
            DrawnCard(
                cardId = card.id,
                cardName = card.name,
                isReversed = isReversed,
                position = position,
                meaning = if (isReversed) card.reversedMeaning else card.uprightMeaning
            )
        }
    }

    suspend fun saveReading(userId: Int, spread: SpreadType, question: String, cards: List<DrawnCard>) {
        dbQuery {
            TarotReadingTable.insert {
                it[TarotReadingTable.userId] = userId
                it[TarotReadingTable.spread] = spread.name
                it[TarotReadingTable.question] = question
                it[TarotReadingTable.cardsJson] = json.encodeToString(cards)
                it[TarotReadingTable.createdAt] = LocalDateTime.now()
                    .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))
            }
        }
        AppLogger.user.info("用户 {} 保存塔罗占卜记录，牌阵：{}", userId, spread.displayName)
    }

    suspend fun getHistory(userId: Int): List<TarotReading> = dbQuery {
        TarotReadingTable.selectAll()
            .where { TarotReadingTable.userId eq userId }
            .orderBy(TarotReadingTable.id to org.jetbrains.exposed.sql.SortOrder.DESC)
            .map { row ->
                TarotReading(
                    id = row[TarotReadingTable.id],
                    userId = row[TarotReadingTable.userId],
                    spread = SpreadType.valueOf(row[TarotReadingTable.spread]),
                    cards = json.decodeFromString(row[TarotReadingTable.cardsJson]),
                    question = row[TarotReadingTable.question],
                    createdAt = row[TarotReadingTable.createdAt]
                )
            }
    }

    fun getCardById(id: Int): TarotCard? = majorArcana.find { it.id == id }
}
