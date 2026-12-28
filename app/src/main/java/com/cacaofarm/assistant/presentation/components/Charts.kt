package com.cacaofarm.assistant.presentation.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.cacaofarm.assistant.util.formatDecimal

data class BarDatum(val label: String, val value: Float, val secondaryValue: Float = 0f)

@Composable
fun ChartCard(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    legend: List<Pair<String, Color>> = emptyList(),
    content: @Composable () -> Unit
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Column {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (legend.isNotEmpty()) {
                Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    legend.forEach { (lbl, col) ->
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(col))
                            Text(lbl, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
            content()
        }
    }
}

@Composable
fun SimpleBarChart(
    data: List<BarDatum>,
    primaryColor: Color,
    modifier: Modifier = Modifier,
    secondaryColor: Color? = null,
    unitSuffix: String = ""
) {
    if (data.isEmpty()) {
        Box(modifier = modifier.fillMaxWidth().height(120.dp), contentAlignment = Alignment.Center) {
            Text("No chart data yet", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        return
    }
    val maxVal = data.maxOf { maxOf(it.value, it.secondaryValue) }.coerceAtLeast(1f)
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Canvas(modifier = Modifier.fillMaxWidth().height(140.dp)) {
            val slotW = size.width / data.size.coerceAtLeast(1)
            val barW = if (secondaryColor != null) (slotW * 0.30f).coerceAtMost(24.dp.toPx()) else (slotW * 0.52f).coerceAtMost(38.dp.toPx())
            val baseline = size.height - 6.dp.toPx()
            val maxH = baseline - 8.dp.toPx()

            data.forEachIndexed { i, d ->
                val cx = i * slotW + slotW / 2f
                val h1 = (d.value / maxVal) * maxH
                if (secondaryColor != null) {
                    val h2 = (d.secondaryValue / maxVal) * maxH
                    drawRoundRect(
                        color = primaryColor,
                        topLeft = Offset(cx - barW - 2.dp.toPx(), baseline - h1),
                        size = Size(barW, h1.coerceAtLeast(3f)),
                        cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                    )
                    drawRoundRect(
                        color = secondaryColor,
                        topLeft = Offset(cx + 2.dp.toPx(), baseline - h2),
                        size = Size(barW, h2.coerceAtLeast(3f)),
                        cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                    )
                } else {
                    drawRoundRect(
                        color = primaryColor,
                        topLeft = Offset(cx - barW / 2f, baseline - h1),
                        size = Size(barW, h1.coerceAtLeast(3f)),
                        cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx())
                    )
                }
            }
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
            data.forEach { d ->
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                    Text(
                        text = d.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (secondaryColor == null) {
                        Text(
                            text = "${formatDecimal(d.value.toDouble(), 0)}$unitSuffix",
                            style = MaterialTheme.typography.labelSmall,
                            color = primaryColor,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SimpleLineChart(
    data: List<BarDatum>,
    lineColor: Color,
    modifier: Modifier = Modifier
) {
    if (data.size < 2) {
        Box(modifier = modifier.fillMaxWidth().height(110.dp), contentAlignment = Alignment.Center) {
            Text("Add at least 2 periods to plot trend", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        return
    }
    val minVal = data.minOf { it.value }.coerceAtMost(0f)
    val maxVal = data.maxOf { it.value }.coerceAtLeast(minVal + 1f)
    val range = (maxVal - minVal).coerceAtLeast(1f)
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Canvas(modifier = Modifier.fillMaxWidth().height(120.dp)) {
            val stepX = size.width / (data.size - 1).coerceAtLeast(1)
            val padY = 12.dp.toPx()
            val usableH = size.height - padY * 2
            val path = Path()
            data.forEachIndexed { idx, d ->
                val x = idx * stepX
                val y = padY + usableH * (1f - (d.value - minVal) / range)
                if (idx == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            drawPath(
                path = path,
                color = lineColor,
                style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
            )
            data.forEachIndexed { idx, d ->
                val x = idx * stepX
                val y = padY + usableH * (1f - (d.value - minVal) / range)
                drawCircle(color = lineColor, radius = 4.5.dp.toPx(), center = Offset(x, y))
            }
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            data.forEach { d ->
                Text(d.label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
            }
        }
    }
}

@Composable
fun HorizontalBreakdownBars(
    items: List<BarDatum>,
    colors: List<Color>,
    unitSuffix: String = " kg"
) {
    if (items.isEmpty()) {
        Text("No records yet", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        return
    }
    val total = items.sumOf { it.value.toDouble() }.toFloat().coerceAtLeast(1f)
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        items.forEachIndexed { idx, d ->
            val col = colors[idx % colors.size]
            val pct = (d.value / total).coerceIn(0f, 1f)
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(d.label, style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                    Text("${formatDecimal(d.value.toDouble(), 1)}$unitSuffix (${formatDecimal((pct * 100).toDouble(), 0)}%)", style = MaterialTheme.typography.labelSmall, color = col)
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(pct)
                            .fillMaxHeight()
                            .clip(CircleShape)
                            .background(col)
                    )
                }
            }
        }
    }
}
