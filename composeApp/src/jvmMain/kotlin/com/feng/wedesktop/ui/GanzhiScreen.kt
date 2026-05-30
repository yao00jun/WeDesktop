package com.feng.wedesktop.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.feng.wedesktop.model.BaZi
import com.feng.wedesktop.model.GanzhiReading
import com.feng.wedesktop.model.WuxingCount
import com.feng.wedesktop.ui.components.GlassBackground
import com.feng.wedesktop.ui.components.GlassCard
import com.feng.wedesktop.viewmodel.GanzhiViewModel

@Composable
fun GanzhiScreen(viewModel: GanzhiViewModel, userId: Int) {
    LaunchedEffect(userId) { viewModel.loadHistory(userId) }

    GlassBackground {
        Column(modifier = Modifier.fillMaxSize()) {
            // 标题栏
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
                        "☯ 天干地支·八字测算",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFFFD580)
                    )
                    Text(
                        "输入生辰八字，洞察命盘五行",
                        fontSize = 13.sp,
                        color = Color(0xFFAAAAAA),
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // 左侧输入区
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                "📅 输入生日",
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFFFD580),
                                fontSize = 16.sp
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = viewModel.birthYear,
                                    onValueChange = viewModel::updateBirthYear,
                                    label = { Text("年", color = Color(0xFFAAAAAA)) },
                                    modifier = Modifier.weight(1.2f),
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    colors = ganzhiTextFieldColors()
                                )
                                OutlinedTextField(
                                    value = viewModel.birthMonth,
                                    onValueChange = viewModel::updateBirthMonth,
                                    label = { Text("月", color = Color(0xFFAAAAAA)) },
                                    modifier = Modifier.weight(1f),
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    colors = ganzhiTextFieldColors()
                                )
                                OutlinedTextField(
                                    value = viewModel.birthDay,
                                    onValueChange = viewModel::updateBirthDay,
                                    label = { Text("日", color = Color(0xFFAAAAAA)) },
                                    modifier = Modifier.weight(1f),
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    colors = ganzhiTextFieldColors()
                                )
                            }
                            OutlinedTextField(
                                value = viewModel.birthHour,
                                onValueChange = viewModel::updateBirthHour,
                                label = { Text("出生时辰 (0-23时)", color = Color(0xFFAAAAAA)) },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                colors = ganzhiTextFieldColors()
                            )
                            Text(
                                "子时=0, 丑时=1-2, 寅时=3-4, 卯时=5-6, 辰时=7-8, 巳时=9-10\n"
                                    + "午时=11-12, 未时=13-14, 申时=15-16, 酉时=17-18, 戌时=19-20, 亥时=21-23",
                                fontSize = 11.sp,
                                color = Color(0xFF888888),
                                lineHeight = 16.sp
                            )
                        }
                    }

                    viewModel.errorMessage?.let { err ->
                        Text(err, color = Color(0xFFFF6B6B), fontSize = 13.sp,
                            modifier = Modifier.padding(horizontal = 4.dp))
                    }

                    Button(
                        onClick = { viewModel.calculate(userId) },
                        enabled = !viewModel.isLoading,
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFB8860B),
                            contentColor = Color.White
                        )
                    ) {
                        if (viewModel.isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = Color.White,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text("☯ 排盘测算", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        }
                    }

                    // 结果展示
                    AnimatedVisibility(
                        visible = viewModel.currentReading != null,
                        enter = fadeIn() + slideInVertically()
                    ) {
                        viewModel.currentReading?.let { reading ->
                            BaziResultCard(reading)
                        }
                    }
                }

                // 右侧历史
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        "📜 历史记录",
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFFFD580),
                        fontSize = 16.sp,
                        modifier = Modifier.padding(start = 4.dp)
                    )
                    if (viewModel.history.isEmpty()) {
                        GlassCard(modifier = Modifier.fillMaxWidth()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(32.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("暂无测算记录", color = Color(0xFF888888), fontSize = 14.sp)
                            }
                        }
                    } else {
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(viewModel.history) { record ->
                                HistoryItemCard(record)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BaziResultCard(reading: GanzhiReading) {
    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                "✨ 八字命盘",
                fontWeight = FontWeight.Bold,
                color = Color(0xFFFFD580),
                fontSize = 16.sp
            )
            // 四柱
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                PillarBox("年柱", reading.bazi.yearPillar.toString())
                PillarBox("月柱", reading.bazi.monthPillar.toString())
                PillarBox("日柱", reading.bazi.dayPillar.toString())
                PillarBox("时柱", reading.bazi.hourPillar.toString())
            }
            // 生肖
            Text(
                "生肖：${reading.shengXiao}",
                color = Color(0xFFFFD580),
                fontWeight = FontWeight.Medium,
                fontSize = 14.sp
            )
            // 五行分析
            HorizontalDivider(color = Color(0x33FFFFFF))
            Text(
                "五行分析",
                fontWeight = FontWeight.Bold,
                color = Color(0xFFBEC4FF),
                fontSize = 14.sp
            )
            WuxingBar(reading.wuxing)
            // 运势解读
            HorizontalDivider(color = Color(0x33FFFFFF))
            Text(
                "命盘解读",
                fontWeight = FontWeight.Bold,
                color = Color(0xFFBEC4FF),
                fontSize = 14.sp
            )
            Text(
                reading.fortuneSummary,
                color = Color(0xFFDDDDDD),
                fontSize = 13.sp,
                lineHeight = 20.sp
            )
        }
    }
}

@Composable
private fun PillarBox(label: String, value: String) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .background(
                Brush.verticalGradient(listOf(Color(0x33FFD580), Color(0x11FFD580))),
                RoundedCornerShape(10.dp)
            )
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        Text(label, color = Color(0xFF888888), fontSize = 12.sp)
        Text(
            value,
            color = Color(0xFFFFD580),
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(top = 4.dp)
        )
    }
}

@Composable
private fun WuxingBar(wuxing: WuxingCount) {
    val items = listOf(
        Triple("木", wuxing.wood, Color(0xFF4CAF50)),
        Triple("火", wuxing.fire, Color(0xFFFF5722)),
        Triple("土", wuxing.earth, Color(0xFFFFEB3B)),
        Triple("金", wuxing.metal, Color(0xFFE0E0E0)),
        Triple("水", wuxing.water, Color(0xFF2196F3))
    )
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        items.forEach { (name, count, color) ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(name, color = color, fontWeight = FontWeight.Bold,
                    fontSize = 14.sp, modifier = Modifier.width(20.dp))
                Box(
                    modifier = Modifier
                        .height(12.dp)
                        .weight(if (count > 0) count.toFloat() else 0.05f)
                        .background(color, RoundedCornerShape(6.dp))
                )
                Spacer(Modifier.weight(if (count < wuxing.total) (wuxing.total - count).toFloat() else 0.05f))
                Text("×$count", color = Color(0xFFAAAAAA), fontSize = 12.sp)
            }
        }
    }
}

@Composable
private fun HistoryItemCard(reading: GanzhiReading) {
    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    "${reading.birthYear}年${reading.birthMonth}月${reading.birthDay}日 ${reading.birthHour}时",
                    color = Color(0xFFFFD580),
                    fontWeight = FontWeight.Medium,
                    fontSize = 13.sp
                )
                Text(
                    reading.shengXiao,
                    color = Color(0xFFBEC4FF),
                    fontSize = 13.sp
                )
            }
            Text(
                "${reading.bazi.yearPillar} ${reading.bazi.monthPillar} ${reading.bazi.dayPillar} ${reading.bazi.hourPillar}",
                color = Color(0xFFDDDDDD),
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 4.dp)
            )
            Text(
                reading.createdAt,
                color = Color(0xFF666666),
                fontSize = 11.sp,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}

@Composable
private fun ganzhiTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = Color(0xFFFFD580),
    unfocusedBorderColor = Color(0x55FFFFFF),
    focusedTextColor = Color.White,
    unfocusedTextColor = Color(0xFFDDDDDD),
    cursorColor = Color(0xFFFFD580)
)
