package com.wizhy.expensetracker.ui.screens.add_edit

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Backspace
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Notes
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wizhy.expensetracker.data.local.entity.CategoryEntity
import com.wizhy.expensetracker.domain.model.AccountType
import com.wizhy.expensetracker.domain.model.CategoryType
import com.wizhy.expensetracker.domain.model.SupportedCurrencies
import com.wizhy.expensetracker.domain.model.TransactionType
import com.wizhy.expensetracker.ui.components.WizhyCircularBackButton
import com.wizhy.expensetracker.ui.components.WizhyErrorBanner
import com.wizhy.expensetracker.ui.components.WizhyIconTile
import com.wizhy.expensetracker.ui.components.WizhyIcons
import com.wizhy.expensetracker.ui.components.WizhyPrimaryButton
import com.wizhy.expensetracker.ui.components.WizhySegmentedPillToggle
import com.wizhy.expensetracker.ui.theme.WizhySpacing
import com.wizhy.expensetracker.ui.theme.WizhyTheme
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditTransactionScreen(
    uiState: AddEditTransactionUiState,
    onTypeChange: (TransactionType) -> Unit,
    onAmountChange: (String) -> Unit,
    onAccountSelect: (Long) -> Unit,
    onDestinationAccountSelect: (Long) -> Unit,
    onCategorySelect: (Long) -> Unit,
    onDescriptionChange: (String) -> Unit,
    onNotesChange: (String) -> Unit,
    onTagsChange: (String) -> Unit,
    onDateChange: (Long) -> Unit,
    onCreateQuickAccount: (String, AccountType, String) -> Unit,
    onCreateQuickCategory: (String) -> Unit,
    onSave: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = WizhyTheme.colors
    var showCategoryPicker by remember { mutableStateOf(false) }
    var showDetailsSheet by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }
    var showQuickAccountDialog by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.savedSuccessfully) {
        if (uiState.savedSuccessfully) onBack()
    }

    // Show Image 4 full-screen Select Category overlay when triggered
    if (showCategoryPicker) {
        val catType = if (uiState.type == TransactionType.INCOME) CategoryType.INCOME else CategoryType.EXPENSE
        SelectCategoryScreen(
            categories = uiState.categories.filter { it.type == catType },
            selectedCategoryId = uiState.selectedCategoryId,
            onSelectCategory = { id ->
                onCategorySelect(id)
                showCategoryPicker = false
            },
            onCreateCategory = onCreateQuickCategory,
            onBack = { showCategoryPicker = false },
        )
        return
    }

    val currencySymbol = remember(uiState.defaultCurrencyCode) {
        SupportedCurrencies.byCode(uiState.defaultCurrencyCode).symbol
    }
    val filteredCategories = remember(uiState.categories, uiState.type) {
        val catType = if (uiState.type == TransactionType.INCOME) CategoryType.INCOME else CategoryType.EXPENSE
        uiState.categories.filter { it.type == catType }
    }
    val selectedAccount = uiState.accounts.firstOrNull { it.id == uiState.selectedAccountId }
    val dateText = remember(uiState.dateEpochMs) {
        Instant.ofEpochMilli(uiState.dateEpochMs)
            .atZone(ZoneId.systemDefault())
            .toLocalDate()
            .format(DateTimeFormatter.ofPattern("d MMM", Locale.getDefault()))
    }

    val titleText = when {
        uiState.editingId != null -> "Edit Transaction"
        uiState.type == TransactionType.INCOME -> "Add Income"
        uiState.type == TransactionType.TRANSFER -> "Add Transfer"
        else -> "Add Expense"
    }
    val ctaText = when {
        uiState.editingId != null -> "Save Changes"
        uiState.type == TransactionType.INCOME -> "Add Income"
        uiState.type == TransactionType.TRANSFER -> "Save Transfer"
        else -> "Add Expense"
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colorStops = arrayOf(
                        0.0f to colors.heroGradientStart.copy(alpha = 0.72f),
                        0.28f to colors.heroGradientEnd.copy(alpha = 0.65f),
                        0.55f to colors.backgroundPrimary,
                        1.0f to colors.backgroundPrimary,
                    ),
                ),
            )
            .navigationBarsPadding(),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        // Upper section: Header + Toggle + Amount + Category Chips + Compact pills + CTA
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = WizhySpacing.lg, vertical = WizhySpacing.md),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(WizhySpacing.md),
            ) {
                // Header: <- Add Expense
                Box(modifier = Modifier.fillMaxWidth()) {
                    WizhyCircularBackButton(
                        onClick = onBack,
                        modifier = Modifier.align(Alignment.CenterStart),
                    )
                    Text(
                        text = titleText,
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = colors.textPrimary,
                        modifier = Modifier.align(Alignment.Center),
                    )
                }

                // Pill Segmented Toggle: Expenses | Income
                WizhySegmentedPillToggle(
                    options = listOf("Expenses", "Income"),
                    selectedIndex = if (uiState.type == TransactionType.INCOME) 1 else 0,
                    onSelect = { idx ->
                        onTypeChange(if (idx == 0) TransactionType.EXPENSE else TransactionType.INCOME)
                    },
                    trackColor = colors.surfaceCard.copy(alpha = 0.9f),
                    activeContainerColor = colors.accentPrimary,
                    activeContentColor = Color.White,
                    inactiveContentColor = colors.textPrimary,
                )

                if (uiState.errorMessage != null) {
                    WizhyErrorBanner(
                        message = uiState.errorMessage,
                        onDismiss = {},
                    )
                }
            }

            // Huge Centered Amount Display
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(vertical = WizhySpacing.sm),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "$currencySymbol${uiState.amountInput.ifEmpty { "0" }}",
                        style = MaterialTheme.typography.displayLarge.copy(
                            fontSize = 46.sp,
                            fontWeight = FontWeight.Bold,
                            fontFeatureSettings = "tnum",
                        ),
                        color = if (uiState.amountInput.isEmpty()) {
                            colors.textPrimary.copy(alpha = 0.35f)
                        } else {
                            colors.textPrimary
                        },
                        maxLines = 1,
                    )
                    Box(
                        modifier = Modifier
                            .padding(start = 2.dp)
                            .width(2.5.dp)
                            .height(44.dp)
                            .background(colors.textPrimary.copy(alpha = 0.7f)),
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Enter Amount",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary,
                )
            }

            // Category Chips + Compact Account/Date/Transfer/Note Row + CTA
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                // Horizontal Category Chips (Image 2)
                if (uiState.type != TransactionType.TRANSFER) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        filteredCategories.take(6).forEach { cat ->
                            val selected = cat.id == uiState.selectedCategoryId
                            val tint = Color(cat.colorHex)
                            Surface(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(999.dp))
                                    .clickable { onCategorySelect(cat.id) },
                                shape = RoundedCornerShape(999.dp),
                                color = if (selected) colors.accentSoftBg else colors.surfaceCard,
                                border = BorderStroke(
                                    width = if (selected) 1.5.dp else 1.dp,
                                    color = if (selected) colors.accentPrimary else colors.borderSubtle,
                                ),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Icon(
                                        imageVector = WizhyIcons.categoryIcon(cat.iconName),
                                        contentDescription = null,
                                        tint = tint,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Text(
                                        text = cat.name,
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                        ),
                                        color = colors.textPrimary,
                                        maxLines = 1,
                                    )
                                }
                            }
                        }

                        // "More" pill opens Image 4 Select Category Grid
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .clickable { showCategoryPicker = true },
                            shape = RoundedCornerShape(999.dp),
                            color = colors.surfaceCard,
                            border = BorderStroke(1.dp, colors.borderSubtle),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = "All categories",
                                    tint = colors.accentPrimary,
                                    modifier = Modifier.size(18.dp),
                                )
                                Text(
                                    text = "More",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                    color = colors.accentPrimary,
                                )
                            }
                        }
                    }
                }

                // Compact Pill Row for Transfer / Account / Date / Note (zero features lost!)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    CompactMetaPill(
                        icon = Icons.Outlined.AccountBalanceWallet,
                        label = selectedAccount?.name ?: "Add Account",
                        active = selectedAccount != null,
                        onClick = {
                            if (uiState.accounts.isEmpty()) showQuickAccountDialog = true else showDetailsSheet = true
                        },
                    )
                    CompactMetaPill(
                        icon = Icons.Outlined.CalendarToday,
                        label = dateText,
                        active = false,
                        onClick = { showDatePicker = true },
                    )
                    CompactMetaPill(
                        icon = Icons.Outlined.Notes,
                        label = uiState.description.ifBlank { "Note" }.take(12),
                        active = uiState.description.isNotBlank(),
                        onClick = { showDetailsSheet = true },
                    )
                    CompactMetaPill(
                        icon = Icons.Outlined.SwapHoriz,
                        label = "Transfer",
                        active = uiState.type == TransactionType.TRANSFER,
                        onClick = {
                            onTypeChange(
                                if (uiState.type == TransactionType.TRANSFER) TransactionType.EXPENSE else TransactionType.TRANSFER,
                            )
                        },
                    )
                }

                // Primary Purple Pill Button
                WizhyPrimaryButton(
                    text = if (uiState.isSaving) "Saving..." else ctaText,
                    enabled = !uiState.isSaving,
                    onClick = onSave,
                )
            }
        }

        // Custom Integrated Numeric Keypad (Image 2)
        NumericKeypad(
            onDigit = { digit ->
                val current = uiState.amountInput
                if (digit == "." && current.contains(".")) return@NumericKeypad
                if (current.contains(".") && current.substringAfter(".").length >= 2) return@NumericKeypad
                if (current.length >= 10) return@NumericKeypad
                val next = if (current == "0" && digit != ".") digit else current + digit
                onAmountChange(next)
            },
            onBackspace = {
                if (uiState.amountInput.isNotEmpty()) {
                    onAmountChange(uiState.amountInput.dropLast(1))
                }
            },
        )
    }

    // Account / Transfer / Notes / Tags Bottom Sheet
    if (showDetailsSheet) {
        ModalBottomSheet(
            onDismissRequest = { showDetailsSheet = false },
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
                    text = "Transaction Details",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = colors.textPrimary,
                )

                Text("Account", style = MaterialTheme.typography.labelLarge, color = colors.textSecondary)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    uiState.accounts.forEach { acc ->
                        FilterChip(
                            selected = acc.id == uiState.selectedAccountId,
                            onClick = { onAccountSelect(acc.id) },
                            label = { Text(acc.name) },
                        )
                    }
                    FilterChip(
                        selected = false,
                        onClick = { showQuickAccountDialog = true },
                        label = { Text("+ Account") },
                    )
                }

                if (uiState.type == TransactionType.TRANSFER) {
                    Text("To Account", style = MaterialTheme.typography.labelLarge, color = colors.textSecondary)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        uiState.accounts.forEach { acc ->
                            FilterChip(
                                selected = acc.id == uiState.selectedDestinationAccountId,
                                onClick = { onDestinationAccountSelect(acc.id) },
                                label = { Text(acc.name) },
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = uiState.description,
                    onValueChange = onDescriptionChange,
                    label = { Text("Description / Title") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = uiState.notes,
                    onValueChange = onNotesChange,
                    label = { Text("Notes (optional)") },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = uiState.tagsInput,
                    onValueChange = onTagsChange,
                    label = { Text("Tags (comma separated)") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth(),
                )

                WizhyPrimaryButton(text = "Done", onClick = { showDetailsSheet = false })
            }
        }
    }

    if (showDatePicker) {
        val dateState = rememberDatePickerState(initialSelectedDateMillis = uiState.dateEpochMs)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        dateState.selectedDateMillis?.let(onDateChange)
                        showDatePicker = false
                    },
                ) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Cancel") }
            },
        ) {
            DatePicker(state = dateState)
        }
    }

    if (showQuickAccountDialog) {
        var accName by remember { mutableStateOf("Cash Wallet") }
        var opening by remember { mutableStateOf("0") }
        AlertDialog(
            onDismissRequest = { showQuickAccountDialog = false },
            title = { Text("Quick Create Account") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = accName,
                        onValueChange = { accName = it },
                        label = { Text("Account Name") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                    )
                    OutlinedTextField(
                        value = opening,
                        onValueChange = { opening = it },
                        label = { Text("Opening Balance") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onCreateQuickAccount(accName.ifBlank { "Wallet" }, AccountType.CASH, opening)
                        showQuickAccountDialog = false
                    },
                ) { Text("Create") }
            },
            dismissButton = {
                TextButton(onClick = { showQuickAccountDialog = false }) { Text("Cancel") }
            },
        )
    }
}

@Composable
private fun CompactMetaPill(
    icon: ImageVector,
    label: String,
    active: Boolean,
    onClick: () -> Unit,
) {
    val colors = WizhyTheme.colors
    Surface(
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(999.dp),
        color = if (active) colors.accentSoftBg else colors.surfaceElevated,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (active) colors.accentPrimary else colors.textSecondary,
                modifier = Modifier.size(14.dp),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                color = if (active) colors.accentPrimary else colors.textSecondary,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun NumericKeypad(
    onDigit: (String) -> Unit,
    onBackspace: () -> Unit,
) {
    val colors = WizhyTheme.colors
    val rows = listOf(
        listOf("1" to "", "2" to "ABC", "3" to "DEF"),
        listOf("4" to "GHI", "5" to "JKL", "6" to "MNO"),
        listOf("7" to "PQRS", "8" to "TUV", "9" to "WXYZ"),
    )

    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = colors.surfaceElevated,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            rows.forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    row.forEach { (num, letters) ->
                        KeypadKey(
                            modifier = Modifier.weight(1f),
                            onClick = { onDigit(num) },
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = num,
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        fontWeight = FontWeight.Normal,
                                        fontSize = 22.sp,
                                    ),
                                    color = colors.textPrimary,
                                )
                                if (letters.isNotEmpty()) {
                                    Text(
                                        text = letters,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontSize = 9.sp,
                                            letterSpacing = 1.sp,
                                        ),
                                        color = colors.textSecondary,
                                    )
                                }
                            }
                        }
                    }
                }
            }
            // Bottom row: "." | "0" | Backspace
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                KeypadKey(
                    modifier = Modifier.weight(1f),
                    onClick = { onDigit(".") },
                ) {
                    Text(
                        text = ".",
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                        color = colors.textPrimary,
                    )
                }
                KeypadKey(
                    modifier = Modifier.weight(1f),
                    onClick = { onDigit("0") },
                ) {
                    Text(
                        text = "0",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Normal,
                            fontSize = 22.sp,
                        ),
                        color = colors.textPrimary,
                    )
                }
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(onClick = onBackspace),
                    shape = RoundedCornerShape(10.dp),
                    color = Color.Transparent,
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.Backspace,
                            contentDescription = "Backspace",
                            tint = colors.textPrimary,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun KeypadKey(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Surface(
        modifier = modifier
            .height(52.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(10.dp),
        color = WizhyTheme.colors.surfaceCard,
        shadowElevation = 0.5.dp,
    ) {
        Box(contentAlignment = Alignment.Center) {
            content()
        }
    }
}

/**
 * Image 4 — Select Category full-screen 4-column icon grid with search pill and "+ Add" tile.
 */
@Composable
fun SelectCategoryScreen(
    categories: List<CategoryEntity>,
    selectedCategoryId: Long?,
    onSelectCategory: (Long) -> Unit,
    onCreateCategory: (String) -> Unit,
    onBack: () -> Unit,
) {
    val colors = WizhyTheme.colors
    var searchQuery by remember { mutableStateOf("") }
    var showAddDialog by remember { mutableStateOf(false) }

    val filtered = remember(categories, searchQuery) {
        if (searchQuery.isBlank()) categories
        else categories.filter { it.name.contains(searchQuery.trim(), ignoreCase = true) }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colorStops = arrayOf(
                        0.0f to colors.heroGradientStart.copy(alpha = 0.72f),
                        0.28f to colors.heroGradientEnd.copy(alpha = 0.55f),
                        0.6f to colors.backgroundPrimary,
                        1.0f to colors.backgroundPrimary,
                    ),
                ),
            )
            .padding(horizontal = WizhySpacing.lg, vertical = WizhySpacing.md),
        verticalArrangement = Arrangement.spacedBy(WizhySpacing.lg),
    ) {
        // Header: <- Select Category
        Box(modifier = Modifier.fillMaxWidth()) {
            WizhyCircularBackButton(
                onClick = onBack,
                modifier = Modifier.align(Alignment.CenterStart),
            )
            Text(
                text = "Select Category",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = colors.textPrimary,
                modifier = Modifier.align(Alignment.Center),
            )
        }

        // White Pill Search Bar
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Search for Categories", color = colors.textSecondary) },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Outlined.Search,
                    contentDescription = null,
                    tint = colors.textSecondary,
                )
            },
            singleLine = true,
            shape = RoundedCornerShape(999.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = colors.surfaceCard,
                unfocusedContainerColor = colors.surfaceCard,
                focusedBorderColor = colors.accentPrimary,
                unfocusedBorderColor = Color.Transparent,
            ),
            modifier = Modifier.fillMaxWidth(),
        )

        // 4-Column Grid starting with "+ Add"
        LazyVerticalGrid(
            columns = GridCells.Fixed(4),
            verticalArrangement = Arrangement.spacedBy(WizhySpacing.lg),
            horizontalArrangement = Arrangement.spacedBy(WizhySpacing.sm),
            contentPadding = PaddingValues(bottom = WizhySpacing.xxl),
            modifier = Modifier.weight(1f),
        ) {
            item(key = "add_custom") {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.clickable { showAddDialog = true },
                ) {
                    Surface(
                        modifier = Modifier.size(64.dp),
                        shape = RoundedCornerShape(18.dp),
                        color = colors.surfaceCard,
                        border = BorderStroke(1.dp, colors.borderSubtle),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = "Add category",
                                tint = colors.accentPrimary,
                                modifier = Modifier.size(28.dp),
                            )
                        }
                    }
                    Text(
                        text = "Add",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                        color = colors.textPrimary,
                        maxLines = 1,
                        textAlign = TextAlign.Center,
                    )
                }
            }

            items(filtered, key = { it.id }) { cat ->
                val selected = cat.id == selectedCategoryId
                val tint = Color(cat.colorHex)
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.clickable { onSelectCategory(cat.id) },
                ) {
                    Surface(
                        modifier = Modifier.size(64.dp),
                        shape = RoundedCornerShape(18.dp),
                        color = colors.surfaceCard,
                        border = BorderStroke(
                            width = if (selected) 2.dp else 1.dp,
                            color = if (selected) colors.accentPrimary else colors.borderSubtle,
                        ),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            WizhyIconTile(
                                icon = WizhyIcons.categoryIcon(cat.iconName),
                                tint = tint,
                                backgroundColor = Color.Transparent,
                                size = 44.dp,
                                iconSize = 28.dp,
                                cornerRadius = 12.dp,
                            )
                        }
                    }
                    Text(
                        text = cat.name,
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        ),
                        color = colors.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
    }

    if (showAddDialog) {
        var newName by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("New Category") },
            text = {
                OutlinedTextField(
                    value = newName,
                    onValueChange = { newName = it },
                    label = { Text("Category Name") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (newName.isNotBlank()) {
                            onCreateCategory(newName.trim())
                        }
                        showAddDialog = false
                    },
                ) { Text("Add") }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) { Text("Cancel") }
            },
        )
    }
}
