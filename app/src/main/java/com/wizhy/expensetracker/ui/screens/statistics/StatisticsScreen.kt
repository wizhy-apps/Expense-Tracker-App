package com.wizhy.expensetracker.ui.screens.statistics

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.DonutLarge
import androidx.compose.material.icons.outlined.PieChart
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wizhy.expensetracker.domain.model.MoneyCalculator
import com.wizhy.expensetracker.ui.components.WizhyCircularBackButton
import com.wizhy.expensetracker.ui.components.WizhyEmptyState
import com.wizhy.expensetracker.ui.components.WizhyIconTile
import com.wizhy.expensetracker.ui.components.WizhyIcons
import com.wizhy.expensetracker.ui.components.WizhyMonthPickerPill
import com.wizhy.expensetracker.ui.components.WizhySegmentedPillToggle
import com.wizhy.expensetracker.ui.components.WizhySplitAmountText
import com.wizhy.expensetracker.ui.theme.WizhySpacing
import com.wizhy.expensetracker.ui.theme.WizhyTheme
import java.time.YearMonth
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

@Composable
fun StatisticsScreen(
    uiState: ReportUiState,
    onBack: () -> Unit,
    onMonthSelected: (YearMonth) -> Unit,
    onSelectExpenseTab: (Boolean) -> Unit,
    onSetDonutMode: (Boolean) -> Unit,
    onSelectSlice: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = WizhyTheme.colors
    val modeLabel = if (uiState.isExpenseTab) "Expenses" else "Income"

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(colors.backgroundPrimary),
        contentPadding = PaddingValues(
            start = WizhySpacing.lg,
            end = WizhySpacing.lg,
            top = WizhySpacing.md,
            bottom = 100.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(WizhySpacing.lg),
    ) {
        // Top Header: <- Report | Month Picker
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    WizhyCircularBackButton(onClick = onBack)
                    Text(
                        text = "Report",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = colors.textPrimary,
                    )
                }
                WizhyMonthPickerPill(
                    selectedMonth = uiState.selectedMonth,
                    onMonthSelected = onMonthSelected,
                )
            }
        }

        // Segmented Pill Toggle: Expenses | Income
        item {
            WizhySegmentedPillToggle(
                options = listOf("Expenses", "Income"),
                selectedIndex = if (uiState.isExpenseTab) 0 else 1,
                onSelect = { onSelectExpenseTab(it == 0) },
            )
        }

        // Section Header + Bar / Donut Toggle
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "$modeLabel Report",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = colors.textPrimary,
                )
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = colors.surfaceElevated,
                ) {
                    Row(
                        modifier = Modifier.padding(3.dp),
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        ChartToggleIcon(
                            icon = Icons.Outlined.BarChart,
                            contentDescription = "Bar chart view",
                            active = !uiState.showDonutChart,
                            onClick = { onSetDonutMode(false) },
                        )
                        ChartToggleIcon(
                            icon = Icons.Outlined.DonutLarge,
                            contentDescription = "Donut chart view",
                            active = uiState.showDonutChart,
                            onClick = { onSetDonutMode(true) },
                        )
                    }
                }
            }
        }

        // Chart Area
        item {
            if (uiState.categories.isEmpty()) {
                WizhyEmptyState(
                    icon = Icons.Outlined.PieChart,
                    title = "No $modeLabel Data",
                    description = "Record some ${modeLabel.lowercase()} transactions in this month to see your interactive chart.",
                )
            } else if (uiState.showDonutChart) {
                InteractiveDonutChart(
                    items = uiState.categories,
                    totalMinor = uiState.totalAmountMinor,
                    currencyCode = uiState.currencyCode,
                    totalLabel = "Total $modeLabel",
                    selectedIndex = uiState.selectedCategoryIndex,
                    onSelectSlice = onSelectSlice,
                )
            } else {
                CategoryBarChart(
                    items = uiState.categories.take(6),
                )
            }
        }

        // Breakdown List Header
        if (uiState.categories.isNotEmpty()) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "All $modeLabel",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = colors.textSecondary,
                    )
                    Text(
                        text = "Total ${MoneyCalculator.format(uiState.totalAmountMinor, uiState.currencyCode)}",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontFeatureSettings = "tnum",
                        ),
                        color = colors.textPrimary,
                    )
                }
            }

            itemsIndexed(uiState.categories, key = { idx, item -> "${item.categoryId}_${idx}" }) { idx, item ->
                val isSelected = idx == uiState.selectedCategoryIndex
                CategoryReportCard(
                    item = item,
                    currencyCode = uiState.currencyCode,
                    highlighted = isSelected,
                    onClick = { onSelectSlice(idx) },
                )
            }
        }
    }
}

@Composable
private fun ChartToggleIcon(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    active: Boolean,
    onClick: () -> Unit,
) {
    val colors = WizhyTheme.colors
    Surface(
        modifier = Modifier
            .size(36.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick),
        shape = CircleShape,
        color = if (active) colors.accentPrimary else Color.Transparent,
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = if (active) Color.White else colors.textSecondary,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

@Composable
private fun InteractiveDonutChart(
    items: List<ReportCategoryItem>,
    totalMinor: Long,
    currencyCode: String,
    totalLabel: String,
    selectedIndex: Int?,
    onSelectSlice: (Int) -> Unit,
) {
    val colors = WizhyTheme.colors
    val chartSize = 248.dp
    val strokeDp = 30.dp
    val strokePx = with(LocalDensity.current) { strokeDp.toPx() }
    val chartPx = with(LocalDensity.current) { chartSize.toPx() }
    val gapDegrees = if (items.size > 1) 4.5f else 0f

    val total = totalMinor.coerceAtLeast(1L).toFloat()
    val (sweeps, startAngles) = remember(items, total) {
        val computedSweeps = items.map { (it.amountMinor.toFloat() / total) * 360f }
        val computedStarts = ArrayList<Float>(computedSweeps.size)
        var cursor = -90f
        computedSweeps.forEach { sweep ->
            computedStarts.add(cursor)
            cursor += sweep
        }
        computedSweeps to computedStarts
    }

    val bgStroke = remember(strokePx) { Stroke(width = strokePx) }
    val sliceStroke = remember(strokePx) { Stroke(width = strokePx, cap = StrokeCap.Butt) }
    val activeSliceStroke = remember(strokePx) { Stroke(width = strokePx + 6f, cap = StrokeCap.Butt) }

    val activeTooltipData = remember(selectedIndex, items, startAngles, sweeps, chartPx, strokePx) {
        selectedIndex?.takeIf { it in items.indices }?.let { idx ->
            val midAngleDeg = startAngles[idx] + sweeps[idx] / 2f
            val rad = Math.toRadians(midAngleDeg.toDouble())
            val radius = (chartPx - strokePx) / 2f
            val cx = chartPx / 2f
            val cy = chartPx / 2f
            val x = cx + (radius * cos(rad)).toFloat()
            val y = cy + (radius * sin(rad)).toFloat()
            Triple(items[idx].percentOfTotal, x, y)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = WizhySpacing.sm),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier.size(chartSize),
            contentAlignment = Alignment.Center,
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(items, startAngles, sweeps, strokePx) {
                        detectTapGestures { tapOffset ->
                            val cx = size.width / 2f
                            val cy = size.height / 2f
                            val dx = tapOffset.x - cx
                            val dy = tapOffset.y - cy
                            val dist = sqrt(dx * dx + dy * dy)
                            val radius = (size.width - strokePx) / 2f
                            if (dist >= radius - strokePx && dist <= radius + strokePx) {
                                var angle = Math.toDegrees(atan2(dy.toDouble(), dx.toDouble())).toFloat()
                                if (angle < -90f) angle += 360f
                                var hitIdx = 0
                                for (i in items.indices) {
                                    if (angle >= startAngles[i] && angle < startAngles[i] + sweeps[i]) {
                                        hitIdx = i
                                        break
                                    }
                                }
                                onSelectSlice(hitIdx)
                            }
                        }
                    },
            ) {
                val inset = strokePx / 2f + 6f
                val arcSize = Size(size.width - inset * 2f, size.height - inset * 2f)
                val topLeft = Offset(inset, inset)

                // Soft background ring
                drawArc(
                    color = colors.surfaceElevated,
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = bgStroke,
                )

                items.forEachIndexed { idx, item ->
                    val sweep = (sweeps[idx] - gapDegrees).coerceAtLeast(1f)
                    val isActive = idx == selectedIndex
                    drawArc(
                        color = Color(item.colorHex),
                        startAngle = startAngles[idx] + gapDegrees / 2f,
                        sweepAngle = sweep,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = if (isActive) activeSliceStroke else sliceStroke,
                    )
                }
            }

            // Center Total Display
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = totalLabel,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary,
                )
                Spacer(modifier = Modifier.height(2.dp))
                WizhySplitAmountText(
                    formattedAmount = MoneyCalculator.format(totalMinor, currencyCode),
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        fontFeatureSettings = "tnum",
                    ),
                    primaryColor = colors.textPrimary,
                    decimalColor = colors.textSecondary.copy(alpha = 0.7f),
                )
            }

            // Floating Black Percentage Tooltip Pill
            if (activeTooltipData != null) {
                val (percent, px, py) = activeTooltipData
                Surface(
                    modifier = Modifier.offset {
                        IntOffset(
                            x = (px - chartPx / 2f).roundToInt(),
                            y = (py - chartPx / 2f).roundToInt(),
                        )
                    },
                    shape = RoundedCornerShape(999.dp),
                    color = Color(0xFF111318),
                    shadowElevation = 6.dp,
                ) {
                    Text(
                        text = "$percent%",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontFeatureSettings = "tnum",
                        ),
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun CategoryBarChart(
    items: List<ReportCategoryItem>,
) {
    val colors = WizhyTheme.colors
    val maxAmt = items.maxOfOrNull { it.amountMinor }?.coerceAtLeast(1L) ?: 1L

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = colors.surfaceCard,
        border = BorderStroke(1.dp, colors.borderSubtle),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
                .padding(WizhySpacing.lg),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.Bottom,
        ) {
            items.forEach { item ->
                val heightFraction = (item.amountMinor.toFloat() / maxAmt.toFloat()).coerceIn(0.08f, 1f)
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Bottom,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                ) {
                    Text(
                        text = "${item.percentOfTotal}%",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = colors.textSecondary,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Box(
                        modifier = Modifier
                            .width(24.dp)
                            .fillMaxHeight(heightFraction * 0.72f)
                            .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
                            .background(Color(item.colorHex)),
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = item.name.take(6),
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
private fun CategoryReportCard(
    item: ReportCategoryItem,
    currencyCode: String,
    highlighted: Boolean,
    onClick: () -> Unit,
) {
    val colors = WizhyTheme.colors
    val tint = Color(item.colorHex)
    val progressFraction = (item.percentOfTotal / 100f).coerceIn(0.02f, 1f)

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        color = colors.surfaceCard,
        border = BorderStroke(
            width = if (highlighted) 1.5.dp else 1.dp,
            color = if (highlighted) tint else colors.borderSubtle,
        ),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    WizhyIconTile(
                        icon = WizhyIcons.categoryIcon(item.iconName),
                        tint = tint,
                        size = 44.dp,
                        iconSize = 22.dp,
                        cornerRadius = 14.dp,
                    )
                    Column {
                        Text(
                            text = item.name,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = colors.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = "${item.percentOfTotal}% of total",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textSecondary,
                        )
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = MoneyCalculator.format(item.amountMinor, currencyCode),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontFeatureSettings = "tnum",
                        ),
                        color = colors.textPrimary,
                    )
                    val delta = item.vsLastMonthPercent
                    if (delta != null) {
                        val isHigher = delta > 0
                        val sign = if (isHigher) "+" else ""
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = if (isHigher) colors.expenseSoftBg else Color(0xFFE8F8EE),
                        ) {
                            Text(
                                text = "$sign$delta% vs last month",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 10.sp,
                                ),
                                color = if (isHigher) colors.expenseCoral else colors.incomeMint,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                            )
                        }
                    }
                }
            }

            // Bottom colored progress bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(colors.surfaceElevated),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progressFraction)
                        .height(6.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(tint),
                )
            }
        }
    }
}
