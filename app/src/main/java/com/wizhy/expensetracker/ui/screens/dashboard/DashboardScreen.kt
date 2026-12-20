package com.wizhy.expensetracker.ui.screens.dashboard

import android.graphics.BitmapFactory
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.Backup
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Repeat
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wizhy.expensetracker.domain.calculator.BudgetHealthStatus
import com.wizhy.expensetracker.domain.model.MoneyCalculator
import com.wizhy.expensetracker.domain.model.TransactionType
import com.wizhy.expensetracker.ui.components.TransactionListRow
import com.wizhy.expensetracker.ui.components.WizhyEmptyState
import com.wizhy.expensetracker.ui.components.WizhyIconTile
import com.wizhy.expensetracker.ui.components.WizhyMonthPickerPill
import com.wizhy.expensetracker.ui.components.WizhySplitAmountText
import com.wizhy.expensetracker.ui.theme.WizhySpacing
import com.wizhy.expensetracker.ui.theme.WizhyTheme
import java.io.File
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.abs

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    uiState: DashboardUiState,
    onMonthSelected: (YearMonth) -> Unit,
    onTogglePeriodScope: () -> Unit,
    onQuickAddTransaction: (TransactionType) -> Unit,
    onTransactionClick: (Long) -> Unit,
    onViewAllTransactions: () -> Unit,
    onOpenReport: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenAccounts: () -> Unit,
    onOpenRecurring: () -> Unit,
    onOpenExportBackup: () -> Unit,
    onOpenAppLock: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = WizhyTheme.colors
    var showNotificationsSheet by remember { mutableStateOf(false) }

    val primaryCurrency = uiState.primaryCurrencyCode
    val totalBalance = uiState.netBalanceByCurrency[primaryCurrency] ?: 0L
    val periodIncome = uiState.periodIncomeByCurrency[primaryCurrency] ?: 0L
    val periodExpense = uiState.periodExpenseByCurrency[primaryCurrency] ?: 0L
    val dateFormatter = remember { DateTimeFormatter.ofPattern("EEEE, d MMMM, yyyy", Locale.getDefault()) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(colors.backgroundPrimary),
        contentPadding = PaddingValues(bottom = 100.dp),
    ) {
        // Curved Lavender-Purple Hero Gradient Header
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                colors.heroGradientStart,
                                colors.heroGradientMid,
                            ),
                        ),
                    ),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = WizhySpacing.lg)
                        .padding(top = WizhySpacing.md, bottom = 36.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    // Top bar: Avatar | Month Pill | Notification Bell
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        HomeAvatarButton(
                            displayName = uiState.userDisplayName,
                            avatarPath = uiState.avatarPath,
                            onClick = onOpenSettings,
                        )

                        WizhyMonthPickerPill(
                            selectedMonth = uiState.selectedMonth,
                            onMonthSelected = onMonthSelected,
                            containerColor = Color.White.copy(alpha = 0.22f),
                            contentColor = Color.White,
                            borderColor = Color.White.copy(alpha = 0.3f),
                        )

                        Box {
                            Surface(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .clickable { showNotificationsSheet = true },
                                shape = CircleShape,
                                color = Color.White.copy(alpha = 0.22f),
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.3f)),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Outlined.Notifications,
                                        contentDescription = "Alerts and quick menu",
                                        tint = Color.White,
                                        modifier = Modifier.size(22.dp),
                                    )
                                }
                            }
                            if (uiState.budgetAlerts.isNotEmpty()) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(top = 8.dp, end = 9.dp)
                                        .size(9.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFFFF4D4F)),
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(WizhySpacing.xl))

                    Text(
                        text = "Current Balance",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                        color = Color.White.copy(alpha = 0.88f),
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    WizhySplitAmountText(
                        formattedAmount = MoneyCalculator.format(totalBalance, primaryCurrency),
                        style = MaterialTheme.typography.displaySmall.copy(
                            fontSize = 38.sp,
                            fontWeight = FontWeight.Bold,
                            fontFeatureSettings = "tnum",
                        ),
                        primaryColor = Color.White,
                        decimalColor = Color.White.copy(alpha = 0.6f),
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    val deltaPrefix = if (uiState.weeklyDeltaMinor >= 0L) "+" else "-"
                    val deltaFormatted = MoneyCalculator.format(abs(uiState.weeklyDeltaMinor), primaryCurrency)
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = Color.White.copy(alpha = 0.22f),
                    ) {
                        Text(
                            text = "$deltaPrefix$deltaFormatted than last week",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.Medium,
                                fontFeatureSettings = "tnum",
                            ),
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                        )
                    }
                }
            }
        }

        // Overlapping Rounded Body Panel ("Your Money")
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .offset(y = (-22).dp),
                shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                color = colors.backgroundPrimary,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = WizhySpacing.lg)
                        .padding(top = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(WizhySpacing.lg),
                ) {
                    // Header: Your Money (i) | Details >
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                text = "Your Money",
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                color = colors.textPrimary,
                            )
                            Icon(
                                imageVector = Icons.Outlined.Info,
                                contentDescription = null,
                                tint = colors.textSecondary,
                                modifier = Modifier.size(18.dp),
                            )
                        }

                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .clickable(onClick = onViewAllTransactions),
                            shape = RoundedCornerShape(999.dp),
                            color = colors.surfaceCard,
                            border = BorderStroke(1.dp, colors.borderSubtle),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "Details",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = colors.textPrimary,
                                )
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                    contentDescription = null,
                                    tint = colors.textPrimary,
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                        }
                    }

                    // Side-by-side Income & Expenses Cards
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(WizhySpacing.md),
                    ) {
                        SummaryStatCard(
                            title = "Income",
                            amountText = MoneyCalculator.format(periodIncome, primaryCurrency),
                            icon = Icons.Rounded.Savings,
                            iconTint = colors.chartBlue,
                            iconBg = colors.incomeSoftBg,
                            onClick = { onQuickAddTransaction(TransactionType.INCOME) },
                            modifier = Modifier.weight(1f),
                        )
                        SummaryStatCard(
                            title = "Expenses",
                            amountText = MoneyCalculator.format(periodExpense, primaryCurrency),
                            icon = Icons.Rounded.AccountBalanceWallet,
                            iconTint = colors.expenseCoral,
                            iconBg = colors.expenseSoftBg,
                            onClick = { onQuickAddTransaction(TransactionType.EXPENSE) },
                            modifier = Modifier.weight(1f),
                        )
                    }

                    // Sleek Dark Insight Pill Bar
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(999.dp))
                            .clickable(onClick = onOpenReport),
                        shape = RoundedCornerShape(999.dp),
                        color = colors.darkBannerBg,
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 13.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    tint = Color(0xFFC4B5FD),
                                    modifier = Modifier.size(18.dp),
                                )
                                Text(
                                    text = "Your insight is ready",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Medium),
                                    color = Color.White,
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "View Report",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                    color = Color.White.copy(alpha = 0.92f),
                                )
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                    contentDescription = null,
                                    tint = Color.White.copy(alpha = 0.92f),
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    }

                    // Transactions Section Header
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Transactions",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = colors.textPrimary,
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            IconButton(
                                onClick = onOpenRecurring,
                                modifier = Modifier.size(36.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.PushPin,
                                    contentDescription = "Recurring schedules",
                                    tint = colors.textSecondary,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                            IconButton(
                                onClick = onViewAllTransactions,
                                modifier = Modifier.size(36.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Schedule,
                                    contentDescription = "All transactions",
                                    tint = colors.textSecondary,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                            Surface(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(999.dp))
                                    .clickable(onClick = onTogglePeriodScope),
                                shape = RoundedCornerShape(999.dp),
                                color = if (uiState.filterForSelectedPeriod) colors.accentSoftBg else colors.surfaceElevated,
                            ) {
                                Text(
                                    text = if (uiState.filterForSelectedPeriod) "For the Period" else "All Time",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = if (uiState.filterForSelectedPeriod) colors.accentPrimary else colors.textSecondary,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                )
                            }
                        }
                    }
                }
            }
        }

        // Grouped Transaction List
        if (uiState.groupedTransactions.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .padding(horizontal = WizhySpacing.lg)
                        .offset(y = (-8).dp),
                ) {
                    WizhyEmptyState(
                        icon = Icons.Outlined.ReceiptLong,
                        title = "No transactions yet",
                        description = "Tap the + button below to record your first expense or income.",
                        actionLabel = "Add Expense",
                        onAction = { onQuickAddTransaction(TransactionType.EXPENSE) },
                    )
                }
            }
        } else {
            uiState.groupedTransactions.forEach { group ->
                item(key = "header_${group.date}") {
                    val sign = if (group.netTotalMinor >= 0L) "" else "-"
                    val absTotal = MoneyCalculator.format(abs(group.netTotalMinor), primaryCurrency)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = WizhySpacing.lg, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = group.date.format(dateFormatter),
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                            color = colors.textSecondary,
                        )
                        Text(
                            text = "Total $sign$absTotal",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontWeight = FontWeight.SemiBold,
                                fontFeatureSettings = "tnum",
                            ),
                            color = colors.textPrimary,
                        )
                    }
                }
                items(group.transactions, key = { it.id }) { tx ->
                    Box(
                        modifier = Modifier
                            .padding(horizontal = WizhySpacing.lg, vertical = 4.dp),
                    ) {
                        TransactionListRow(
                            transaction = tx,
                            category = tx.categoryId?.let { uiState.categoriesById[it] },
                            account = uiState.accountsById[tx.accountId],
                            destinationAccount = tx.destinationAccountId?.let { uiState.accountsById[it] },
                            onClick = { onTransactionClick(tx.id) },
                        )
                    }
                }
            }
        }
    }

    if (showNotificationsSheet) {
        ModalBottomSheet(
            onDismissRequest = { showNotificationsSheet = false },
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
                    text = "Alerts & Quick Menu",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = colors.textPrimary,
                )

                if (uiState.budgetAlerts.isNotEmpty()) {
                    uiState.budgetAlerts.forEach { alert ->
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            color = colors.expenseSoftBg,
                        ) {
                            Row(
                                modifier = Modifier.padding(WizhySpacing.md),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(WizhySpacing.sm),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.WarningAmber,
                                    contentDescription = null,
                                    tint = colors.warningAmber,
                                )
                                Column {
                                    Text(
                                        text = "${alert.budget.name}: ${alert.percentageUsed}% used",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = colors.textPrimary,
                                    )
                                    Text(
                                        text = if (alert.status == BudgetHealthStatus.EXCEEDED) "Over budget for this period." else "Approaching your budget limit.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.textSecondary,
                                    )
                                }
                            }
                        }
                    }
                }

                QuickMenuRow(Icons.Outlined.Repeat, "Recurring Schedules", colors.accentPrimary) {
                    showNotificationsSheet = false
                    onOpenRecurring()
                }
                QuickMenuRow(Icons.Outlined.AccountBalance, "Accounts & Wallets", colors.chartBlue) {
                    showNotificationsSheet = false
                    onOpenAccounts()
                }
                QuickMenuRow(Icons.Outlined.Backup, "Export & Local Backup", colors.incomeMint) {
                    showNotificationsSheet = false
                    onOpenExportBackup()
                }
                QuickMenuRow(Icons.Outlined.Lock, "App Lock & Privacy", colors.warningAmber) {
                    showNotificationsSheet = false
                    onOpenAppLock()
                }
                QuickMenuRow(Icons.Outlined.Settings, "Settings", colors.textSecondary) {
                    showNotificationsSheet = false
                    onOpenSettings()
                }
            }
        }
    }
}

@Composable
private fun HomeAvatarButton(
    displayName: String,
    avatarPath: String?,
    onClick: () -> Unit,
) {
    val colors = WizhyTheme.colors
    val bitmap = remember(avatarPath) {
        avatarPath?.let { path ->
            val file = File(path)
            if (file.exists()) runCatching { BitmapFactory.decodeFile(file.absolutePath) }.getOrNull() else null
        }
    }
    val initials = remember(displayName) {
        displayName.trim()
            .split(" ")
            .filter { it.isNotEmpty() }
            .take(2)
            .joinToString("") { it.first().uppercaseChar().toString() }
            .ifEmpty { "W" }
    }

    Box(modifier = Modifier.clickable(onClick = onClick)) {
        Surface(
            modifier = Modifier.size(44.dp),
            shape = CircleShape,
            color = Color.White,
            border = BorderStroke(2.dp, Color.White.copy(alpha = 0.85f)),
        ) {
            if (bitmap != null) {
                Image(
                    bitmap = bitmap.asImageBitmap(),
                    contentDescription = "Profile",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(colors.accentSoftBg),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = initials,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = colors.accentPrimary,
                    )
                }
            }
        }
        Surface(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .size(18.dp),
            shape = CircleShape,
            color = colors.accentPrimary,
            border = BorderStroke(1.5.dp, Color.White),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Rounded.AccountBalanceWallet,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(10.dp),
                )
            }
        }
    }
}

@Composable
private fun SummaryStatCard(
    title: String,
    amountText: String,
    icon: ImageVector,
    iconTint: Color,
    iconBg: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = WizhyTheme.colors
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        color = colors.surfaceCard,
        border = BorderStroke(1.dp, colors.borderSubtle),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            WizhyIconTile(
                icon = icon,
                tint = iconTint,
                backgroundColor = iconBg,
                size = 42.dp,
                iconSize = 20.dp,
                cornerRadius = 14.dp,
            )
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textSecondary,
                    )
                    Icon(
                        imageVector = Icons.Outlined.Info,
                        contentDescription = null,
                        tint = colors.textSecondary.copy(alpha = 0.7f),
                        modifier = Modifier.size(14.dp),
                    )
                }
                Text(
                    text = amountText,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold,
                        fontFeatureSettings = "tnum",
                    ),
                    color = colors.textPrimary,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun QuickMenuRow(
    icon: ImageVector,
    label: String,
    tint: Color,
    onClick: () -> Unit,
) {
    val colors = WizhyTheme.colors
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = colors.backgroundPrimary,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                WizhyIconTile(
                    icon = icon,
                    tint = tint,
                    size = 38.dp,
                    iconSize = 18.dp,
                    cornerRadius = 12.dp,
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.textPrimary,
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = null,
                tint = colors.textSecondary,
            )
        }
    }
}
