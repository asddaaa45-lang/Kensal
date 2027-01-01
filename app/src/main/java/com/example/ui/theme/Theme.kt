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
    val isQuietNoir = bgTheme == BackgroundTheme.OLED_TRUE_BLACK ||
        bgTheme == BackgroundTheme.QUIET_OLIVE_NOIR ||
        bgTheme == BackgroundTheme.MONOCHROME_NOIR

    val targetPrimary = when {
        dynamicAccent != null && !isQuietNoir -> dynamicAccent
        else -> Color(accent.primaryHex)
    }
    val targetSecondary = Color(accent.secondaryHex)
    val targetBg = if (accessibilityMode) Color(0xFF050605) else Color(bgTheme.bgHex)
    val targetSurface = if (accessibilityMode) Color(0xFF0D0E0D) else Color(bgTheme.surfaceHex)
    val targetCard = Color(bgTheme.cardHex)

    val animDuration = if (reducedMotion) 120 else 360
    val primaryColor by animateColorAsState(targetPrimary, tween(animDuration), label = "theme_primary")
    val secondaryColor by animateColorAsState(targetSecondary, tween(animDuration), label = "theme_secondary")
    val bgColor by animateColorAsState(targetBg, tween(animDuration), label = "theme_bg")
    val surfaceColor by animateColorAsState(targetSurface, tween(animDuration), label = "theme_surface")
    val cardColor by animateColorAsState(targetCard, tween(animDuration), label = "theme_card")

    val onPrimaryColor = if (primaryColor.luminance() > 0.42f) Color(0xFF080908) else CinarTextPrimary
    val onSecondaryColor = if (secondaryColor.luminance() > 0.42f) Color(0xFF080908) else CinarTextPrimary
    val elevatedCard = lerp(cardColor, CinarPureWhite, 0.055f)
    val tintedCard = lerp(cardColor, secondaryColor, if (isQuietNoir) 0.10f else 0.13f)

    val colorScheme = if (darkTheme) {
        darkColorScheme(
            primary = primaryColor,
            onPrimary = onPrimaryColor,
            primaryContainer = primaryColor.copy(alpha = 0.14f),
            onPrimaryContainer = CinarTextPrimary,
            secondary = secondaryColor,
            onSecondary = onSecondaryColor,
            secondaryContainer = secondaryColor.copy(alpha = 0.24f),
            onSecondaryContainer = CinarPureWhite,
            tertiary = CinarRoyalYellow,
            onTertiary = Color(0xFF0B0C0B),
            background = bgColor,
            onBackground = CinarTextPrimary,
            surface = surfaceColor,
            onSurface = CinarTextPrimary,
            surfaceVariant = cardColor,
            onSurfaceVariant = if (accessibilityMode) Color(0xFFECEAE3) else CinarTextSecondary,
            surfaceContainerLowest = bgColor,
            surfaceContainerLow = surfaceColor,
            surfaceContainer = cardColor,
            surfaceContainerHigh = elevatedCard,
            surfaceContainerHighest = tintedCard,
            outline = if (accessibilityMode) CinarPureWhite.copy(alpha = 0.68f)
            else CinarPureWhite.copy(alpha = 0.18f),
            outlineVariant = CinarPureWhite.copy(alpha = 0.09f),
            error = CinarDanger,
            onError = CinarPureWhite
        )
    } else {
        val lightPrimary = Color(0xFF1A1C18)
        val lightSecondary = CinarCrimson
        lightColorScheme(
            primary = lightPrimary,
            onPrimary = CinarLightBgPrimary,
            primaryContainer = lightPrimary.copy(alpha = 0.10f),
            onPrimaryContainer = CinarLightTextPrimary,
            secondary = lightSecondary,
            onSecondary = CinarLightBgPrimary,
            secondaryContainer = lightSecondary.copy(alpha = 0.14f),
            onSecondaryContainer = CinarLightTextPrimary,
            tertiary = CinarBronzeGold,
            background = CinarLightBgPrimary,
            onBackground = CinarLightTextPrimary,
            surface = CinarLightBgSecondary,
            onSurface = CinarLightTextPrimary,
            surfaceVariant = CinarLightCard,
            onSurfaceVariant = CinarLightTextSecondary,
            surfaceContainerLowest = Color(0xFFFAF9F5),
            surfaceContainerLow = CinarLightBgSecondary,
            surfaceContainer = CinarLightCard,
            surfaceContainerHigh = Color(0xFFDBD8CE),
            surfaceContainerHighest = Color(0xFFD2CFC4),
            outline = Color(0x36121311),
            outlineVariant = CinarLightBorder,
            error = CinarDanger,
            onError = Color.White
        )
    }

    val contextForMotion = androidx.compose.ui.platform.LocalContext.current
    val isMidRangeOrLowRam = androidx.compose.runtime.remember(contextForMotion) {
        val am = contextForMotion.getSystemService(android.content.Context.ACTIVITY_SERVICE) as? android.app.ActivityManager
        val lowRam = am?.isLowRamDevice == true
        val memMb = am?.memoryClass ?: 256
        lowRam || memMb <= 192
    }
    val effectiveReducedMotion = reducedMotion || isMidRangeOrLowRam

    val scaleFactor = (if (accessibilityMode) 1.12f else 1.0f) * displaySettings.fontScale.coerceIn(0.85f, 1.25f)

    CompositionLocalProvider(
        LocalCinarReducedMotion provides effectiveReducedMotion,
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
                customFontPath = displaySettings.customFontPath,
                fontWeightBias = displaySettings.fontWeightBias
            ),
            shapes = CinarShapes,
            content = content
        )
    }
}
