package com.example.ui.theme

import android.graphics.Typeface
import androidx.compose.material3.Typography
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.core.ArabicFontChoice
import java.io.File

/**
 * Binds true multi-weight variable font axes (`wght`) on fonts with verified `fvar` tables
 * AND full Arabic Unicode coverage (`U+0600..U+06FF`).
 */
@OptIn(ExperimentalTextApi::class)
private fun variableFamily(resId: Int, weights: List<Pair<FontWeight, Int>> = defaultVariableWeights): FontFamily =
    FontFamily(
        weights.map { (weight, axisValue) ->
            Font(
                resId = resId,
                weight = weight,
                variationSettings = FontVariation.Settings(FontVariation.weight(axisValue))
            )
        }
    )

private val defaultVariableWeights = listOf(
    FontWeight.Light to 300,
    FontWeight.Normal to 400,
    FontWeight.Medium to 500,
    FontWeight.SemiBold to 600,
    FontWeight.Bold to 700,
    FontWeight.ExtraBold to 800,
    FontWeight.Black to 900
)

// Variable Arabic Fonts (verified full Arabic glyphs + fvar axes)
val AlexandriaFontFamily = variableFamily(R.font.alexandria)
val ReadexProFontFamily = variableFamily(
    R.font.readex_pro,
    listOf(
        FontWeight.Light to 300,
        FontWeight.Normal to 400,
        FontWeight.Medium to 500,
        FontWeight.SemiBold to 600,
        FontWeight.Bold to 700,
        FontWeight.ExtraBold to 700,
        FontWeight.Black to 700
    )
)
val CairoFontFamily = variableFamily(R.font.cairo)
val RubikFontFamily = variableFamily(R.font.rubik)

// Multi-weight Static Arabic Fonts (verified separate Regular / Medium / Bold TTF files)
val TajawalFontFamily = FontFamily(
    Font(R.font.tajawal, FontWeight.Light),
    Font(R.font.tajawal, FontWeight.Normal),
    Font(R.font.tajawal_medium, FontWeight.Medium),
    Font(R.font.tajawal_medium, FontWeight.SemiBold),
    Font(R.font.tajawal_bold, FontWeight.Bold),
    Font(R.font.tajawal_bold, FontWeight.ExtraBold),
    Font(R.font.tajawal_bold, FontWeight.Black)
)

val IbmPlexArabicFontFamily = FontFamily(
    Font(R.font.ibm_plex_sans_arabic, FontWeight.Light),
    Font(R.font.ibm_plex_sans_arabic, FontWeight.Normal),
    Font(R.font.ibm_plex_sans_arabic_medium, FontWeight.Medium),
    Font(R.font.ibm_plex_sans_arabic_medium, FontWeight.SemiBold),
    Font(R.font.ibm_plex_sans_arabic_bold, FontWeight.Bold),
    Font(R.font.ibm_plex_sans_arabic_bold, FontWeight.ExtraBold),
    Font(R.font.ibm_plex_sans_arabic_bold, FontWeight.Black)
)

val AlmaraiFontFamily = FontFamily(
    Font(R.font.almarai, FontWeight.Light),
    Font(R.font.almarai, FontWeight.Normal),
    Font(R.font.almarai, FontWeight.Medium),
    Font(R.font.almarai_bold, FontWeight.SemiBold),
    Font(R.font.almarai_bold, FontWeight.Bold),
    Font(R.font.almarai_bold, FontWeight.ExtraBold),
    Font(R.font.almarai_bold, FontWeight.Black)
)

val AmiriFontFamily = FontFamily(
    Font(R.font.amiri, FontWeight.Light),
    Font(R.font.amiri, FontWeight.Normal),
    Font(R.font.amiri, FontWeight.Medium),
    Font(R.font.amiri_bold, FontWeight.SemiBold),
    Font(R.font.amiri_bold, FontWeight.Bold),
    Font(R.font.amiri_bold, FontWeight.ExtraBold),
    Font(R.font.amiri_bold, FontWeight.Black)
)

// Latin Display Accent (used strictly for ASCII marks / studio badges, never for Arabic copy)
val OutfitFontFamily = variableFamily(R.font.outfit)

fun resolveArabicFontFamily(choice: ArabicFontChoice, customFontPath: String? = null): FontFamily = when (choice) {
    ArabicFontChoice.EDITORIAL_PLAYFAIR -> IbmPlexArabicFontFamily
    ArabicFontChoice.EL_MESSIRI -> IbmPlexArabicFontFamily
    ArabicFontChoice.ALEXANDRIA -> AlexandriaFontFamily
    ArabicFontChoice.READEX_PRO -> ReadexProFontFamily
    ArabicFontChoice.RUBIK -> RubikFontFamily
    ArabicFontChoice.CAIRO -> CairoFontFamily
    ArabicFontChoice.TAJAWAL -> TajawalFontFamily
    ArabicFontChoice.IBM_PLEX -> IbmPlexArabicFontFamily
    ArabicFontChoice.ALMARAI -> AlmaraiFontFamily
    ArabicFontChoice.AMIRI -> AmiriFontFamily
    ArabicFontChoice.CUSTOM -> {
        val file = customFontPath?.takeIf { it.isNotBlank() }?.let { File(it) }
        if (file != null && file.exists()) {
            runCatching { FontFamily(Typeface.createFromFile(file)) }.getOrDefault(IbmPlexArabicFontFamily)
        } else {
            IbmPlexArabicFontFamily
        }
    }
}

fun resolveDisplayFontFamily(choice: ArabicFontChoice, customFontPath: String? = null): FontFamily = when (choice) {
    ArabicFontChoice.EDITORIAL_PLAYFAIR -> AlexandriaFontFamily
    ArabicFontChoice.EL_MESSIRI -> AmiriFontFamily
    ArabicFontChoice.ALEXANDRIA -> AlexandriaFontFamily
    ArabicFontChoice.CAIRO -> CairoFontFamily
    ArabicFontChoice.READEX_PRO -> ReadexProFontFamily
    ArabicFontChoice.RUBIK -> RubikFontFamily
    ArabicFontChoice.TAJAWAL -> TajawalFontFamily
    ArabicFontChoice.IBM_PLEX -> IbmPlexArabicFontFamily
    ArabicFontChoice.ALMARAI -> AlmaraiFontFamily
    ArabicFontChoice.AMIRI -> AmiriFontFamily
    ArabicFontChoice.CUSTOM -> resolveArabicFontFamily(ArabicFontChoice.CUSTOM, customFontPath)
}

fun resolveSubtitleFontFamily(preset: String, customFontPath: String? = null): FontFamily = when {
    preset.contains("Playfair", true) -> AlexandriaFontFamily
    preset.contains("Messiri", true) || preset.contains("المسيري") -> AmiriFontFamily
    preset.contains("Alexandria", true) || preset.contains("ألكسندريا") -> AlexandriaFontFamily
    preset.contains("Syne", true) -> AlexandriaFontFamily
    preset.contains("Readex", true) || preset.contains("ريدكس") -> ReadexProFontFamily
    preset.contains("Rubik", true) || preset.contains("روبيك") -> RubikFontFamily
    preset.contains("Tajawal", true) || preset.contains("تجوال") -> TajawalFontFamily
    preset.contains("IBM", true) || preset.contains("بلكس") -> IbmPlexArabicFontFamily
    preset.contains("Almarai", true) || preset.contains("المراعي") -> AlmaraiFontFamily
    preset.contains("Amiri", true) || preset.contains("أميري") -> AmiriFontFamily
    preset.contains("Outfit", true) -> OutfitFontFamily
    preset.contains("Custom", true) || preset.contains("مخصص") -> resolveArabicFontFamily(ArabicFontChoice.CUSTOM, customFontPath)
    preset.contains("Space", true) -> OutfitFontFamily
    else -> CairoFontFamily
}

private fun biasedWeight(base: FontWeight, bias: Int): FontWeight {
    if (bias == 0) return base
    val ordered = listOf(
        FontWeight.Light,
        FontWeight.Normal,
        FontWeight.Medium,
        FontWeight.SemiBold,
        FontWeight.Bold,
        FontWeight.ExtraBold,
        FontWeight.Black
    )
    val idx = ordered.indexOfFirst { it.weight >= base.weight }.coerceAtLeast(1)
    return ordered[(idx + bias).coerceIn(0, ordered.lastIndex)]
}

@Suppress("DEPRECATION")
private val cinarPlatformTextStyle = PlatformTextStyle(includeFontPadding = false)
private val cinarLineHeightStyle = LineHeightStyle(
    alignment = LineHeightStyle.Alignment.Center,
    trim = LineHeightStyle.Trim.None
)

fun cinarTypography(
    scaleFactor: Float = 1f,
    fontChoice: ArabicFontChoice = ArabicFontChoice.EDITORIAL_PLAYFAIR,
    customFontPath: String? = null,
    fontWeightBias: Int = 0
): Typography {
    val activeBody = resolveArabicFontFamily(fontChoice, customFontPath)
    val activeHeading = resolveDisplayFontFamily(fontChoice, customFontPath)
    val s = scaleFactor.coerceIn(0.85f, 1.35f)
    return Typography(
        displayLarge = TextStyle(
            fontFamily = activeHeading,
            fontWeight = biasedWeight(FontWeight.Bold, fontWeightBias),
            fontSize = (36f * s).sp,
            lineHeight = (46f * s).sp,
            letterSpacing = (-0.25).sp,
            platformStyle = cinarPlatformTextStyle,
            lineHeightStyle = cinarLineHeightStyle
        ),
        displayMedium = TextStyle(
            fontFamily = activeHeading,
            fontWeight = biasedWeight(FontWeight.Bold, fontWeightBias),
            fontSize = (30f * s).sp,
            lineHeight = (40f * s).sp,
            letterSpacing = (-0.2).sp,
            platformStyle = cinarPlatformTextStyle,
            lineHeightStyle = cinarLineHeightStyle
        ),
        displaySmall = TextStyle(
            fontFamily = activeHeading,
            fontWeight = biasedWeight(FontWeight.Bold, fontWeightBias),
            fontSize = (26f * s).sp,
            lineHeight = (36f * s).sp,
            platformStyle = cinarPlatformTextStyle,
            lineHeightStyle = cinarLineHeightStyle
        ),
        headlineLarge = TextStyle(
            fontFamily = activeHeading,
            fontWeight = biasedWeight(FontWeight.Bold, fontWeightBias),
            fontSize = (24f * s).sp,
            lineHeight = (34f * s).sp,
            platformStyle = cinarPlatformTextStyle,
            lineHeightStyle = cinarLineHeightStyle
        ),
        headlineMedium = TextStyle(
            fontFamily = activeHeading,
            fontWeight = biasedWeight(FontWeight.Bold, fontWeightBias),
            fontSize = (21.5f * s).sp,
            lineHeight = (30f * s).sp,
            platformStyle = cinarPlatformTextStyle,
            lineHeightStyle = cinarLineHeightStyle
        ),
        headlineSmall = TextStyle(
            fontFamily = activeHeading,
            fontWeight = biasedWeight(FontWeight.SemiBold, fontWeightBias),
            fontSize = (19f * s).sp,
            lineHeight = (27.5f * s).sp,
            platformStyle = cinarPlatformTextStyle,
            lineHeightStyle = cinarLineHeightStyle
        ),
        titleLarge = TextStyle(
            fontFamily = activeBody,
            fontWeight = biasedWeight(FontWeight.Bold, fontWeightBias),
            fontSize = (17.5f * s).sp,
            lineHeight = (25f * s).sp,
            platformStyle = cinarPlatformTextStyle,
            lineHeightStyle = cinarLineHeightStyle
        ),
        titleMedium = TextStyle(
            fontFamily = activeBody,
            fontWeight = biasedWeight(FontWeight.SemiBold, fontWeightBias),
            fontSize = (15f * s).sp,
            lineHeight = (22.5f * s).sp,
            platformStyle = cinarPlatformTextStyle,
            lineHeightStyle = cinarLineHeightStyle
        ),
        titleSmall = TextStyle(
            fontFamily = activeBody,
            fontWeight = biasedWeight(FontWeight.SemiBold, fontWeightBias),
            fontSize = (13.5f * s).sp,
            lineHeight = (20f * s).sp,
            platformStyle = cinarPlatformTextStyle,
            lineHeightStyle = cinarLineHeightStyle
        ),
        bodyLarge = TextStyle(
            fontFamily = activeBody,
            fontWeight = biasedWeight(FontWeight.Normal, fontWeightBias),
            fontSize = (14.5f * s).sp,
            lineHeight = (23f * s).sp,
            platformStyle = cinarPlatformTextStyle,
            lineHeightStyle = cinarLineHeightStyle
        ),
        bodyMedium = TextStyle(
            fontFamily = activeBody,
            fontWeight = biasedWeight(FontWeight.Normal, fontWeightBias),
            fontSize = (13f * s).sp,
            lineHeight = (21f * s).sp,
            platformStyle = cinarPlatformTextStyle,
            lineHeightStyle = cinarLineHeightStyle
        ),
        bodySmall = TextStyle(
            fontFamily = activeBody,
            fontWeight = biasedWeight(FontWeight.Normal, fontWeightBias),
            fontSize = (11.5f * s).sp,
            lineHeight = (18f * s).sp,
            platformStyle = cinarPlatformTextStyle,
            lineHeightStyle = cinarLineHeightStyle
        ),
        labelLarge = TextStyle(
            fontFamily = activeBody,
            fontWeight = biasedWeight(FontWeight.SemiBold, fontWeightBias),
            fontSize = (12.5f * s).sp,
            lineHeight = (18.5f * s).sp,
            platformStyle = cinarPlatformTextStyle,
            lineHeightStyle = cinarLineHeightStyle
        ),
        labelMedium = TextStyle(
            fontFamily = activeBody,
            fontWeight = biasedWeight(FontWeight.SemiBold, fontWeightBias),
            fontSize = (11f * s).sp,
            lineHeight = (16.5f * s).sp,
            platformStyle = cinarPlatformTextStyle,
            lineHeightStyle = cinarLineHeightStyle
        ),
        labelSmall = TextStyle(
            fontFamily = activeBody,
            fontWeight = biasedWeight(FontWeight.Medium, fontWeightBias),
            fontSize = (10.5f * s).sp,
            lineHeight = (15f * s).sp,
            platformStyle = cinarPlatformTextStyle,
            lineHeightStyle = cinarLineHeightStyle
        )
    )
}
