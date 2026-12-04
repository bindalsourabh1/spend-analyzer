package com.example.myapplication.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.myapplication.data.sms.TransactionCategory
import kotlin.math.min
import kotlin.math.roundToInt

private val categoryColors: Map<TransactionCategory, Color> = mapOf(
    TransactionCategory.Investments to Color(0xFF303F9F),
    TransactionCategory.Groceries to Color(0xFF388E3C),
    TransactionCategory.FoodDrinks to Color(0xFFF57C00),
    TransactionCategory.Shopping to Color(0xFF7B1FA2),
    TransactionCategory.Travel to Color(0xFF1976D2),
    TransactionCategory.Bills to Color(0xFF00897B),
    TransactionCategory.Entertainment to Color(0xFFC2185B),
    TransactionCategory.Health to Color(0xFFD32F2F),
    TransactionCategory.Education to Color(0xFF5D4037),
    TransactionCategory.Rent to Color(0xFF455A64),
    TransactionCategory.Cash to Color(0xFF689F38),
    TransactionCategory.Transfers to Color(0xFF78909C),
    TransactionCategory.Income to Color(0xFF2E7D32),
    TransactionCategory.Other to Color(0xFF9E9E9E)
)

internal fun colorFor(category: TransactionCategory): Color =
    categoryColors.getValue(category)

@Composable
fun InsightsContent(
    summary: MonthSummary,
    modifier: Modifier = Modifier,
    onCategorySelected: (TransactionCategory) -> Unit
) {
    if (summary.categoryTotals.isEmpty()) {
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "No spending recorded for ${summary.label}",
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        return
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Spent in ${summary.label}",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = formatMinor(summary.spentMinor),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(20.dp))

        DonutChart(
            slices = summary.categoryTotals.map {
                DonutSlice(color = colorFor(it.category), value = it.totalMinor.toFloat())
            },
            modifier = Modifier.size(210.dp)
        )

        Spacer(modifier = Modifier.height(24.dp))

        summary.categoryTotals.forEach { entry ->
            CategoryLegendRow(
                categoryName = entry.category.displayName,
                amountMinor = entry.totalMinor,
                percent = (entry.totalMinor * 100.0 / summary.spentMinor.coerceAtLeast(1)).roundToInt(),
                dotColor = colorFor(entry.category),
                onClick = { onCategorySelected(entry.category) }
            )
        }
    }
}

data class DonutSlice(val color: Color, val value: Float)

@Composable
fun DonutChart(slices: List<DonutSlice>, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val stroke = 36.dp.toPx()
        val diameter = min(size.width, size.height) - stroke
        val topLeft = Offset(
            x = (size.width - diameter) / 2f,
            y = (size.height - diameter) / 2f
        )
        val arcSize = Size(diameter, diameter)
        val total = slices.sumOf { it.value.toDouble() }.toFloat().coerceAtLeast(0.0001f)
        var startAngle = -90f
        slices.forEach { slice ->
            val sweep = slice.value / total * 360f
            drawArc(
                color = slice.color,
                startAngle = startAngle,
                sweepAngle = sweep,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = stroke, cap = StrokeCap.Butt)
            )
            startAngle += sweep
        }
    }
}

@Composable
private fun CategoryLegendRow(
    categoryName: String,
    amountMinor: Long,
    percent: Int,
    dotColor: Color,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(12.dp)
                .background(color = dotColor, shape = CircleShape)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = categoryName,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = "$percent%",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.width(14.dp))
        Text(
            text = formatMinor(amountMinor),
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold
        )
    }
}
