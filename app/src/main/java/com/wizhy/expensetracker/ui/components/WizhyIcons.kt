package com.wizhy.expensetracker.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.AddCircle
import androidx.compose.material.icons.rounded.BeachAccess
import androidx.compose.material.icons.rounded.BusinessCenter
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Flight
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LaptopMac
import androidx.compose.material.icons.rounded.LocalGasStation
import androidx.compose.material.icons.rounded.MedicalServices
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.Subscriptions
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.wizhy.expensetracker.domain.model.AccountType

object WizhyIcons {

    fun categoryIcon(iconName: String?): ImageVector = when (iconName?.lowercase()) {
        "restaurant", "food", "cafe", "cafes" -> Icons.Rounded.Restaurant
        "shopping_cart", "groceries" -> Icons.Rounded.ShoppingCart
        "shopping_bag", "shopping", "clothing" -> Icons.Rounded.ShoppingBag
        "directions_car", "transport", "car" -> Icons.Rounded.DirectionsCar
        "local_gas_station", "fuel" -> Icons.Rounded.LocalGasStation
        "receipt_long", "bills" -> Icons.AutoMirrored.Rounded.ReceiptLong
        "home", "rent", "house" -> Icons.Rounded.Home
        "medical_services", "healthcare", "health" -> Icons.Rounded.MedicalServices
        "school", "education" -> Icons.Rounded.School
        "movie", "entertainment" -> Icons.Rounded.Movie
        "flight", "travel" -> Icons.Rounded.Flight
        "spa", "personal_care" -> Icons.Rounded.Spa
        "account_balance", "emi", "bank" -> Icons.Rounded.AccountBalance
        "trending_up", "investments" -> Icons.AutoMirrored.Rounded.TrendingUp
        "subscriptions" -> Icons.Rounded.Subscriptions
        "payments", "salary", "cash" -> Icons.Rounded.Payments
        "business_center", "business" -> Icons.Rounded.BusinessCenter
        "laptop_mac", "freelance" -> Icons.Rounded.LaptopMac
        "savings", "interest", "goal" -> Icons.Rounded.Savings
        "card_giftcard", "gifts" -> Icons.Rounded.CardGiftcard
        "replay", "refund" -> Icons.Rounded.Replay
        "add_circle" -> Icons.Rounded.AddCircle
        "beach", "vacation" -> Icons.Rounded.BeachAccess
        "shield", "insurance" -> Icons.Rounded.Shield
        "favorite", "heart" -> Icons.Rounded.Favorite
        "transfer" -> Icons.Rounded.SwapHoriz
        else -> Icons.Rounded.Category
    }

    fun accountIcon(type: AccountType): ImageVector = when (type) {
        AccountType.CASH -> Icons.Rounded.Payments
        AccountType.BANK -> Icons.Rounded.AccountBalance
        AccountType.CREDIT_CARD -> Icons.Rounded.CreditCard
        AccountType.DEBIT_CARD -> Icons.Rounded.CreditCard
        AccountType.UPI -> Icons.Rounded.PhoneAndroid
        AccountType.WALLET -> Icons.Rounded.AccountBalanceWallet
        AccountType.CUSTOM -> Icons.Rounded.Category
    }

    fun goalIcon(iconName: String?): ImageVector = when (iconName?.lowercase()) {
        "home", "house" -> Icons.Rounded.Home
        "car", "directions_car" -> Icons.Rounded.DirectionsCar
        "education", "school" -> Icons.Rounded.School
        "vacation", "beach", "travel", "flight" -> Icons.Rounded.BeachAccess
        "health", "medical", "heart" -> Icons.Rounded.Favorite
        "shield", "emergency" -> Icons.Rounded.Shield
        else -> Icons.Rounded.Savings
    }

    val goalIconOptions: List<Pair<String, Color>> = listOf(
        "home" to Color(0xFFF97316),
        "car" to Color(0xFFEF4444),
        "school" to Color(0xFF8B5CF6),
        "vacation" to Color(0xFF0EA5E9),
        "health" to Color(0xFF10B981),
        "shield" to Color(0xFF2E90FA),
        "savings" to Color(0xFF7C5CFC),
    )
}

@Composable
fun WizhyIconTile(
    icon: ImageVector,
    tint: Color,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    iconSize: Dp = 22.dp,
    cornerRadius: Dp = 14.dp,
    backgroundColor: Color = tint.copy(alpha = 0.14f),
    contentDescription: String? = null,
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(cornerRadius))
            .background(backgroundColor),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(iconSize),
        )
    }
}
