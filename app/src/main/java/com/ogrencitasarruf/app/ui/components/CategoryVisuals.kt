package com.ogrencitasarruf.app.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.AttachMoney
import androidx.compose.material.icons.outlined.CardGiftcard
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.Checkroom
import androidx.compose.material.icons.outlined.Devices
import androidx.compose.material.icons.outlined.DirectionsBus
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.FamilyRestroom
import androidx.compose.material.icons.outlined.LocalCafe
import androidx.compose.material.icons.outlined.MedicalServices
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Replay
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Spa
import androidx.compose.material.icons.outlined.Subscriptions
import androidx.compose.material.icons.outlined.VolunteerActivism
import androidx.compose.material.icons.outlined.Wifi
import androidx.compose.material.icons.outlined.Work
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.ogrencitasarruf.app.ui.theme.AccentAmberLight
import com.ogrencitasarruf.app.ui.theme.AccentForestLight
import com.ogrencitasarruf.app.ui.theme.AccentSageLight
import com.ogrencitasarruf.app.ui.theme.AccentSlateLight
import com.ogrencitasarruf.app.ui.theme.AccentTerracottaLight

object CategoryVisuals {
    fun iconFor(iconKey: String): ImageVector = when (iconKey) {
        "restaurant" -> Icons.Outlined.Restaurant
        "directions_bus" -> Icons.Outlined.DirectionsBus
        "local_cafe" -> Icons.Outlined.LocalCafe
        "edit" -> Icons.Outlined.Edit
        "menu_book" -> Icons.Outlined.MenuBook
        "wifi" -> Icons.Outlined.Wifi
        "subscriptions" -> Icons.Outlined.Subscriptions
        "checkroom" -> Icons.Outlined.Checkroom
        "spa" -> Icons.Outlined.Spa
        "medical_services" -> Icons.Outlined.MedicalServices
        "devices" -> Icons.Outlined.Devices
        "palette" -> Icons.Outlined.Palette
        "volunteer_activism" -> Icons.Outlined.VolunteerActivism
        "account_balance_wallet" -> Icons.Outlined.AccountBalanceWallet
        "school" -> Icons.Outlined.School
        "work" -> Icons.Outlined.Work
        "family_restroom" -> Icons.Outlined.FamilyRestroom
        "card_giftcard" -> Icons.Outlined.CardGiftcard
        "replay" -> Icons.Outlined.Replay
        "attach_money" -> Icons.Outlined.AttachMoney
        else -> Icons.Outlined.Category
    }

    fun colorFor(colorKey: String): Color = when (colorKey) {
        "sage" -> AccentSageLight
        "forest" -> AccentForestLight
        "amber" -> AccentAmberLight
        "slate" -> AccentSlateLight
        "terracotta" -> AccentTerracottaLight
        else -> AccentSlateLight
    }

    val selectableIcons = listOf(
        "category" to "Genel",
        "restaurant" to "Yemek",
        "directions_bus" to "Ulaşım",
        "local_cafe" to "Kafe",
        "menu_book" to "Kitap",
        "devices" to "Teknoloji",
        "school" to "Eğitim",
        "account_balance_wallet" to "Harçlık"
    )

    val selectableColors = listOf(
        "sage" to "Adaçayı",
        "forest" to "Orman",
        "amber" to "Kehribar",
        "slate" to "Arduvaz",
        "terracotta" to "Toprak"
    )
}
