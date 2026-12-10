package com.spendings.ui.components

import android.graphics.Paint
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.spendings.ui.theme.Manrope
import com.spendings.ui.theme.SpendingsColors
import com.spendings.util.formatCompact
import kotlin.math.ceil
import kotlin.math.log10
import kotlin.math.pow

data class ChartPoint(val label: String, val amount: Long)

@Composable
fun SpendingCurve(
    points: List<ChartPoint>,
    description: String,
    modifier: Modifier = Modifier,
) {
    val labelPaint = remember {
        Paint().apply {
            isAntiAlias = true
            textAlign = Paint.Align.RIGHT
            color = SpendingsColors.TextSecondary.toArgb()
        }
    }
    Column(modifier.semantics { contentDescription = description }) {
        Canvas(
            Modifier
                .fillMaxWidth()
                .height(176.dp),
        ) {
            if (points.isEmpty()) return@Canvas
            val left = 44.dp.toPx()
            val right = 8.dp.toPx()
            val top = 12.dp.toPx()
            val bottom = 12.dp.toPx()
            val chartWidth = size.width - left - right
            val chartHeight = size.height - top - bottom
            val maxValue = niceCeiling(points.maxOf { it.amount })
            val ticks = listOf(maxValue, maxValue / 2, 0L)
            labelPaint.textSize = 11.sp.toPx()
            labelPaint.color = SpendingsColors.TextSecondary.toArgb()

            ticks.forEach { tick ->
                val y = top + chartHeight * (1f - tick.toFloat() / maxValue.toFloat())
                drawLine(
                    color = SpendingsColors.Border,
                    start = Offset(left, y),
                    end = Offset(size.width - right, y),
                    strokeWidth = 1.dp.toPx(),
                )
                drawContext.canvas.nativeCanvas.drawText(
                    formatCompact(tick),
                    left - 8.dp.toPx(),
                    y + 4.dp.toPx(),
                    labelPaint,
                )
            }

            val coordinates = points.mapIndexed { index, point ->
                val x = if (points.size == 1) {
                    left + chartWidth / 2f
                } else {
                    left + chartWidth * index / (points.size - 1)
                }
                val y = top + chartHeight * (1f - point.amount.toFloat() / maxValue.toFloat())
                Offset(x, y)
            }
            val curve = smoothPath(coordinates)
            val fill = Path().apply {
                addPath(curve)
                lineTo(coordinates.last().x, top + chartHeight)
                lineTo(coordinates.first().x, top + chartHeight)
                close()
            }
            drawPath(
                path = fill,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        SpendingsColors.Emerald.copy(alpha = 0.28f),
                        SpendingsColors.Emerald.copy(alpha = 0f),
                    ),
                    startY = top,
                    endY = top + chartHeight,
                ),
            )
            drawPath(
                path = curve,
                color = SpendingsColors.Emerald,
                style = Stroke(
                    width = 2.4.dp.toPx(),
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round,
                ),
            )
            val highlight = coordinates.last()
            drawCircle(
                color = SpendingsColors.Emerald.copy(alpha = 0.28f),
                radius = 9.dp.toPx(),
                center = highlight,
            )
            drawCircle(
                color = SpendingsColors.Emerald,
                radius = 4.5.dp.toPx(),
                center = highlight,
            )
        }
        Row(
            Modifier
                .fillMaxWidth()
                .padding(start = 44.dp, end = 8.dp),
        ) {
            points.forEach { point ->
                Text(
                    text = point.label,
                    modifier = Modifier.weight(1f),
                    color = SpendingsColors.TextSecondary,
                    fontFamily = Manrope,
                    fontSize = 11.sp,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
fun MonthBars(
    points: List<ChartPoint>,
    description: String,
    modifier: Modifier = Modifier,
) {
    val max = (points.maxOfOrNull { it.amount } ?: 0L).coerceAtLeast(1L)
    Row(
        modifier
            .fillMaxWidth()
            .height(148.dp)
            .semantics { contentDescription = description },
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.Bottom,
    ) {
        points.forEachIndexed { index, point ->
            val fraction = (point.amount.toFloat() / max.toFloat()).coerceIn(0f, 1f)
            val current = index == points.lastIndex
            Column(
                Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(
                    Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.BottomCenter,
                ) {
                    Box(
                        Modifier
                            .fillMaxWidth(0.46f)
                            .fillMaxHeight(if (point.amount == 0L) 0.015f else fraction.coerceAtLeast(0.04f))
                            .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
                            .background(
                                if (current) {
                                    SpendingsColors.Emerald
                                } else {
                                    SpendingsColors.Emerald.copy(alpha = 0.38f)
                                },
                            ),
                    )
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    text = point.label,
                    color = if (current) SpendingsColors.TextPrimary else SpendingsColors.TextSecondary,
                    fontFamily = Manrope,
                    fontWeight = if (current) FontWeight.Medium else FontWeight.Normal,
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

private fun smoothPath(points: List<Offset>): Path {
    val path = Path()
    if (points.isEmpty()) return path
    path.moveTo(points.first().x, points.first().y)
    for (index in 1 until points.size) {
        val previous = points[index - 1]
        val current = points[index]
        val midX = (previous.x + current.x) / 2f
        path.cubicTo(midX, previous.y, midX, current.y, current.x, current.y)
    }
    return path
}

private fun niceCeiling(value: Long): Long {
    if (value <= 0L) return 100_000L
    val padded = ceil(value * 1.2).toLong().coerceAtLeast(value + 1)
    val magnitude = 10.0.pow(kotlin.math.floor(log10(padded.toDouble()))).toLong().coerceAtLeast(1L)
    val normalized = padded.toDouble() / magnitude
    val step = when {
        normalized <= 1.0 -> magnitude
        normalized <= 2.0 -> magnitude * 2
        normalized <= 5.0 -> magnitude * 5
        else -> magnitude * 10
    }
    return ((padded + step - 1) / step) * step
}
