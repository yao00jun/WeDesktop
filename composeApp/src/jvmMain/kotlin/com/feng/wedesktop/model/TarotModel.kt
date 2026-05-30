package com.feng.wedesktop.model

import kotlinx.serialization.Serializable

enum class Arcana { MAJOR, MINOR }

enum class SpreadType(val displayName: String, val cardCount: Int) {
    SINGLE("单张牌阵", 1),
    THREE_CARD("三张牌阵（过去·现在·未来）", 3),
    CELTIC_CROSS("凯尔特十字（十张）", 10)
}

data class TarotCard(
    val id: Int,
    val name: String,
    val nameEn: String,
    val arcana: Arcana,
    val uprightMeaning: String,
    val reversedMeaning: String,
    val element: String,
    val keywords: List<String>
)

@Serializable
data class DrawnCard(
    val cardId: Int,
    val cardName: String,
    val isReversed: Boolean,
    val position: String,
    val meaning: String
)

data class TarotReading(
    val id: Int = 0,
    val userId: Int,
    val spread: SpreadType,
    val cards: List<DrawnCard>,
    val question: String,
    val createdAt: String
)
