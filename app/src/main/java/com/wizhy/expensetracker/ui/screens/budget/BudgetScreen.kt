package com.wizhy.expensetracker.ui.screens.budget

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.Savings
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.NorthEast
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wizhy.expensetracker.data.local.entity.CategoryEntity
import com.wizhy.expensetracker.domain.calculator.BudgetHealthStatus
import com.wizhy.expensetracker.domain.calculator.BudgetProgress
import com.wizhy.expensetracker.domain.calculator.GoalProgress
import com.wizhy.expensetracker.domain.calculator.GoalScheduleStatus
import com.wizhy.expensetracker.domain.model.BudgetPeriodType
import com.wizhy.expensetracker.domain.model.MoneyCalculator
import com.wizhy.expensetracker.ui.components.WizhyCircularBackButton
import com.wizhy.expensetracker.ui.components.WizhyEmptyState
import com.wizhy.expensetracker.ui.components.WizhyErrorBanner
import com.wizhy.expensetracker.ui.components.WizhyIconTile
import com.wizhy.expensetracker.ui.components.WizhyIcons
import com.wizhy.expensetracker.ui.components.WizhyPrimaryButton
import com.wizhy.expensetracker.ui.theme.WizhySpacing
import com.wizhy.expensetracker.ui.theme.WizhyTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BudgetScreen(
    uiState: BudgetUiState,
    onBack: () -> Unit,
    onOpenRecurring: () -> Unit,
    onCreateGoal: (String, String, String, String, String, Long, Long?) -> Unit,
    onAddGoalContribution: (Long, String, String) -> Unit,
    onDeleteGoal: (Long) -> Unit,
    onCreateBudget: (String, Long?, BudgetPeriodType, String, String, Long, Long?, String) -> Unit,
    onDeleteBudget: (Long) -> Unit,
    onDismissError: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = WizhyTheme.colors
    var showCreateChooser by remember { mutableStateOf(false) }
    var showCreateGoalDialog by remember { mutableStateOf(false) }
    var showCreateBudgetDialog by remember { mutableStateOf(false) }
    var contributeTarget by remember { mutableStateOf<GoalProgress?>(null) }
    var showAllGoals by remember { mutableStateOf(false) }

    val ringPalette = listOf(
        Color(0xFFEF4444),
        Color(0xFF8B5CF6),
        Color(0xFF2E90FA),
        Color(0xFF10B981),
        Color(0xFFF97316),
    )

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
        // Top Header: <- My Plan | (+) black circle | (↗) circle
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
                        text = "My Plan",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = colors.textPrimary,
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Surface(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .clickable { showCreateChooser = true },
                        shape = CircleShape,
                        color = colors.textPrimary,
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = "Add Goal or Budget",
                                tint = colors.surfaceCard,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                    }
                    Surface(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .clickable(onClick = onOpenRecurring),
                        shape = CircleShape,
                        color = colors.surfaceCard,
                        border = BorderStroke(1.dp, colors.borderSubtle),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.NorthEast,
                                contentDescription = "Recurring schedules",
                                tint = colors.textPrimary,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }
            }
        }

        if (uiState.errorMessage != null) {
            item {
                WizhyErrorBanner(message = uiState.errorMessage, onDismiss = onDismissError)
            }
        }

        // Goals Section
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Goals",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = colors.textPrimary,
                )
                if (uiState.goals.size > 1) {
                    Text(
                        text = if (showAllGoals) "Show Less" else "View All",
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.textSecondary,
                        modifier = Modifier.clickable { showAllGoals = !showAllGoals },
                    )
                }
            }
        }

        if (uiState.goals.isEmpty()) {
            item {
                WizhyEmptyState(
                    icon = Icons.Outlined.Savings,
                    title = "No Savings Goals Yet",
                    description = "Set a target like a home, car, or emergency fund and track your progress.",
                    actionLabel = "Create First Goal",
                    onAction = { showCreateGoalDialog = true },
                )
            }
        } else {
            val displayedGoals = if (showAllGoals) uiState.goals else uiState.goals.take(1)
            itemsIndexed(displayedGoals, key = { _, g -> "goal_${g.goal.id}" }) { _, goalProgress ->
                FeaturedGoalCard(
                    progress = goalProgress,
                    onViewAll = { showAllGoals = !showAllGoals },
                    onAddFunds = { contributeTarget = goalProgress },
                    onDelete = { onDeleteGoal(goalProgress.goal.id) },
                )
            }
        }

        // Budgets Section
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Budgets",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = colors.textPrimary,
                )
                Text(
                    text = "+ Add",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = colors.accentPrimary,
                    modifier = Modifier.clickable { showCreateBudgetDialog = true },
                )
            }
        }

        if (uiState.activeBudgets.isEmpty()) {
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .clickable { showCreateBudgetDialog = true },
                    shape = RoundedCornerShape(20.dp),
                    color = colors.surfaceCard,
                    border = BorderStroke(1.dp, colors.borderSubtle),
                ) {
                    Row(
                        modifier = Modifier.padding(WizhySpacing.lg),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        WizhyIconTile(
                            icon = Icons.Rounded.Add,
                            tint = colors.accentPrimary,
                            size = 44.dp,
                            cornerRadius = 14.dp,
                        )
                        Column {
                            Text(
                                text = "Add a Budget",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = colors.textPrimary,
                            )
                            Text(
                                text = "Track monthly or category spending limits",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textSecondary,
                            )
                        }
                    }
                }
            }
        } else {
            itemsIndexed(uiState.activeBudgets, key = { _, b -> "budget_${b.budget.id}" }) { idx, bp ->
                val ringColor = ringPalette[idx % ringPalette.size]
                PlanBudgetRowCard(
                    progress = bp,
                    ringColor = ringColor,
                    onDelete = { onDeleteBudget(bp.budget.id) },
                )
            }
        }
    }

    if (showCreateChooser) {
        ModalBottomSheet(
            onDismissRequest = { showCreateChooser = false },
            containerColor = colors.surfaceCard,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = WizhySpacing.xl)
                    .padding(bottom = WizhySpacing.xxl),
                verticalArrangement = Arrangement.spacedBy(WizhySpacing.md),
            ) {
                Text(
                    text = "Add to My Plan",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = colors.textPrimary,
                )
                WizhyPrimaryButton(
                    text = "New Savings Goal",
                    onClick = {
                        showCreateChooser = false
                        showCreateGoalDialog = true
                    },
                )
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .clickable {
                            showCreateChooser = false
                            showCreateBudgetDialog = true
                        },
                    shape = RoundedCornerShape(999.dp),
                    color = colors.accentSoftBg,
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "New Budget",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                            color = colors.accentPrimary,
                        )
                    }
                }
            }
        }
    }

    if (showCreateGoalDialog) {
        CreateGoalDialog(
            currencyCode = uiState.primaryCurrencyCode,
            onDismiss = { showCreateGoalDialog = false },
            onCreate = { name, target, saved, iconName, colorHex ->
                onCreateGoal(name, target, saved, uiState.primaryCurrencyCode, iconName, colorHex, null)
                showCreateGoalDialog = false
            },
        )
    }

    if (showCreateBudgetDialog) {
        CreateBudgetDialog(
            currencyCode = uiState.primaryCurrencyCode,
            categories = uiState.expenseCategories,
            onDismiss = { showCreateBudgetDialog = false },
            onCreate = { name, catId, periodType, amount ->
                onCreateBudget(
                    name,
                    catId,
                    periodType,
                    amount,
                    uiState.primaryCurrencyCode,
                    System.currentTimeMillis(),
                    null,
                    "50,75,90,100",
                )
                showCreateBudgetDialog = false
            },
        )
    }

    contributeTarget?.let { targetGoal ->
        var addAmount by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { contributeTarget = null },
            title = { Text("Add Funds to ${targetGoal.goal.name}") },
            text = {
                OutlinedTextField(
                    value = addAmount,
                    onValueChange = { addAmount = it },
                    label = { Text("Amount (${targetGoal.goal.currencyCode})") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onAddGoalContribution(targetGoal.goal.id, addAmount, targetGoal.goal.currencyCode)
                        contributeTarget = null
                    },
                ) { Text("Add") }
            },
            dismissButton = {
                TextButton(onClick = { contributeTarget = null }) { Text("Cancel") }
            },
        )
    }
}

@Composable
private fun FeaturedGoalCard(
    progress: GoalProgress,
    onViewAll: () -> Unit,
    onAddFunds: () -> Unit,
    onDelete: () -> Unit,
) {
    val colors = WizhyTheme.colors
    val goal = progress.goal
    val accentColor = Color(goal.colorHex)
    var menuExpanded by remember { mutableStateOf(false) }

    val stripColor = when (progress.status) {
        GoalScheduleStatus.BEHIND -> Color(0xFFFF6B4A)
        GoalScheduleStatus.COMPLETED -> colors.incomeMint
        GoalScheduleStatus.ON_TRACK -> colors.accentPrimary
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onAddFunds),
        shape = RoundedCornerShape(22.dp),
        color = colors.surfaceCard,
        border = BorderStroke(1.dp, colors.borderSubtle),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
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
                            icon = WizhyIcons.goalIcon(goal.iconName),
                            tint = accentColor,
                            size = 44.dp,
                            iconSize = 22.dp,
                            cornerRadius = 14.dp,
                        )
                        Column {
                            Text(
                                text = goal.name,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = colors.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "Tap to add funds",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textSecondary,
                                modifier = Modifier.clickable(onClick = onViewAll),
                            )
                        }
                    }

                    Box {
                        IconButton(onClick = { menuExpanded = true }) {
                            Icon(
                                imageVector = Icons.Outlined.MoreVert,
                                contentDescription = "Goal options",
                                tint = colors.textSecondary,
                            )
                        }
                        DropdownMenu(
                            expanded = menuExpanded,
                            onDismissRequest = { menuExpanded = false },
                        ) {
                            DropdownMenuItem(
                                text = { Text("Add Funds") },
                                onClick = {
                                    menuExpanded = false
                                    onAddFunds()
                                },
                            )
                            DropdownMenuItem(
                                text = { Text("Delete Goal", color = colors.expenseCoral) },
                                onClick = {
                                    menuExpanded = false
                                    onDelete()
                                },
                            )
                        }
                    }
                }

                // Saved amount Out of Target
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = MoneyCalculator.format(goal.savedAmountMinor, goal.currencyCode),
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontFeatureSettings = "tnum",
                        ),
                        color = colors.textPrimary,
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Out of ${MoneyCalculator.format(goal.targetAmountMinor, goal.currencyCode)}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textSecondary,
                        modifier = Modifier.padding(bottom = 2.dp),
                    )
                }

                // Custom Striped Progress Bar with Knob
                StripedProgressBar(
                    fraction = progress.progressFraction,
                    fillColor = accentColor,
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = "Your Progress",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textSecondary,
                    )
                    Text(
                        text = "${MoneyCalculator.format(progress.remainingMinor, goal.currencyCode)} Left",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontFeatureSettings = "tnum",
                        ),
                        color = colors.textPrimary,
                    )
                }
            }

            // Bottom attached status strip
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = stripColor,
                shape = RoundedCornerShape(bottomStart = 22.dp, bottomEnd = 22.dp),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Info,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = progress.scheduleMessage,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Medium),
                        color = Color.White,
                    )
                }
            }
        }
    }
}

@Composable
private fun StripedProgressBar(
    fraction: Float,
    fillColor: Color,
) {
    val clamped = fraction.coerceIn(0f, 1f)
    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(18.dp),
    ) {
        val barHeight = 10.dp.toPx()
        val y = (size.height - barHeight) / 2f
        val corner = CornerRadius(barHeight / 2f, barHeight / 2f)

        // Background track
        drawRoundRect(
            color = fillColor.copy(alpha = 0.14f),
            topLeft = Offset(0f, y),
            size = Size(size.width, barHeight),
            cornerRadius = corner,
        )

        // Hatched zone right ahead of current progress
        val fillW = size.width * clamped
        val hatchEnd = (fillW + size.width * 0.16f).coerceAtMost(size.width)
        var hx = fillW + 4f
        while (hx < hatchEnd - 4f) {
            drawLine(
                color = fillColor.copy(alpha = 0.42f),
                start = Offset(hx, y + barHeight - 2f),
                end = Offset(hx + 6f, y + 2f),
                strokeWidth = 2.dp.toPx(),
            )
            hx += 9f
        }

        // Filled bar
        if (fillW > 2f) {
            drawRoundRect(
                color = fillColor,
                topLeft = Offset(0f, y),
                size = Size(fillW, barHeight),
                cornerRadius = corner,
            )
        }

        // Progress knob
        val knobX = fillW.coerceIn(8.dp.toPx(), size.width - 8.dp.toPx())
        val knobY = size.height / 2f
        drawCircle(color = Color.White, radius = 8.dp.toPx(), center = Offset(knobX, knobY))
        drawCircle(color = fillColor, radius = 5.5.dp.toPx(), center = Offset(knobX, knobY))
    }
}

@Composable
private fun PlanBudgetRowCard(
    progress: BudgetProgress,
    ringColor: Color,
    onDelete: () -> Unit,
) {
    val colors = WizhyTheme.colors
    val effectiveRingColor = if (progress.status == BudgetHealthStatus.EXCEEDED) colors.expenseCoral else ringColor

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = colors.surfaceCard,
        border = BorderStroke(1.dp, colors.borderSubtle),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                WizhyIconTile(
                    icon = WizhyIcons.categoryIcon(progress.categoryName),
                    tint = effectiveRingColor,
                    size = 44.dp,
                    iconSize = 22.dp,
                    cornerRadius = 14.dp,
                )
                Column {
                    Text(
                        text = progress.budget.name,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = colors.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "${MoneyCalculator.format(progress.spentMinor, progress.budget.currencyCode)} of ${MoneyCalculator.format(progress.budget.amountMinor, progress.budget.currencyCode)}",
                        style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                        color = colors.textSecondary,
                        maxLines = 1,
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                CircularPercentRing(
                    percent = progress.percentageUsed.coerceIn(0, 100),
                    ringColor = effectiveRingColor,
                )
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(32.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.DeleteOutline,
                        contentDescription = "Delete budget",
                        tint = colors.textSecondary.copy(alpha = 0.65f),
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun CircularPercentRing(
    percent: Int,
    ringColor: Color,
) {
    Box(
        modifier = Modifier.size(46.dp),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val stroke = 4.dp.toPx()
            drawArc(
                color = ringColor.copy(alpha = 0.16f),
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                style = Stroke(width = stroke),
            )
            drawArc(
                color = ringColor,
                startAngle = -90f,
                sweepAngle = (percent / 100f) * 360f,
                useCenter = false,
                style = Stroke(width = stroke, cap = StrokeCap.Round),
            )
        }
        Text(
            text = "$percent%",
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                fontFeatureSettings = "tnum",
            ),
            color = ringColor,
        )
    }
}

@Composable
private fun CreateGoalDialog(
    currencyCode: String,
    onDismiss: () -> Unit,
    onCreate: (String, String, String, String, Long) -> Unit,
) {
    var name by remember { mutableStateOf("") }
    var target by remember { mutableStateOf("") }
    var saved by remember { mutableStateOf("0") }
    var selectedIcon by remember { mutableStateOf(WizhyIcons.goalIconOptions.first()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("New Savings Goal") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Goal Name") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                )
                OutlinedTextField(
                    value = target,
                    onValueChange = { target = it },
                    label = { Text("Target Amount ($currencyCode)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                )
                OutlinedTextField(
                    value = saved,
                    onValueChange = { saved = it },
                    label = { Text("Already Saved ($currencyCode)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    WizhyIcons.goalIconOptions.forEach { opt ->
                        val active = opt.first == selectedIcon.first
                        Surface(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { selectedIcon = opt },
                            shape = RoundedCornerShape(12.dp),
                            color = if (active) opt.second.copy(alpha = 0.2f) else Color.Transparent,
                            border = BorderStroke(
                                width = if (active) 1.5.dp else 1.dp,
                                color = if (active) opt.second else WizhyTheme.colors.borderSubtle,
                            ),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = WizhyIcons.goalIcon(opt.first),
                                    contentDescription = opt.first,
                                    tint = opt.second,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onCreate(
                        name.ifBlank { "My Goal" },
                        target,
                        saved,
                        selectedIcon.first,
                        selectedIcon.second.toArgb().toLong(),
                    )
                },
            ) { Text("Create") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
    )
}

@Composable
private fun CreateBudgetDialog(
    currencyCode: String,
    categories: List<CategoryEntity>,
    onDismiss: () -> Unit,
    onCreate: (String, Long?, BudgetPeriodType, String) -> Unit,
) {
    var name by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    var period by remember { mutableStateOf(BudgetPeriodType.MONTHLY) }
    var selectedCategoryId by remember { mutableStateOf<Long?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("New Budget") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Budget Name") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                )
                OutlinedTextField(
                    value = amount,
                    onValueChange = { amount = it },
                    label = { Text("Limit ($currencyCode)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    BudgetPeriodType.entries.forEach { p ->
                        FilterChip(
                            selected = period == p,
                            onClick = { period = p },
                            label = { Text(p.name.lowercase().replaceFirstChar { it.uppercase() }) },
                        )
                    }
                }
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    FilterChip(
                        selected = selectedCategoryId == null,
                        onClick = { selectedCategoryId = null },
                        label = { Text("Overall") },
                    )
                    categories.forEach { cat ->
                        FilterChip(
                            selected = selectedCategoryId == cat.id,
                            onClick = { selectedCategoryId = cat.id },
                            label = { Text(cat.name) },
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onCreate(
                        name.ifBlank { "Monthly Budget" },
                        selectedCategoryId,
                        period,
                        amount,
                    )
                },
            ) { Text("Create") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
    )
}
