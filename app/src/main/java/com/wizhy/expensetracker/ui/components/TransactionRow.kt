package com.wizhy.expensetracker.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.wizhy.expensetracker.data.local.entity.AccountEntity
import com.wizhy.expensetracker.data.local.entity.CategoryEntity
import com.wizhy.expensetracker.data.local.entity.TransactionEntity
import com.wizhy.expensetracker.domain.model.MoneyCalculator
import com.wizhy.expensetracker.domain.model.TransactionType
import com.wizhy.expensetracker.ui.theme.WizhySpacing
import com.wizhy.expensetracker.ui.theme.WizhyTheme

@Composable
fun TransactionListRow(
    transaction: TransactionEntity,
    category: CategoryEntity?,
    account: AccountEntity?,
    destinationAccount: AccountEntity?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = WizhyTheme.colors
    val (amountColor, prefix) = when (transaction.type) {
        TransactionType.INCOME -> colors.incomeMint to "+"
        TransactionType.EXPENSE -> colors.expenseCoral to "-"
        TransactionType.TRANSFER -> colors.transferCyan to ""
    }
    val iconVector = when (transaction.type) {
        TransactionType.TRANSFER -> WizhyIcons.categoryIcon("transfer")
        else -> WizhyIcons.categoryIcon(category?.iconName)
    }
    val badgeColor = category?.let { Color(it.colorHex) } ?: amountColor
    val subtitle = when (transaction.type) {
        TransactionType.TRANSFER -> "${account?.name ?: "Account"} → ${destinationAccount?.name ?: "Account"}"
        else -> "${category?.name ?: "Category"} • ${account?.name ?: "Account"}"
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 64.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        color = colors.surfaceCard,
        border = BorderStroke(1.dp, colors.borderSubtle),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                WizhyIconTile(
                    icon = iconVector,
                    tint = badgeColor,
                    size = 44.dp,
                    iconSize = 22.dp,
                    cornerRadius = 14.dp,
                    contentDescription = category?.name ?: transaction.type.name,
                )
                Spacer(modifier = Modifier.width(WizhySpacing.md))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = transaction.description,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = colors.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            Spacer(modifier = Modifier.width(WizhySpacing.sm))
            Text(
                text = "$prefix${MoneyCalculator.format(transaction.amountMinor, transaction.currencyCode)}",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontFeatureSettings = "tnum",
                ),
                color = amountColor,
                maxLines = 1,
            )
        }
    }
}
