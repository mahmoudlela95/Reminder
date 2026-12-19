package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

enum class ThemeMode(val label: String) {
    SYSTEM("System"),
    LIGHT("Light"),
    DARK("Dark")
}

private val SakeenaLightColorScheme = lightColorScheme(
    primary = EmeraldPrimaryLight,
    onPrimary = EmeraldOnPrimaryLight,
    primaryContainer = EmeraldContainerLight,
    onPrimaryContainer = EmeraldOnContainerLight,
    secondary = GoldSecondaryLight,
    onSecondary = GoldOnSecondaryLight,
    secondaryContainer = GoldContainerLight,
    onSecondaryContainer = GoldOnContainerLight,
    tertiary = SageTertiaryLight,
    onTertiary = SageOnTertiaryLight,
    tertiaryContainer = SageContainerLight,
    onTertiaryContainer = SageOnContainerLight,
    background = ParchmentBgLight,
    onBackground = InkPrimaryLight,
    surface = ParchmentSurfaceLight,
    onSurface = InkPrimaryLight,
    surfaceVariant = ParchmentSurfaceHighLight,
    onSurfaceVariant = InkSecondaryLight,
    surfaceContainerLowest = ParchmentCardLight,
    surfaceContainerLow = ParchmentBgLight,
    surfaceContainer = ParchmentCardLight,
    surfaceContainerHigh = ParchmentSurfaceHighLight,
    surfaceContainerHighest = ParchmentSurfaceHighestLight,
    outline = OutlineLight,
    outlineVariant = OutlineVariantLight,
    error = ErrorSoftLight
)

private val SakeenaDarkColorScheme = darkColorScheme(
    primary = EmeraldPrimaryDark,
    onPrimary = EmeraldOnPrimaryDark,
    primaryContainer = EmeraldContainerDark,
    onPrimaryContainer = EmeraldOnContainerDark,
    secondary = GoldSecondaryDark,
    onSecondary = GoldOnSecondaryDark,
    secondaryContainer = GoldContainerDark,
    onSecondaryContainer = GoldOnContainerDark,
    tertiary = SageTertiaryDark,
    onTertiary = SageOnTertiaryDark,
    tertiaryContainer = SageContainerDark,
    onTertiaryContainer = SageOnContainerDark,
    background = NightBgDark,
    onBackground = NightInkPrimaryDark,
    surface = NightSurfaceDark,
    onSurface = NightInkPrimaryDark,
    surfaceVariant = NightSurfaceHighDark,
    onSurfaceVariant = NightInkSecondaryDark,
    surfaceContainerLowest = NightBgDark,
    surfaceContainerLow = NightCardDark,
    surfaceContainer = NightCardDark,
    surfaceContainerHigh = NightSurfaceHighDark,
    surfaceContainerHighest = NightSurfaceHighestDark,
    outline = OutlineDark,
    outlineVariant = OutlineVariantDark,
    error = ErrorSoftDark
)

val SakeenaShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

@Composable
fun SakeenaTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    warmNightTint: Boolean = false,
    language: com.example.ui.i18n.AppLanguage = com.example.ui.i18n.AppLanguage.ENGLISH,
    content: @Composable () -> Unit
) {
    val isDark = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    val baseScheme = if (isDark) SakeenaDarkColorScheme else SakeenaLightColorScheme
    val colorScheme = if (warmNightTint) {
        if (isDark) {
            baseScheme.copy(
                background = SepiaTintDark,
                surface = SepiaTintDark,
                surfaceContainer = baseScheme.surfaceContainer.copy(red = 0.14f, green = 0.11f, blue = 0.08f)
            )
        } else {
            baseScheme.copy(
                background = SepiaTintLight,
                surface = SepiaTintLight,
                surfaceContainer = SepiaTintLight.copy(red = 0.98f, green = 0.94f, blue = 0.85f)
            )
        }
    } else {
        baseScheme
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                val controller = WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = !isDark
                controller.isAppearanceLightNavigationBars = !isDark
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = typographyFor(language),
        shapes = SakeenaShapes,
        content = content
    )
}
