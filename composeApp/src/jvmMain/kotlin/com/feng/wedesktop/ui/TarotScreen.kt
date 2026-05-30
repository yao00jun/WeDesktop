package com.feng.wedesktop.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.feng.wedesktop.model.DrawnCard
import com.feng.wedesktop.model.SpreadType
import com.feng.wedesktop.model.TarotReading
import com.feng.wedesktop.repository.TarotRepository
import com.feng.wedesktop.ui.components.GlassBackground
import com.feng.wedesktop.ui.components.GlassCard
import com.feng.wedesktop.viewmodel.TarotViewModel

@Composable
fun TarotScreen(viewModel: TarotViewModel) {
    var selectedTab by remember { mutableStateOf(0) }
    val tabs = listOf("占卜", "历史", "牌库")

    GlassBackground {
        Column(modifier = Modifier.fillMaxSize()) {
            // 顶部标题
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.horizontalGradient(
                            listOf(Color(0x99161828), Color(0x992A1840))
                        )
                    )
                    .padding(horizontal = 24.dp, vertical = 16.dp)
            ) {
                Column {
                    Text(
                        "✨ 塔罗占卜",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFBEC4FF)
                    )
                    Text(
                        "探索内心，感知命运",
                        fontSize = 13.sp,
                        color = Color(0x99BEC4FF)
                    )
                }
            }

            // Tab 切换
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                tabs.forEachIndexed { index, title ->
                    val selected = selectedTab == index
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(
                                if (selected) Color(0x557B8CDE) else Color(0x22FFFFFF)
                            )
                            .border(
                                1.dp,
                                if (selected) Color(0xFF7B8CDE) else Color(0x33FFFFFF),
                                RoundedCornerShape(20.dp)
                            )
                            .clickable { selectedTab = index }
                            .padding(horizontal = 20.dp, vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            title,
                            fontSize = 14.sp,
                            color = if (selected) Color(0xFFBEC4FF) else Color(0x99BEC4FF),
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
                        )
                    }
                }
            }

            // 内容
            when (selectedTab) {
                0 -> DrawTab(viewModel)
                1 -> HistoryTab(viewModel)
                2 -> CardLibraryTab()
            }
        }
    }
}

@Composable
private fun DrawTab(viewModel: TarotViewModel) {
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 牌阵选择
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("选择牌阵", fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFFBEC4FF))
                SpreadType.entries.forEach { spread ->
                    val selected = viewModel.selectedSpread == spread
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (selected) Color(0x337B8CDE) else Color(0x11FFFFFF))
                            .border(1.dp, if (selected) Color(0xFF7B8CDE) else Color(0x22FFFFFF), RoundedCornerShape(10.dp))
                            .clickable { viewModel.selectSpread(spread) }
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = selected,
                            onClick = { viewModel.selectSpread(spread) },
                            colors = RadioButtonDefaults.colors(selectedColor = Color(0xFF7B8CDE))
                        )
                        Spacer(Modifier.width(8.dp))
                        Column {
                            Text(spread.displayName, fontSize = 14.sp, color = Color(0xFFCDD0F0))
                            Text("${spread.cardCount} 张牌", fontSize = 12.sp, color = Color(0x99CDD0F0))
                        }
                    }
                }
            }
        }

        // 提问输入
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("你的问题（可选）", fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFFBEC4FF))
                OutlinedTextField(
                    value = viewModel.question,
                    onValueChange = { viewModel.updateQuestion(it) },
                    placeholder = { Text("请输入你想占卜的问题…", color = Color(0x66CDD0F0)) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFF7B8CDE),
                        unfocusedBorderColor = Color(0x44FFFFFF),
                        focusedTextColor = Color(0xFFCDD0F0),
                        unfocusedTextColor = Color(0xFFCDD0F0),
                        cursorColor = Color(0xFF7B8CDE)
                    ),
                    maxLines = 3
                )
            }
        }

        // 占卜按钮
        Button(
            onClick = { viewModel.drawCards() },
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF7B8CDE),
                contentColor = Color.White
            )
        ) {
            Text("✨ 开始占卜", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
        }

        // 抽牌结果
        AnimatedVisibility(
            visible = viewModel.drawnCards.isNotEmpty(),
            enter = fadeIn() + slideInVertically(initialOffsetY = { it / 2 })
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    "🌙 占卜结果",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFBEC4FF)
                )
                viewModel.drawnCards.forEach { drawn ->
                    DrawnCardItem(drawn)
                }

                // 保存按钮
                if (!viewModel.isSaved) {
                    OutlinedButton(
                        onClick = { viewModel.saveReading() },
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        shape = RoundedCornerShape(14.dp),
                        border = ButtonDefaults.outlinedButtonBorder.copy(
                            brush = Brush.horizontalGradient(
                                listOf(Color(0xFF7B8CDE), Color(0xFF9B8FC0))
                            )
                        )
                    ) {
                        Text("保存此次占卜", color = Color(0xFFBEC4FF))
                    }
                } else {
                    Text(
                        "✓ 已保存到历史记录",
                        color = Color(0xFF7B8CDE),
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
private fun DrawnCardItem(drawn: DrawnCard) {
    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    drawn.position,
                    fontSize = 12.sp,
                    color = Color(0x99BEC4FF),
                    modifier = Modifier
                        .background(Color(0x22FFFFFF), RoundedCornerShape(4.dp))
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                )
                Text(
                    if (drawn.isReversed) "逆位" else "正位",
                    fontSize = 12.sp,
                    color = if (drawn.isReversed) Color(0xFFFF6B8A) else Color(0xFF7BDEAA),
                    modifier = Modifier
                        .background(
                            if (drawn.isReversed) Color(0x22FF6B8A) else Color(0x227BDEAA),
                            RoundedCornerShape(4.dp)
                        )
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                )
            }
            Text(
                drawn.cardName,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFBEC4FF)
            )
            HorizontalDivider(color = Color(0x22FFFFFF), thickness = 1.dp)
            Text(
                drawn.meaning,
                fontSize = 14.sp,
                color = Color(0xFFCDD0F0),
                lineHeight = 22.sp
            )
        }
    }
}

@Composable
private fun HistoryTab(viewModel: TarotViewModel) {
    if (viewModel.isLoading) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = Color(0xFF7B8CDE))
        }
        return
    }
    if (viewModel.history.isEmpty()) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("🌙", fontSize = 48.sp)
                Spacer(Modifier.height(12.dp))
                Text("暂无占卜记录", color = Color(0x99BEC4FF), fontSize = 16.sp)
            }
        }
        return
    }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(viewModel.history) { reading ->
            HistoryItem(reading)
        }
    }
}

@Composable
private fun HistoryItem(reading: TarotReading) {
    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    reading.spread.displayName,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF7B8CDE)
                )
                Text(reading.createdAt.take(16), fontSize = 12.sp, color = Color(0x99BEC4FF))
            }
            if (reading.question.isNotBlank()) {
                Text(
                    "问：${reading.question}",
                    fontSize = 13.sp,
                    color = Color(0xFFCDD0F0),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(reading.cards) { card ->
                    Text(
                        "${card.cardName}${if (card.isReversed) "↓" else "↑"}",
                        fontSize = 12.sp,
                        color = Color(0xFFBEC4FF),
                        modifier = Modifier
                            .background(Color(0x22FFFFFF), RoundedCornerShape(6.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun CardLibraryTab() {
    val cards = TarotRepository.majorArcana
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(cards) { card: com.feng.wedesktop.model.TarotCard ->
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // 编号徽章
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .background(
                                Brush.radialGradient(listOf(Color(0x557B8CDE), Color(0x222A1840))),
                                RoundedCornerShape(8.dp)
                            )
                            .border(1.dp, Color(0x447B8CDE), RoundedCornerShape(8.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "${card.id}",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF7B8CDE)
                        )
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(card.name, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFFBEC4FF))
                            Text(
                                card.element,
                                fontSize = 11.sp,
                                color = Color(0xFF9B8FC0),
                                modifier = Modifier
                                    .background(Color(0x22FFFFFF), RoundedCornerShape(4.dp))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                        Text(card.nameEn, fontSize = 12.sp, color = Color(0x99BEC4FF))
                        Text("正位：${card.uprightMeaning}", fontSize = 13.sp, color = Color(0xFFCDD0F0), lineHeight = 20.sp)
                        Text("逆位：${card.reversedMeaning}", fontSize = 13.sp, color = Color(0x99CDD0F0), lineHeight = 20.sp)
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            card.keywords.take(3).forEach { kw ->
                                Text(
                                    kw,
                                    fontSize = 11.sp,
                                    color = Color(0xFFBEC4FF),
                                    modifier = Modifier
                                        .background(Color(0x22FFFFFF), RoundedCornerShape(4.dp))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
