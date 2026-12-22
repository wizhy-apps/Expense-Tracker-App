package com.wizhy.expensetracker.ui.components

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wizhy.expensetracker.ui.navigation.WizhyDestination
import com.wizhy.expensetracker.ui.theme.WizhySpacing
import com.wizhy.expensetracker.ui.theme.WizhyTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun WizhyCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = WizhyTheme.colors
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = colors.surfaceCard),
        border = BorderStroke(1.dp, colors.borderSubtle),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Column(
            modifier = Modifier.padding(WizhySpacing.lg),
            content = content,
        )
    }
}

@Composable
fun WizhyHeroCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = WizhyTheme.colors
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = colors.surfaceCard,
        border = BorderStroke(1.dp, colors.accentPrimary.copy(alpha = 0.25f)),
    ) {
        Box(
            modifier = Modifier
                .background(
                    Brush.verticalGradient(
                        colors = listOf(colors.accentSoftBg, colors.surfaceCard),
                    ),
                )
                .padding(WizhySpacing.xl),
        ) {
            Column(content = content)
        }
    }
}

@Composable
fun WizhyPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val colors = WizhyTheme.colors
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 52.dp),
        shape = RoundedCornerShape(999.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = colors.accentPrimary,
            contentColor = Color.White,
        ),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
        )
    }
}

@Composable
fun WizhySectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
) {
    val colors = WizhyTheme.colors
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium,
            color = colors.textPrimary,
            modifier = Modifier.semantics { heading() },
        )
        if (!subtitle.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(WizhySpacing.xs))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.textSecondary,
            )
        }
    }
}

@Composable
fun WizhyCircularBackButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = WizhyTheme.colors.surfaceCard,
    iconTint: Color = WizhyTheme.colors.textPrimary,
) {
    Surface(
        modifier = modifier
            .size(44.dp)
            .shadow(2.dp, CircleShape, clip = false)
            .clip(CircleShape)
            .clickable(onClick = onClick),
        shape = CircleShape,
        color = containerColor,
        border = BorderStroke(1.dp, WizhyTheme.colors.borderSubtle.copy(alpha = 0.6f)),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                contentDescription = "Back",
                tint = iconTint,
                modifier = Modifier.size(24.dp),
            )
        }
    }
}

@Composable
fun WizhySegmentedPillToggle(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    trackColor: Color = WizhyTheme.colors.surfaceElevated,
    activeContainerColor: Color = WizhyTheme.colors.surfaceCard,
    activeContentColor: Color = WizhyTheme.colors.textPrimary,
    inactiveContentColor: Color = WizhyTheme.colors.textSecondary,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(999.dp),
        color = trackColor,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            options.forEachIndexed { index, label ->
                val selected = index == selectedIndex
                val bgColor by animateColorAsState(
                    targetValue = if (selected) activeContainerColor else Color.Transparent,
                    label = "pillToggleBg",
                )
                val fgColor by animateColorAsState(
                    targetValue = if (selected) activeContentColor else inactiveContentColor,
                    label = "pillToggleFg",
                )
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .clickable { onSelect(index) },
                    shape = RoundedCornerShape(999.dp),
                    color = bgColor,
                    shadowElevation = if (selected) 1.dp else 0.dp,
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                            ),
                            color = fgColor,
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun WizhyMonthPickerPill(
    selectedMonth: YearMonth,
    onMonthSelected: (YearMonth) -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = WizhyTheme.colors.surfaceCard,
    contentColor: Color = WizhyTheme.colors.textPrimary,
    borderColor: Color = WizhyTheme.colors.borderSubtle,
) {
    var expanded by remember { mutableStateOf(false) }
    val formatter = remember { DateTimeFormatter.ofPattern("MMMM yyyy", Locale.getDefault()) }
    val months = remember {
        val current = YearMonth.now()
        (-11..1).map { offset -> current.plusMonths(offset.toLong()) }.reversed()
    }

    Box(modifier = modifier) {
        Surface(
            modifier = Modifier
                .clip(RoundedCornerShape(999.dp))
                .clickable { expanded = true },
            shape = RoundedCornerShape(999.dp),
            color = containerColor,
            border = BorderStroke(1.dp, borderColor),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = selectedMonth.format(formatter),
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Medium),
                    color = contentColor,
                    maxLines = 1,
                )
                Icon(
                    imageVector = Icons.Rounded.KeyboardArrowDown,
                    contentDescription = "Choose month",
                    tint = contentColor,
                    modifier = Modifier.size(18.dp),
                )
            }
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
        ) {
            months.forEach { month ->
                DropdownMenuItem(
                    text = {
                        Text(
                            text = month.format(formatter),
                            fontWeight = if (month == selectedMonth) FontWeight.Bold else FontWeight.Normal,
                            color = if (month == selectedMonth) WizhyTheme.colors.accentPrimary else WizhyTheme.colors.textPrimary,
                        )
                    },
                    onClick = {
                        expanded = false
                        onMonthSelected(month)
                    },
                )
            }
        }
    }
}

/**
 * Splits a formatted currency string at the decimal point so decimals render
 * slightly softer, matching the premium fintech balance & report typography.
 */
@Composable
fun WizhySplitAmountText(
    formattedAmount: String,
    style: TextStyle,
    primaryColor: Color,
    decimalColor: Color = primaryColor.copy(alpha = 0.6f),
    modifier: Modifier = Modifier,
) {
    val text = remember(formattedAmount, primaryColor, decimalColor) {
        val dotIndex = formattedAmount.lastIndexOf('.')
        buildAnnotatedString {
            if (dotIndex > 0) {
                withStyle(SpanStyle(color = primaryColor)) {
                    append(formattedAmount.substring(0, dotIndex))
                }
                withStyle(SpanStyle(color = decimalColor)) {
                    append(formattedAmount.substring(dotIndex))
                }
            } else {
                withStyle(SpanStyle(color = primaryColor)) {
                    append(formattedAmount)
                }
            }
        }
    }
    Text(
        text = text,
        style = style,
        modifier = modifier,
        maxLines = 1,
    )
}

/**
 * Persistent 4-tab bottom navigation bar with a centered floating Lavender '+' FAB,
 * matching the reference Home / Report / Plan / Settings layout.
 */
@Composable
fun WizhyNotchedBottomBar(
    currentRoute: String?,
    onNavigate: (WizhyDestination) -> Unit,
    onAddClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = WizhyTheme.colors
    val leftItems = listOf(WizhyDestination.HOME, WizhyDestination.STATISTICS)
    val rightItems = listOf(WizhyDestination.BUDGET, WizhyDestination.SETTINGS)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding(),
        contentAlignment = Alignment.BottomCenter,
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(68.dp),
            color = colors.surfaceCard,
            shadowElevation = 10.dp,
            border = BorderStroke(0.5.dp, colors.borderSubtle),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                ) {
                    leftItems.forEach { dest ->
                        BottomBarTabItem(
                            destination = dest,
                            selected = currentRoute == dest.route,
                            onClick = { onNavigate(dest) },
                        )
                    }
                }

                // Spacer reserved for centered floating '+' button
                Spacer(modifier = Modifier.width(68.dp))

                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                ) {
                    rightItems.forEach { dest ->
                        BottomBarTabItem(
                            destination = dest,
                            selected = currentRoute == dest.route,
                            onClick = { onNavigate(dest) },
                        )
                    }
                }
            }
        }

        // Centered floating purple '+' button overlapping the top edge
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset(y = (-18).dp)
                .size(58.dp)
                .shadow(
                    elevation = 10.dp,
                    shape = CircleShape,
                    ambientColor = colors.accentPrimary,
                    spotColor = colors.accentPrimary,
                )
                .clip(CircleShape)
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            colors.heroGradientStart,
                            colors.accentPrimary,
                        ),
                    ),
                )
                .clickable(onClick = onAddClick),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Rounded.Add,
                contentDescription = "Add Expense or Income",
                tint = Color.White,
                modifier = Modifier.size(30.dp),
            )
        }
    }
}

@Composable
private fun BottomBarTabItem(
    destination: WizhyDestination,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val colors = WizhyTheme.colors
    val tint = if (selected) colors.textPrimary else colors.textSecondary.copy(alpha = 0.72f)
    Column(
        modifier = Modifier
            .defaultMinSize(minWidth = 56.dp, minHeight = WizhySpacing.minTouchTarget)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(
            imageVector = if (selected) destination.selectedIcon else destination.icon,
            contentDescription = destination.label,
            tint = tint,
            modifier = Modifier.size(24.dp),
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = destination.label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 11.sp,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            ),
            color = tint,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun WizhyEmptyState(
    icon: ImageVector,
    title: String,
    description: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
) {
    val colors = WizhyTheme.colors
    WizhyCard(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = WizhySpacing.xl),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            WizhyIconTile(
                icon = icon,
                tint = colors.accentPrimary,
                size = 64.dp,
                iconSize = 32.dp,
                cornerRadius = 20.dp,
            )
            Spacer(modifier = Modifier.height(WizhySpacing.md))
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = colors.textPrimary,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(WizhySpacing.sm))
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.textSecondary,
                textAlign = TextAlign.Center,
            )
            if (actionLabel != null && onAction != null) {
                Spacer(modifier = Modifier.height(WizhySpacing.lg))
                WizhyPrimaryButton(text = actionLabel, onClick = onAction)
            }
        }
    }
}

@Composable
fun WizhyErrorBanner(
    message: String,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = WizhyTheme.colors
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.small,
        color = colors.expenseCoral.copy(alpha = 0.12f),
        border = BorderStroke(1.dp, colors.expenseCoral.copy(alpha = 0.4f)),
    ) {
        Row(
            modifier = Modifier.padding(WizhySpacing.md),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Outlined.ErrorOutline,
                    contentDescription = "Error",
                    tint = colors.expenseCoral,
                )
                Spacer(modifier = Modifier.width(WizhySpacing.sm))
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textPrimary,
                )
            }
            TextButton(onClick = onDismiss) {
                Text("Dismiss", color = colors.expenseCoral)
            }
        }
    }
}

internal fun calculateInSampleSize(
    options: BitmapFactory.Options,
    reqWidth: Int,
    reqHeight: Int,
): Int {
    val height = options.outHeight
    val width = options.outWidth
    var inSampleSize = 1
    if (height > reqHeight || width > reqWidth) {
        val halfHeight = height / 2
        val halfWidth = width / 2
        while (halfHeight / inSampleSize >= reqHeight && halfWidth / inSampleSize >= reqWidth) {
            inSampleSize *= 2
        }
    }
    return inSampleSize
}

@Composable
internal fun rememberLocalAvatarBitmap(
    avatarPath: String?,
    maxDimensionPx: Int = 256,
): Bitmap? {
    val bitmap by produceState<Bitmap?>(initialValue = null, key1 = avatarPath, key2 = maxDimensionPx) {
        val decoded = if (avatarPath.isNullOrBlank()) {
            null
        } else {
            withContext(Dispatchers.IO) {
                val file = File(avatarPath)
                if (!file.exists()) {
                    null
                } else {
                    runCatching {
                        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                        BitmapFactory.decodeFile(file.absolutePath, bounds)
                        val decodeOpts = BitmapFactory.Options().apply {
                            inSampleSize = calculateInSampleSize(bounds, maxDimensionPx, maxDimensionPx)
                        }
                        BitmapFactory.decodeFile(file.absolutePath, decodeOpts)
                    }.getOrNull()
                }
            }
        }
        value = decoded
    }
    return bitmap
}
