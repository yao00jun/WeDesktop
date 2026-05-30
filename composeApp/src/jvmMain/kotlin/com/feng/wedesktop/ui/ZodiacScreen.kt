package com.feng.wedesktop.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.feng.wedesktop.model.FortuneType
import com.feng.wedesktop.model.Zodiac
import com.feng.wedesktop.model.ZodiacFortune
import com.feng.wedesktop.ui.components.GlassBackground
import com.feng.wedesktop.ui.components.GlassCard
import com.feng.wedesktop.viewmodel.ZodiacViewModel

@Composable
fun ZodiacScreen(viewModel: ZodiacViewModel) {
    GlassBackground {
        Column(modifier = Modifier.fillMaxSize()) {
            // 顶部标题
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.horizontalGradient(
                            listOf(Color(0x99161828), Color(0x991A1640))
                        )
                    )
                    .padding(horizontal = 24.dp, vertical = 16.dp)
            ) {
                Column {
                    Text(
                        "✨ 星座运势",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFBEC4FF)
                    )
                    Text(
                        "洞悉星象，把握命运轨迹",
                        fontSize = 13.sp,
                        color = Color(0x99BEC4FF)
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // 生日输入区
                BirthdayInputSection(viewModel)

                // 星座选择
                ZodiacPickerSection(viewModel)

                // 运势类型切换
                if (viewModel.selectedZodiac != null) {
                    FortuneTypeSelector(viewModel)
                }

                // 运势卡片
                AnimatedVisibility(
                    visible = viewModel.fortune != null,
                    enter = fadeIn() + slideInVertically(initialOffsetY = { it / 3 })
                ) {
                    viewModel.fortune?.let { fortune ->
                        FortuneDetailCard(fortune)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun BirthdayInputSection(viewModel: ZodiacViewModel) {
    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                "🎂 通过生日查询",
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFFBEC4FF)
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = viewModel.birthMonth,
                    onValueChange = { viewModel.updateBirthMonth(it) },
                    label = { Text("月", color = Color(0x99BEC4FF), fontSize = 12.sp) },
                    placeholder = { Text("01-12", color = Color(0x66BEC4FF), fontSize = 12.sp) },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFF7B8CDE),
                        unfocusedBorderColor = Color(0x44FFFFFF),
                        focusedTextColor = Color(0xFFBEC4FF),
                        unfocusedTextColor = Color(0xFFBEC4FF),
                        cursorColor = Color(0xFF7B8CDE),
                        focusedLabelColor = Color(0xFF7B8CDE),
                        unfocusedLabelColor = Color(0x99BEC4FF)
                    )
                )
                Text("月", color = Color(0x99BEC4FF), fontSize = 14.sp)
                OutlinedTextField(
                    value = viewModel.birthDay,
                    onValueChange = { viewModel.updateBirthDay(it) },
                    label = { Text("日", color = Color(0x99BEC4FF), fontSize = 12.sp) },
                    placeholder = { Text("01-31", color = Color(0x66BEC4FF), fontSize = 12.sp) },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFF7B8CDE),
                        unfocusedBorderColor = Color(0x44FFFFFF),
                        focusedTextColor = Color(0xFFBEC4FF),
                        unfocusedTextColor = Color(0xFFBEC4FF),
                        cursorColor = Color(0xFF7B8CDE),
                        focusedLabelColor = Color(0xFF7B8CDE),
                        unfocusedLabelColor = Color(0x99BEC4FF)
                    )
                )
                Text("日", color = Color(0x99BEC4FF), fontSize = 14.sp)
                Button(
                    onClick = { viewModel.detectFromBirthday() },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0x557B8CDE)
                    ),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("查询", color = Color(0xFFBEC4FF), fontSize = 13.sp)
                }
            }
        }
    }
}

@Composable
private fun ZodiacPickerSection(viewModel: ZodiacViewModel) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            "选择星座",
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color(0xFFBEC4FF),
            modifier = Modifier.padding(start = 4.dp)
        )
        // 分两行展示 12 星座
        val zodiacs = Zodiac.entries
        val firstRow = zodiacs.take(6)
        val secondRow = zodiacs.drop(6)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                firstRow.forEach { zodiac ->
                    ZodiacChip(
                        zodiac = zodiac,
                        selected = viewModel.selectedZodiac == zodiac,
                        onClick = { viewModel.selectZodiac(zodiac) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                secondRow.forEach { zodiac ->
                    ZodiacChip(
                        zodiac = zodiac,
                        selected = viewModel.selectedZodiac == zodiac,
                        onClick = { viewModel.selectZodiac(zodiac) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun ZodiacChip(
    zodiac: Zodiac,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(
                if (selected) Color(0x557B8CDE) else Color(0x22FFFFFF)
            )
            .border(
                1.dp,
                if (selected) Color(0xFF7B8CDE) else Color(0x33FFFFFF),
                RoundedCornerShape(12.dp)
            )
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(zodiac.symbol, fontSize = 18.sp, textAlign = TextAlign.Center)
        Text(
            zodiac.chineseName,
            fontSize = 10.sp,
            color = if (selected) Color(0xFFBEC4FF) else Color(0x99BEC4FF),
            textAlign = TextAlign.Center,
            maxLines = 1
        )
    }
}

@Composable
private fun FortuneTypeSelector(viewModel: ZodiacViewModel) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        FortuneType.entries.forEach { type ->
            val selected = viewModel.selectedType == type
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(20.dp))
                    .background(
                        if (selected) Color(0x557B8CDE) else Color(0x22FFFFFF)
                    )
                    .border(
                        1.dp,
                        if (selected) Color(0xFF7B8CDE) else Color(0x33FFFFFF),
                        RoundedCornerShape(20.dp)
                    )
                    .clickable { viewModel.selectType(type) }
                    .padding(vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    type.displayName,
                    fontSize = 13.sp,
                    color = if (selected) Color(0xFFBEC4FF) else Color(0x99BEC4FF),
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
                )
            }
        }
    }
}

@Composable
private fun FortuneDetailCard(fortune: ZodiacFortune) {
    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        glassColor = Color(0x2A1A1A50)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 星座标题
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    fortune.zodiac.symbol,
                    fontSize = 40.sp
                )
                Column {
                    Text(
                        fortune.zodiac.chineseName,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFBEC4FF)
                    )
                    Text(
                        "${fortune.zodiac.englishName} · ${fortune.type.displayName}",
                        fontSize = 13.sp,
                        color = Color(0x99BEC4FF)
                    )
                    Text(
                        fortune.date,
                        fontSize = 12.sp,
                        color = Color(0x66BEC4FF)
                    )
                }
                Spacer(modifier = Modifier.weight(1f))
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text("元素", fontSize = 11.sp, color = Color(0x66BEC4FF))
                    Text(
                        fortune.zodiac.element,
                        fontSize = 13.sp,
                        color = Color(0xFFBEC4FF),
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(fortune.zodiac.rulingPlanet, fontSize = 11.sp, color = Color(0x99BEC4FF))
                }
            }

            Divider(color = Color(0x22FFFFFF))

            // 运势评分
            Text(
                "运势指数",
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFFBEC4FF)
            )
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                FortuneBar(label = "综合运势", emoji = "⭐", score = fortune.overall, maxScore = 5)
                FortuneBar(label = "爱情运势", emoji = "💕", score = fortune.love, maxScore = 5)
                FortuneBar(label = "事业运势", emoji = "💼", score = fortune.career, maxScore = 5)
                FortuneBar(label = "财富运势", emoji = "💰", score = fortune.wealth, maxScore = 5)
                FortuneBar(label = "健康运势", emoji = "🌿", score = fortune.health, maxScore = 5)
            }

            Divider(color = Color(0x22FFFFFF))

            // 运势总结
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    "运势总结",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFFBEC4FF)
                )
                Text(
                    fortune.summary,
                    fontSize = 14.sp,
                    color = Color(0xFFCDD0F0),
                    lineHeight = 22.sp
                )
            }

            // 建议
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        Brush.horizontalGradient(
                            listOf(Color(0x337B8CDE), Color(0x221A1A60))
                        )
                    )
                    .border(1.dp, Color(0x337B8CDE), RoundedCornerShape(12.dp))
                    .padding(14.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Text("💡", fontSize = 16.sp)
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            "今日建议",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFFBEC4FF)
                        )
                        Text(
                            fortune.advice,
                            fontSize = 13.sp,
                            color = Color(0xFFCDD0F0),
                            lineHeight = 20.sp
                        )
                    }
                }
            }

            // 幸运信息
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                LuckyInfoChip(
                    modifier = Modifier.weight(1f),
                    label = "幸运色",
                    value = fortune.luckyColor,
                    emoji = "🎨"
                )
                LuckyInfoChip(
                    modifier = Modifier.weight(1f),
                    label = "幸运数字",
                    value = fortune.luckyNumber.toString(),
                    emoji = "🔢"
                )
                LuckyInfoChip(
                    modifier = Modifier.weight(1f),
                    label = "日期范围",
                    value = fortune.zodiac.dateRange,
                    emoji = "📅"
                )
            }
        }
    }
}

@Composable
private fun FortuneBar(label: String, emoji: String, score: Int, maxScore: Int) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(emoji, fontSize = 14.sp, modifier = Modifier.width(20.dp))
        Text(
            label,
            fontSize = 13.sp,
            color = Color(0x99BEC4FF),
            modifier = Modifier.width(72.dp)
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(Color(0x22FFFFFF))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(score.toFloat() / maxScore.toFloat())
                    .clip(RoundedCornerShape(3.dp))
                    .background(
                        Brush.horizontalGradient(
                            listOf(Color(0xFF5B6DD1), Color(0xFF9B7FDB))
                        )
                    )
            )
        }
        Text(
            "$score/$maxScore",
            fontSize = 12.sp,
            color = Color(0xFF7B8CDE),
            modifier = Modifier.width(32.dp),
            textAlign = TextAlign.End
        )
    }
}

@Composable
private fun LuckyInfoChip(modifier: Modifier = Modifier, label: String, value: String, emoji: String) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0x22FFFFFF))
            .border(1.dp, Color(0x33FFFFFF), RoundedCornerShape(12.dp))
            .padding(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(emoji, fontSize = 16.sp)
        Text(label, fontSize = 11.sp, color = Color(0x66BEC4FF), textAlign = TextAlign.Center)
        Text(
            value,
            fontSize = 13.sp,
            color = Color(0xFFBEC4FF),
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center
        )
    }
}