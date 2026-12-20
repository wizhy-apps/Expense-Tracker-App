package com.wizhy.expensetracker.ui.screens.onboarding

import androidx.annotation.DrawableRes
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.CreditCard
import androidx.compose.material.icons.outlined.Fingerprint
import androidx.compose.material.icons.outlined.Insights
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.PhoneAndroid
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material.icons.outlined.TrackChanges
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wizhy.expensetracker.AppContainer
import com.wizhy.expensetracker.R
import com.wizhy.expensetracker.domain.model.AccountType
import com.wizhy.expensetracker.domain.model.CurrencyInfo
import com.wizhy.expensetracker.domain.model.MoneyCalculator
import com.wizhy.expensetracker.domain.model.SupportedCurrencies
import com.wizhy.expensetracker.ui.components.WizhyCard
import com.wizhy.expensetracker.ui.components.WizhyPrimaryButton
import com.wizhy.expensetracker.ui.theme.WizhySpacing
import com.wizhy.expensetracker.ui.theme.WizhyTheme
import kotlinx.coroutines.launch

@Composable
fun OnboardingScreen(
    container: AppContainer,
    onCompleted: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = WizhyTheme.colors
    val scope = rememberCoroutineScope()
    val appName = stringResource(R.string.app_name)

    var step by remember { mutableIntStateOf(0) }
    var selectedCurrency by remember { mutableStateOf("INR") }
    var accountName by remember { mutableStateOf("Cash Wallet") }
    var accountType by remember { mutableStateOf(AccountType.CASH) }
    var openingBalance by remember { mutableStateOf("0") }
    var pinInput by remember { mutableStateOf("") }
    var enableBiometric by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    Surface(
        modifier = modifier.fillMaxSize(),
        color = colors.backgroundPrimary,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colorStops = arrayOf(
                            0.0f to colors.heroGradientStart.copy(alpha = 0.25f),
                            0.32f to colors.heroGradientEnd.copy(alpha = 0.35f),
                            0.65f to colors.backgroundPrimary,
                            1.0f to colors.backgroundPrimary,
                        ),
                    ),
                )
                .padding(horizontal = WizhySpacing.xl, vertical = WizhySpacing.lg),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            // Top bar with progress segments and Skip
            Column(verticalArrangement = Arrangement.spacedBy(WizhySpacing.sm)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Step ${step + 1} of 4",
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.accentPrimary,
                    )
                    TextButton(
                        onClick = {
                            scope.launch {
                                container.preferencesRepository.setDefaultCurrency(selectedCurrency)
                                container.preferencesRepository.setOnboardingCompleted(true)
                                onCompleted()
                            }
                        },
                        modifier = Modifier.defaultMinSize(minHeight = WizhySpacing.minTouchTarget),
                    ) {
                        Text("Skip", color = colors.textSecondary)
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    repeat(4) { index ->
                        val barColor by animateColorAsState(
                            targetValue = if (index <= step) colors.accentPrimary else colors.borderSubtle,
                            label = "stepBarColor",
                        )
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(4.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(barColor),
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(WizhySpacing.md))

            // Scrollable main content
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(WizhySpacing.lg),
            ) {
                when (step) {
                    0 -> WelcomeStep(appName = appName)
                    1 -> CurrencyStep(
                        selectedCurrency = selectedCurrency,
                        onSelectCurrency = { selectedCurrency = it },
                    )
                    2 -> AccountSetupStep(
                        selectedCurrency = selectedCurrency,
                        accountName = accountName,
                        onAccountNameChange = { accountName = it },
                        accountType = accountType,
                        onAccountTypeChange = { accountType = it },
                        openingBalance = openingBalance,
                        onOpeningBalanceChange = { openingBalance = it },
                    )
                    3 -> AppLockStep(
                        pinInput = pinInput,
                        onPinChange = {
                            if (it.length <= 6 && it.all(Char::isDigit)) {
                                pinInput = it
                                errorMessage = null
                            }
                        },
                        enableBiometric = enableBiometric,
                        onBiometricChange = { enableBiometric = it },
                    )
                }

                if (errorMessage != null) {
                    Text(
                        text = errorMessage!!,
                        color = colors.expenseCoral,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }

                Spacer(modifier = Modifier.height(WizhySpacing.sm))
            }

            // Bottom action buttons
            Column(
                modifier = Modifier.padding(top = WizhySpacing.sm),
                verticalArrangement = Arrangement.spacedBy(WizhySpacing.sm),
            ) {
                if (step < 3) {
                    WizhyPrimaryButton(
                        text = "Continue",
                        onClick = { step++ },
                    )
                } else {
                    WizhyPrimaryButton(
                        text = "Finish Setup",
                        onClick = {
                            scope.launch {
                                if (pinInput.isNotEmpty() && pinInput.length < 4) {
                                    errorMessage = "PIN must be at least 4 digits, or leave empty to skip."
                                    return@launch
                                }
                                container.preferencesRepository.setDefaultCurrency(selectedCurrency)
                                if (accountName.isNotBlank()) {
                                    val openingMinor = MoneyCalculator.parseToMinorUnits(
                                        openingBalance.ifBlank { "0" },
                                        selectedCurrency,
                                        allowZero = true,
                                        allowNegative = accountType == AccountType.CREDIT_CARD,
                                    ) ?: 0L
                                    container.accountRepository.createAccount(
                                        name = accountName.trim(),
                                        type = accountType,
                                        currencyCode = selectedCurrency,
                                        openingBalanceMinor = openingMinor,
                                    )
                                }
                                if (pinInput.length >= 4) {
                                    container.preferencesRepository.setPinLock(pinInput, enableBiometric)
                                }
                                container.preferencesRepository.setOnboardingCompleted(true)
                                onCompleted()
                            }
                        },
                    )
                }
                if (step > 0) {
                    OutlinedButton(
                        onClick = { step-- },
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = WizhySpacing.minTouchTarget),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, colors.borderSubtle),
                    ) {
                        Text("Back", color = colors.textPrimary)
                    }
                }
            }
        }
    }
}

@Composable
private fun WelcomeStep(appName: String) {
    val colors = WizhyTheme.colors

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(WizhySpacing.lg),
    ) {
        Spacer(modifier = Modifier.height(WizhySpacing.xs))

        OnboardingIllustrationCard(
            drawableRes = R.drawable.onboarding_welcome,
            contentDescription = "Digital wallet illustration",
            sizeDp = 176,
        )

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(WizhySpacing.sm),
        ) {
            Text(
                text = "Welcome to $appName",
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                color = colors.textPrimary,
                textAlign = TextAlign.Center,
            )
            Text(
                text = "A clean, fast, and private way to track every expense, income, and budget in one place.",
                style = MaterialTheme.typography.bodyLarge,
                color = colors.textSecondary,
                textAlign = TextAlign.Center,
            )
        }

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(WizhySpacing.sm),
        ) {
            FeatureHighlightCard(
                icon = Icons.Outlined.VerifiedUser,
                iconTint = colors.incomeMint,
                title = "100% Offline-First Privacy",
                description = "No account, no cloud sync, no SMS reading, and zero ads. Your data stays on your phone.",
            )
            FeatureHighlightCard(
                icon = Icons.Outlined.TrackChanges,
                iconTint = colors.accentPrimary,
                title = "Smart Budgets & Alerts",
                description = "Set monthly, weekly, or category limits and catch overspending before it happens.",
            )
            FeatureHighlightCard(
                icon = Icons.Outlined.Insights,
                iconTint = colors.transferCyan,
                title = "Clear Financial Insights",
                description = "Understand spending habits with visual breakdowns and multi-account balances.",
            )
        }
    }
}

@Composable
private fun CurrencyStep(
    selectedCurrency: String,
    onSelectCurrency: (String) -> Unit,
) {
    val colors = WizhyTheme.colors

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(WizhySpacing.md),
    ) {
        OnboardingIllustrationCard(
            drawableRes = R.drawable.onboarding_currency,
            contentDescription = "Global currencies illustration",
            sizeDp = 120,
        )

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(WizhySpacing.xs),
        ) {
            Text(
                text = "Choose Default Currency",
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                color = colors.textPrimary,
                textAlign = TextAlign.Center,
            )
            Text(
                text = "You can change this anytime in Settings. Existing transactions keep their recorded currency.",
                style = MaterialTheme.typography.bodyMedium,
                color = colors.textSecondary,
                textAlign = TextAlign.Center,
            )
        }

        Spacer(modifier = Modifier.height(WizhySpacing.xs))

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(WizhySpacing.sm),
        ) {
            SupportedCurrencies.all.forEach { info ->
                CurrencyOptionCard(
                    currency = info,
                    selected = selectedCurrency == info.code,
                    onClick = { onSelectCurrency(info.code) },
                )
            }
        }
    }
}

@Composable
private fun CurrencyOptionCard(
    currency: CurrencyInfo,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val colors = WizhyTheme.colors
    val containerColor = if (selected) {
        colors.accentPrimary.copy(alpha = 0.14f)
    } else {
        colors.surfaceCard
    }
    val borderColor = if (selected) {
        colors.accentPrimary
    } else {
        colors.borderSubtle
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 64.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = containerColor,
        border = BorderStroke(if (selected) 1.5.dp else 1.dp, borderColor),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = WizhySpacing.lg, vertical = WizhySpacing.md),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(WizhySpacing.md),
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(
                            if (selected) colors.accentPrimary else colors.surfaceElevated,
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = currency.symbol,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = if (currency.symbol.length > 2) 12.sp else 18.sp,
                        ),
                        color = if (selected) Color.White else colors.textPrimary,
                        maxLines = 1,
                    )
                }
                Column {
                    Text(
                        text = currency.code,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = colors.textPrimary,
                    )
                    Text(
                        text = currency.displayName,
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textSecondary,
                    )
                }
            }
            Icon(
                imageVector = if (selected) Icons.Rounded.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
                contentDescription = if (selected) "Selected" else null,
                tint = if (selected) colors.accentPrimary else colors.textSecondary.copy(alpha = 0.5f),
                modifier = Modifier.size(24.dp),
            )
        }
    }
}

@Composable
private fun AccountSetupStep(
    selectedCurrency: String,
    accountName: String,
    onAccountNameChange: (String) -> Unit,
    accountType: AccountType,
    onAccountTypeChange: (AccountType) -> Unit,
    openingBalance: String,
    onOpeningBalanceChange: (String) -> Unit,
) {
    val colors = WizhyTheme.colors
    val previewMinor = remember(openingBalance, selectedCurrency, accountType) {
        MoneyCalculator.parseToMinorUnits(
            openingBalance.ifBlank { "0" },
            selectedCurrency,
            allowZero = true,
            allowNegative = accountType == AccountType.CREDIT_CARD,
        ) ?: 0L
    }
    val currencySymbol = remember(selectedCurrency) {
        SupportedCurrencies.byCode(selectedCurrency).symbol
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(WizhySpacing.md),
    ) {
        OnboardingIllustrationCard(
            drawableRes = R.drawable.onboarding_account,
            contentDescription = "Account setup illustration",
            sizeDp = 120,
        )

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(WizhySpacing.xs),
        ) {
            Text(
                text = "Set Up First Account",
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                color = colors.textPrimary,
                textAlign = TextAlign.Center,
            )
            Text(
                text = "Optional — start with a Cash, Bank, or UPI account and its opening balance.",
                style = MaterialTheme.typography.bodyMedium,
                color = colors.textSecondary,
                textAlign = TextAlign.Center,
            )
        }

        // Live Account Preview Card
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            color = colors.surfaceCard,
            border = BorderStroke(1.dp, colors.accentPrimary.copy(alpha = 0.4f)),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(colors.accentGlow, colors.surfaceCard),
                        ),
                    )
                    .padding(WizhySpacing.lg),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(WizhySpacing.md),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(colors.accentPrimary.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = accountTypeIcon(accountType),
                                contentDescription = null,
                                tint = colors.accentPrimary,
                                modifier = Modifier.size(24.dp),
                            )
                        }
                        Column {
                            Text(
                                text = accountName.ifBlank { "My Account" },
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = colors.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = accountType.displayName,
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textSecondary,
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(WizhySpacing.sm))
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "Opening",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.textSecondary,
                        )
                        Text(
                            text = MoneyCalculator.format(previewMinor, selectedCurrency),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = colors.incomeMint,
                        )
                    }
                }
            }
        }

        // Form Fields
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(WizhySpacing.md),
        ) {
            OutlinedTextField(
                value = accountName,
                onValueChange = onAccountNameChange,
                label = { Text("Account Name") },
                leadingIcon = {
                    Icon(
                        imageVector = accountTypeIcon(accountType),
                        contentDescription = null,
                        tint = colors.accentPrimary,
                    )
                },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
            )

            Column(verticalArrangement = Arrangement.spacedBy(WizhySpacing.xs)) {
                Text(
                    text = "Account Type",
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.textSecondary,
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(WizhySpacing.sm),
                ) {
                    AccountType.entries.forEach { type ->
                        val selected = accountType == type
                        Surface(
                            modifier = Modifier
                                .defaultMinSize(minHeight = WizhySpacing.minTouchTarget)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { onAccountTypeChange(type) },
                            shape = RoundedCornerShape(14.dp),
                            color = if (selected) colors.accentPrimary else colors.surfaceCard,
                            border = BorderStroke(
                                1.dp,
                                if (selected) colors.accentPrimary else colors.borderSubtle,
                            ),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(
                                    imageVector = accountTypeIcon(type),
                                    contentDescription = null,
                                    tint = if (selected) Color.White else colors.textSecondary,
                                    modifier = Modifier.size(18.dp),
                                )
                                Text(
                                    text = type.displayName,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selected) Color.White else colors.textPrimary,
                                )
                            }
                        }
                    }
                }
            }

            OutlinedTextField(
                value = openingBalance,
                onValueChange = onOpeningBalanceChange,
                label = { Text("Opening Balance ($selectedCurrency)") },
                leadingIcon = {
                    Text(
                        text = currencySymbol,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = colors.accentPrimary,
                    )
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
            )
        }
    }
}

@Composable
private fun AppLockStep(
    pinInput: String,
    onPinChange: (String) -> Unit,
    enableBiometric: Boolean,
    onBiometricChange: (Boolean) -> Unit,
) {
    val colors = WizhyTheme.colors

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(WizhySpacing.md),
    ) {
        OnboardingIllustrationCard(
            drawableRes = R.drawable.onboarding_lock,
            contentDescription = "App lock security illustration",
            sizeDp = 120,
        )

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(WizhySpacing.xs),
        ) {
            Text(
                text = "Optional App Lock",
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                color = colors.textPrimary,
                textAlign = TextAlign.Center,
            )
            Text(
                text = "Protect your records with a 4–6 digit PIN (stored as a salted hash) or skip to finish.",
                style = MaterialTheme.typography.bodyMedium,
                color = colors.textSecondary,
                textAlign = TextAlign.Center,
            )
        }

        WizhyCard {
            Column(verticalArrangement = Arrangement.spacedBy(WizhySpacing.md)) {
                OutlinedTextField(
                    value = pinInput,
                    onValueChange = onPinChange,
                    label = { Text("PIN (4–6 digits, optional)") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.Lock,
                            contentDescription = null,
                            tint = colors.accentPrimary,
                        )
                    },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = WizhySpacing.minTouchTarget),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(WizhySpacing.md),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(colors.incomeMint.copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Fingerprint,
                                contentDescription = null,
                                tint = colors.incomeMint,
                            )
                        }
                        Column {
                            Text(
                                text = "Biometric Unlock",
                                style = MaterialTheme.typography.titleMedium,
                                color = colors.textPrimary,
                            )
                            Text(
                                text = "Use fingerprint or face if available",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textSecondary,
                            )
                        }
                    }
                    Switch(
                        checked = enableBiometric,
                        onCheckedChange = onBiometricChange,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = colors.accentPrimary,
                        ),
                    )
                }
            }
        }
    }
}

@Composable
private fun OnboardingIllustrationCard(
    @DrawableRes drawableRes: Int,
    contentDescription: String,
    sizeDp: Int,
) {
    val colors = WizhyTheme.colors
    Surface(
        modifier = Modifier.size(sizeDp.dp),
        shape = RoundedCornerShape(28.dp),
        color = Color(0xFF0A0D14),
        border = BorderStroke(1.dp, colors.accentPrimary.copy(alpha = 0.28f)),
    ) {
        Image(
            painter = painterResource(id = drawableRes),
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
    }
}

@Composable
private fun FeatureHighlightCard(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    description: String,
) {
    val colors = WizhyTheme.colors
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = colors.surfaceCard,
        border = BorderStroke(1.dp, colors.borderSubtle),
    ) {
        Row(
            modifier = Modifier.padding(WizhySpacing.md),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(WizhySpacing.md),
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(iconTint.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(22.dp),
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = colors.textPrimary,
                )
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary,
                )
            }
        }
    }
}

private fun accountTypeIcon(type: AccountType): ImageVector = when (type) {
    AccountType.CASH -> Icons.Outlined.Payments
    AccountType.BANK -> Icons.Outlined.AccountBalance
    AccountType.CREDIT_CARD -> Icons.Outlined.CreditCard
    AccountType.DEBIT_CARD -> Icons.Outlined.CreditCard
    AccountType.UPI -> Icons.Outlined.PhoneAndroid
    AccountType.WALLET -> Icons.Outlined.AccountBalanceWallet
    AccountType.CUSTOM -> Icons.Outlined.Category
}
