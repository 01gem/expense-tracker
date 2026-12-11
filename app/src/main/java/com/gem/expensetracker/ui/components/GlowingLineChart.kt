package com.gem.expensetracker.ui.components

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gem.expensetracker.data.MonthlyTotal

private val MONTH_LABELS = listOf("J", "F", "M", "A", "M", "J", "J", "A", "S", "O", "N", "D")

@Composable
fun GlowingLineChart(
    monthlyTotals: List<MonthlyTotal>,
    year: String, // the year being displayed, "yyyy"
    currentMonth: String, // today's month, format "yyyy-MM" (dot is shown only if it's in [year])
    onMonthClick: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val months = remember(monthlyTotals, year) {
        val byMonth = monthlyTotals.associate { it.month to it.total }
        (1..12).map { month -> byMonth["$year-${month.toString().padStart(2, '0')}"] ?: 0.0 }
    }
    val maxTotal = remember(months) { months.maxOrNull()?.coerceAtLeast(1.0) ?: 1.0 }
    val currentIndex = remember(currentMonth, year) {
        if (currentMonth.startsWith(year)) (currentMonth.takeLast(2).toIntOrNull() ?: 1) - 1 else -1
    }
    val primaryColor = MaterialTheme.colorScheme.primary

    Column(modifier = modifier.padding(16.dp)) {
        Spacer(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
                .pointerInput(year, months) {
                    detectTapGestures { offset ->
                        val clickedIndex = (offset.x / (size.width / 12f)).toInt().coerceIn(0, 11)
                        if (months[clickedIndex] > 0) {
                            onMonthClick("$year-${(clickedIndex + 1).toString().padStart(2, '0')}")
                        }
                    }
                }
                .drawWithCache {
                    // Everything here is rebuilt only when size or the data read here changes,
                    // not on every frame.
                    val canvasWidth = size.width
                    val canvasHeight = size.height
                    val topInset = 10.dp.toPx()
                    val usableHeight = canvasHeight - 20.dp.toPx()

                    val points = months.mapIndexed { index, total ->
                        val x = index * (canvasWidth / 12) + (canvasWidth / 24) // center of month slot
                        val y = canvasHeight - ((total / maxTotal) * usableHeight).toFloat() - topInset
                        Offset(x, y)
                    }

                    val glowPath = Path().apply {
                        moveTo(points.first().x, canvasHeight)
                        points.forEach { lineTo(it.x, it.y) }
                        lineTo(points.last().x, canvasHeight)
                        close()
                    }
                    val linePath = Path().apply {
                        moveTo(points.first().x, points.first().y)
                        for (i in 1 until points.size) lineTo(points[i].x, points[i].y)
                    }
                    val glowBrush = Brush.verticalGradient(
                        colors = listOf(primaryColor.copy(alpha = 0.4f), Color.Transparent),
                        startY = 0f,
                        endY = canvasHeight
                    )
                    val lineStroke = Stroke(
                        width = 4.dp.toPx(),
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round
                    )
                    val outerDot = 6.dp.toPx()
                    val innerDot = 3.dp.toPx()

                    onDrawBehind {
                        // 1. Glow (area under the line)
                        drawPath(path = glowPath, brush = glowBrush)
                        // 2. Main line
                        drawPath(path = linePath, color = primaryColor, style = lineStroke)
                        // 3. Current month dot
                        if (currentIndex in points.indices) {
                            val p = points[currentIndex]
                            drawCircle(color = primaryColor, radius = outerDot, center = p)
                            drawCircle(color = Color.White, radius = innerDot, center = p)
                        }
                    }
                }
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            MONTH_LABELS.forEach { label ->
                Text(
                    text = label,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}
