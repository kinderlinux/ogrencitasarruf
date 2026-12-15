package com.ogrencitasarruf.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.ogrencitasarruf.app.data.datastore.AccentColor
import com.ogrencitasarruf.app.data.datastore.CardDensity
import com.ogrencitasarruf.app.data.datastore.ChartPaletteOption
import com.ogrencitasarruf.app.data.datastore.FontSizeOption
import com.ogrencitasarruf.app.data.datastore.ThemeMode

@Immutable
data class DefterExtendedColors(
    val income: Color,
    val expense: Color,
    val amber: Color,
    val border: Color
)

@Immutable
data class DefterSpacing(
    val cardPadding: Dp,
    val listSpacing: Dp
)

val LocalDefterColors = staticCompositionLocalOf {
    DefterExtendedColors(
        income = DefterIncomeLight,
        expense = DefterExpenseLight,
        amber = DefterAmber,
        border = DefterBorderLight
    )
}

val LocalDefterSpacing = staticCompositionLocalOf {
    DefterSpacing(
        cardPadding = 16.dp,
        listSpacing = 12.dp
    )
}

val LocalDefterChartPalette = staticCompositionLocalOf {
    ChartPaletteClassic
}

val LocalDefterCornerStyle = staticCompositionLocalOf {
    12.dp
}

val LocalDefterCompactTopBar = staticCompositionLocalOf {
    false
}

@Composable
fun DefterTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    accentColor: AccentColor = AccentColor.SAGE,
    fontSizeOption: FontSizeOption = FontSizeOption.NORMAL,
    cardDensity: CardDensity = CardDensity.NORMAL,
    chartPaletteOption: ChartPaletteOption = ChartPaletteOption.CLASSIC,
    cornerStyle: String = "STANDARD",
    amoledBlack: Boolean = false,
    customAccentArgb: String? = null,
    compactTopBar: Boolean = false,
    content: @Composable () -> Unit
) {
    val darkTheme = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    val primary = when (accentColor) {
        AccentColor.SAGE -> if (darkTheme) AccentSageDark else AccentSageLight
        AccentColor.FOREST -> if (darkTheme) AccentForestDark else AccentForestLight
        AccentColor.AMBER -> if (darkTheme) AccentAmberDark else AccentAmberLight
        AccentColor.SLATE -> if (darkTheme) AccentSlateDark else AccentSlateLight
        AccentColor.TERRACOTTA -> if (darkTheme) AccentTerracottaDark else AccentTerracottaLight
        AccentColor.CUSTOM -> {
            try {
                if (!customAccentArgb.isNullOrBlank()) {
                    Color(android.graphics.Color.parseColor(customAccentArgb))
                } else {
                    if (darkTheme) AccentSageDark else AccentSageLight
                }
            } catch (_: Exception) {
                if (darkTheme) AccentSageDark else AccentSageLight
            }
        }
    }

    val backgroundCol = if (darkTheme && amoledBlack) Color.Black else DefterBackgroundDark
    val surfaceCol = if (darkTheme && amoledBlack) Color.Black else DefterSurfaceDark
    val surfaceVariantCol = if (darkTheme && amoledBlack) Color(0xFF141414) else DefterSurfaceVariantDark

    val colorScheme = if (darkTheme) {
        darkColorScheme(
            primary = primary,
            onPrimary = Color(0xFF0E1B16),
            primaryContainer = primary.copy(alpha = 0.22f),
            onPrimaryContainer = DefterTextPrimaryDark,
            secondary = DefterAmberDark,
            onSecondary = Color(0xFF1F1605),
            secondaryContainer = DefterAmberDark.copy(alpha = 0.20f),
            onSecondaryContainer = DefterTextPrimaryDark,
            tertiary = AccentSlateDark,
            onTertiary = Color(0xFF111D25),
            tertiaryContainer = AccentSlateDark.copy(alpha = 0.20f),
            onTertiaryContainer = DefterTextPrimaryDark,
            background = backgroundCol,
            onBackground = DefterTextPrimaryDark,
            surface = surfaceCol,
            onSurface = DefterTextPrimaryDark,
            surfaceVariant = surfaceVariantCol,
            onSurfaceVariant = DefterTextSecondaryDark,
            surfaceTint = primary,
            inverseSurface = DefterSurfaceLight,
            inverseOnSurface = DefterTextPrimaryLight,
            inversePrimary = primary,
            outline = if (amoledBlack) Color(0xFF262626) else DefterBorderDark,
            outlineVariant = DefterBorderDark.copy(alpha = 0.5f),
            error = DefterExpenseDark,
            onError = Color(0xFF280C08),
            errorContainer = DefterExpenseDark.copy(alpha = 0.20f),
            onErrorContainer = DefterTextPrimaryDark,
            scrim = Color.Black
        )
    } else {
        lightColorScheme(
            primary = primary,
            onPrimary = Color.White,
            primaryContainer = primary.copy(alpha = 0.12f),
            onPrimaryContainer = DefterTextPrimaryLight,
            secondary = DefterAmber,
            onSecondary = Color.White,
            secondaryContainer = DefterAmber.copy(alpha = 0.15f),
            onSecondaryContainer = DefterTextPrimaryLight,
            tertiary = AccentSlateLight,
            onTertiary = Color.White,
            tertiaryContainer = AccentSlateLight.copy(alpha = 0.15f),
            onTertiaryContainer = DefterTextPrimaryLight,
            background = DefterBackgroundLight,
            onBackground = DefterTextPrimaryLight,
            surface = DefterSurfaceLight,
            onSurface = DefterTextPrimaryLight,
            surfaceVariant = DefterSurfaceVariantLight,
            onSurfaceVariant = DefterTextSecondaryDark,
            surfaceTint = primary,
            inverseSurface = DefterSurfaceDark,
            inverseOnSurface = DefterTextPrimaryDark,
            inversePrimary = primary,
            outline = DefterBorderLight,
            outlineVariant = DefterBorderLight.copy(alpha = 0.6f),
            error = DefterExpenseLight,
            onError = Color.White,
            errorContainer = DefterExpenseLight.copy(alpha = 0.15f),
            onErrorContainer = DefterTextPrimaryLight,
            scrim = Color.Black
        )
    }

    val extended = if (darkTheme) {
        DefterExtendedColors(
            income = DefterIncomeDark,
            expense = DefterExpenseDark,
            amber = DefterAmberDark,
            border = if (amoledBlack) Color(0xFF262626) else DefterBorderDark
        )
    } else {
        DefterExtendedColors(
            income = DefterIncomeLight,
            expense = DefterExpenseLight,
            amber = DefterAmber,
            border = DefterBorderLight
        )
    }

    val spacing = DefterSpacing(
        cardPadding = cardDensity.paddingDp.dp,
        listSpacing = cardDensity.spacingDp.dp
    )

    val cornerRadius = when (cornerStyle) {
        "SHARP" -> 0.dp
        "SOFT" -> 20.dp
        else -> 12.dp
    }

    val chartPalette = when (chartPaletteOption) {
        ChartPaletteOption.CLASSIC -> ChartPaletteClassic
        ChartPaletteOption.EARTH -> ChartPaletteEarth
    }

    val currentDensity = LocalDensity.current
    val scaledDensity = Density(
        density = currentDensity.density,
        fontScale = currentDensity.fontScale * fontSizeOption.scale
    )

    CompositionLocalProvider(
        LocalDefterColors provides extended,
        LocalDefterSpacing provides spacing,
        LocalDefterChartPalette provides chartPalette,
        LocalDefterCornerStyle provides cornerRadius,
        LocalDefterCompactTopBar provides compactTopBar,
        LocalDensity provides scaledDensity
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = DefterTypography,
            content = content
        )
    }
}
