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
import com.ogrencitasarruf.app.data.datastore.AccentColor
import com.ogrencitasarruf.app.data.datastore.ThemeMode

@Immutable
data class DefterExtendedColors(
    val income: Color,
    val expense: Color,
    val amber: Color,
    val border: Color
)

val LocalDefterColors = staticCompositionLocalOf {
    DefterExtendedColors(
        income = DefterIncomeLight,
        expense = DefterExpenseLight,
        amber = DefterAmber,
        border = DefterBorderLight
    )
}

@Composable
fun DefterTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    accentColor: AccentColor = AccentColor.SAGE,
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
    }

    val colorScheme = if (darkTheme) {
        darkColorScheme(
            primary = primary,
            onPrimary = Color(0xFF0E1B16),
            primaryContainer = primary.copy(alpha = 0.20f),
            onPrimaryContainer = DefterTextPrimaryDark,
            secondary = DefterAmberDark,
            onSecondary = Color(0xFF1F1605),
            background = DefterBackgroundDark,
            onBackground = DefterTextPrimaryDark,
            surface = DefterSurfaceDark,
            onSurface = DefterTextPrimaryDark,
            surfaceVariant = DefterSurfaceVariantDark,
            onSurfaceVariant = DefterTextSecondaryDark,
            outline = DefterBorderDark,
            error = DefterExpenseDark,
            onError = Color(0xFF280C08)
        )
    } else {
        lightColorScheme(
            primary = primary,
            onPrimary = Color.White,
            primaryContainer = primary.copy(alpha = 0.12f),
            onPrimaryContainer = DefterTextPrimaryLight,
            secondary = DefterAmber,
            onSecondary = Color.White,
            background = DefterBackgroundLight,
            onBackground = DefterTextPrimaryLight,
            surface = DefterSurfaceLight,
            onSurface = DefterTextPrimaryLight,
            surfaceVariant = DefterSurfaceVariantLight,
            onSurfaceVariant = DefterTextSecondaryLight,
            outline = DefterBorderLight,
            error = DefterExpenseLight,
            onError = Color.White
        )
    }

    val extended = if (darkTheme) {
        DefterExtendedColors(
            income = DefterIncomeDark,
            expense = DefterExpenseDark,
            amber = DefterAmberDark,
            border = DefterBorderDark
        )
    } else {
        DefterExtendedColors(
            income = DefterIncomeLight,
            expense = DefterExpenseLight,
            amber = DefterAmber,
            border = DefterBorderLight
        )
    }

    CompositionLocalProvider(LocalDefterColors provides extended) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = DefterTypography,
            content = content
        )
    }
}
