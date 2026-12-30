package com.example.ui.theme

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.dp
import com.example.core.BackgroundTheme
import com.example.core.CinemaThemePreset
import com.example.core.DisplaySettings
import com.example.core.PosterStyleSettings

val LocalCinarReducedMotion = staticCompositionLocalOf { false }
val LocalCinarDynamicAccent = staticCompositionLocalOf<Color?> { null }
val LocalCinarHighContrast = staticCompositionLocalOf { false }
val LocalCinarAccentPrimary = staticCompositionLocalOf { CinarPureWhite }
val LocalCinarAccentSecondary = staticCompositionLocalOf { CinarCrimson }
val LocalCinarIconGlowYellow = staticCompositionLocalOf { CinarRoyalYellow }
val LocalCinarIconGlowCrimson = staticCompositionLocalOf { CinarCrimson }
val LocalCinarEmojiGlowEnabled = staticCompositionLocalOf { true }
val LocalCinarPosterStyle = staticCompositionLocalOf { PosterStyleSettings() }
val LocalCinarDisplaySettings = staticCompositionLocalOf { DisplaySettings() }

private val CinarShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(34.dp)
)

@Composable
fun CINARTheme(
    darkTheme: Boolean = true,
    themePreset: CinemaThemePreset = CinemaThemePreset.VIOLET_CYAN,
    displaySettings: DisplaySettings = DisplaySettings(),
    posterStyleSettings: PosterStyleSettings = PosterStyleSettings(),
    dynamicAccent: Color? = null,
    accessibilityMode: Boolean = false,
    reducedMotion: Boolean = false,
    content: @Composable () -> Unit
) {
    val accent = displaySettings.accentSwatch
    val bgTheme = displaySettings.backgroundTheme
    val isMonochromeNoir = bgTheme == BackgroundTheme.MONOCHROME_NOIR

    val targetPrimary = when {
        dynamicAccent != null && !isMonochromeNoir -> dynamicAccent
        else -> Color(accent.primaryHex)
    }
    val targetSecondary = Color(accent.secondaryHex)
    val targetBg = if (accessibilityMode || isMonochromeNoir) Color(0xFF000000) else Color(bgTheme.bgHex)
    val targetSurface = if (accessibilityMode) Color(0xFF09090C) else Color(bgTheme.surfaceHex)
    val targetCard = Color(bgTheme.cardHex)

    val animDuration = if (reducedMotion) 120 else 360
    val primaryColor by animateColorAsState(targetPrimary, tween(animDuration), label = "theme_primary")
    val secondaryColor by animateColorAsState(targetSecondary, tween(animDuration), label = "theme_secondary")
    val bgColor by animateColorAsState(targetBg, tween(animDuration), label = "theme_bg")
    val surfaceColor by animateColorAsState(targetSurface, tween(animDuration), label = "theme_surface")
    val cardColor by animateColorAsState(targetCard, tween(animDuration), label = "theme_card")

    val onPrimaryColor = if (primaryColor.luminance() > 0.42f) Color(0xFF050507) else CinarTextPrimary
    val onSecondaryColor = if (secondaryColor.luminance() > 0.42f) Color(0xFF050507) else CinarTextPrimary
    val elevatedCard = lerp(cardColor, Color.White, 0.06f)
    val tintedCard = if (isMonochromeNoir) lerp(cardColor, Color.White, 0.11f) else lerp(cardColor, primaryColor, 0.14f)

    val colorScheme = if (darkTheme) {
        darkColorScheme(
            primary = primaryColor,
            onPrimary = onPrimaryColor,
            primaryContainer = primaryColor.copy(alpha = if (isMonochromeNoir) 0.16f else 0.24f),
            onPrimaryContainer = CinarTextPrimary,
            secondary = secondaryColor,
            onSecondary = onSecondaryColor,
            secondaryContainer = secondaryColor.copy(alpha = 0.22f),
            onSecondaryContainer = CinarPureWhite,
            tertiary = CinarRoyalYellow,
            onTertiary = Color(0xFF08080A),
            background = bgColor,
            onBackground = CinarTextPrimary,
            surface = surfaceColor,
            onSurface = CinarTextPrimary,
            surfaceVariant = cardColor,
            onSurfaceVariant = if (accessibilityMode) Color(0xFFF0F0F4) else CinarTextSecondary,
            surfaceContainerLowest = bgColor,
            surfaceContainerLow = surfaceColor,
            surfaceContainer = cardColor,
            surfaceContainerHigh = elevatedCard,
            surfaceContainerHighest = tintedCard,
            outline = if (accessibilityMode) Color.White.copy(alpha = 0.72f)
            else if (isMonochromeNoir) Color.White.copy(alpha = 0.24f) else primaryColor.copy(alpha = 0.36f),
            outlineVariant = if (isMonochromeNoir) Color.White.copy(alpha = 0.11f) else primaryColor.copy(alpha = 0.14f),
            error = CinarCrimson,
            onError = Color.White
        )
    } else {
        val lightPrimary = if (isMonochromeNoir) Color(0xFF08080A) else lerp(primaryColor, Color(0xFF181820), 0.50f)
        val lightSecondary = CinarCrimson
        lightColorScheme(
            primary = lightPrimary,
            onPrimary = Color.White,
            primaryContainer = lightPrimary.copy(alpha = 0.12f),
            onPrimaryContainer = Color(0xFF08080A),
            secondary = lightSecondary,
            onSecondary = Color.White,
            secondaryContainer = lightSecondary.copy(alpha = 0.14f),
            onSecondaryContainer = CinarLightTextPrimary,
            tertiary = Color(0xFFD9A600),
            background = CinarLightBgPrimary,
            onBackground = CinarLightTextPrimary,
            surface = CinarLightBgSecondary,
            onSurface = CinarLightTextPrimary,
            surfaceVariant = CinarLightCard,
            onSurfaceVariant = CinarLightTextSecondary,
            surfaceContainerLowest = Color.White,
            surfaceContainerLow = CinarLightBgSecondary,
            surfaceContainer = CinarLightCard,
            surfaceContainerHigh = Color(0xFFE6E6EC),
            surfaceContainerHighest = Color(0xFFDCDCE4),
            outline = Color(0x40000000),
            outlineVariant = CinarLightBorder,
            error = CinarCrimson,
            onError = Color.White
        )
    }

    val scaleFactor = if (accessibilityMode) 1.12f else 1.0f

    CompositionLocalProvider(
        LocalCinarReducedMotion provides reducedMotion,
        LocalCinarDynamicAccent provides dynamicAccent,
        LocalCinarHighContrast provides accessibilityMode,
        LocalCinarAccentPrimary provides primaryColor,
        LocalCinarAccentSecondary provides secondaryColor,
        LocalCinarIconGlowYellow provides CinarRoyalYellow,
        LocalCinarIconGlowCrimson provides CinarCrimson,
        LocalCinarEmojiGlowEnabled provides displaySettings.emojiIconGlowEnabled,
        LocalCinarPosterStyle provides posterStyleSettings,
        LocalCinarDisplaySettings provides displaySettings
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = cinarTypography(
                scaleFactor = scaleFactor,
                fontChoice = displaySettings.fontChoice,
                customFontPath = displaySettings.customFontPath
            ),
            shapes = CinarShapes,
            content = content
        )
    }
}
