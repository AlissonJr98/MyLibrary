package io.github.alissonjr98.mylibrary.ui.stats

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import io.github.alissonjr98.mylibrary.domain.stats.GenreSlice

private val ChartPalette = listOf(
    Color(0xFF6D4C41), Color(0xFF4E6B5A), Color(0xFF8C5E00), Color(0xFF3F51B5),
    Color(0xFF00897B), Color(0xFFD81B60), Color(0xFF8E24AA), Color(0xFFF4511E),
    Color(0xFF039BE5), Color(0xFF7CB342)
)

@Composable
fun GenreDonutChart(
    slices: List<GenreSlice>,
    modifier: Modifier = Modifier
) {
    if (slices.isEmpty()) {
        Text(
            text = "Nenhum livro lido neste período.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        return
    }

    var selectedIndex by remember(slices) { mutableStateOf<Int?>(null) }

    Column(modifier = modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.size(180.dp)) {
            Canvas(modifier = Modifier.size(180.dp)) {
                var startAngle = -90f
                val strokeWidth = 34.dp.toPx()
                slices.forEachIndexed { index, slice ->
                    val sweep = (slice.percentage / 100f) * 360f
                    val color = ChartPalette[index % ChartPalette.size]
                    val isSelected = selectedIndex == index
                    drawArc(
                        color = color,
                        startAngle = startAngle,
                        sweepAngle = sweep,
                        useCenter = false,
                        style = Stroke(
                            width = if (isSelected) strokeWidth + 8.dp.toPx() else strokeWidth,
                            cap = StrokeCap.Butt
                        )
                    )
                    startAngle += sweep
                }
            }
            val focused = selectedIndex?.let { slices.getOrNull(it) }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = focused?.count?.toString() ?: slices.sumOf { it.count }.toString(),
                    style = MaterialTheme.typography.titleLarge
                )
                Text(
                    text = focused?.genre?.displayNamePt ?: "Total",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            slices.forEachIndexed { index, slice ->
                val color = ChartPalette[index % ChartPalette.size]
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { selectedIndex = if (selectedIndex == index) null else index }
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .background(color, CircleShape)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = slice.genre.displayNamePt,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "${slice.count} (${"%.0f".format(slice.percentage)}%)",
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }
        }
    }
}

@Composable
fun MonthlyBarChart(
    monthlyCounts: List<Int>,
    modifier: Modifier = Modifier
) {
    val months = listOf("J", "F", "M", "A", "M", "J", "J", "A", "S", "O", "N", "D")
    val maxVal = (monthlyCounts.maxOrNull() ?: 1).coerceAtLeast(1)
    val barColor = MaterialTheme.colorScheme.primary
    val trackColor = MaterialTheme.colorScheme.surfaceVariant

    Column(modifier = modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp)
        ) {
            val count = 12
            val slotWidth = size.width / count
            val barWidth = slotWidth * 0.55f
            for (i in 0 until count) {
                val value = monthlyCounts.getOrElse(i) { 0 }
                val left = i * slotWidth + (slotWidth - barWidth) / 2f
                drawRoundRect(
                    color = trackColor,
                    topLeft = Offset(left, 0f),
                    size = Size(barWidth, size.height),
                    cornerRadius = CornerRadius(6f, 6f)
                )
                if (value > 0) {
                    val barHeight = (value.toFloat() / maxVal.toFloat()) * size.height
                    drawRoundRect(
                        color = barColor,
                        topLeft = Offset(left, size.height - barHeight),
                        size = Size(barWidth, barHeight),
                        cornerRadius = CornerRadius(6f, 6f)
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
            months.forEachIndexed { idx, label ->
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(label, style = MaterialTheme.typography.labelSmall)
                    Text(
                        text = monthlyCounts.getOrElse(idx) { 0 }.toString(),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
