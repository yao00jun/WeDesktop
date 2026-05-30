package com.feng.wedesktop.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.geometry.Offset
import java.awt.RenderingHints

/**
 * 磨砂玻璃卡片容器
 */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(20.dp),
    glassColor: Color = Color(0x22FFFFFF),
    borderColor: Color = Color(0x44FFFFFF),
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .clip(shape)
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0x33FFFFFF),
                        glassColor,
                        Color(0x11FFFFFF)
                    )
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0x88FFFFFF),
                        borderColor,
                        Color(0x22FFFFFF)
                    )
                ),
                shape = shape
            ),
        content = content
    )
}

/**
 * 深色渐变背景，带光晕装饰
 */
@Composable
fun GlassBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF0D1021),
                        Color(0xFF0A0C18),
                        Color(0xFF070914)
                    )
                )
            )
            .drawBehind {
                // 左上紫色光晕
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0x406040CC),
                            Color(0x00000000)
                        ),
                        center = Offset(size.width * 0.1f, size.height * 0.15f),
                        radius = size.minDimension * 0.7f
                    ),
                    radius = size.minDimension * 0.7f,
                    center = Offset(size.width * 0.1f, size.height * 0.15f)
                )
                // 右下蓝色光晕
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0x303070DD),
                            Color(0x00000000)
                        ),
                        center = Offset(size.width * 0.9f, size.height * 0.85f),
                        radius = size.minDimension * 0.6f
                    ),
                    radius = size.minDimension * 0.6f,
                    center = Offset(size.width * 0.9f, size.height * 0.85f)
                )
                // 中央微光
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0x15AABBFF),
                            Color(0x00000000)
                        ),
                        center = Offset(size.width * 0.5f, size.height * 0.4f),
                        radius = size.minDimension * 0.5f
                    ),
                    radius = size.minDimension * 0.5f,
                    center = Offset(size.width * 0.5f, size.height * 0.4f)
                )
            },
        content = content
    )
}
