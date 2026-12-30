package com.example.ui.theme

import android.graphics.Typeface
import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.core.ArabicFontChoice
import java.io.File

val CairoFontFamily = FontFamily(
    Font(R.font.cairo, FontWeight.Normal),
    Font(R.font.cairo, FontWeight.Medium),
    Font(R.font.cairo, FontWeight.SemiBold),
    Font(R.font.cairo, FontWeight.Bold)
)

val TajawalFontFamily = FontFamily(
    Font(R.font.tajawal, FontWeight.Normal),
    Font(R.font.tajawal, FontWeight.Medium),
    Font(R.font.tajawal, FontWeight.SemiBold),
    Font(R.font.tajawal, FontWeight.Bold)
)

val IbmPlexArabicFontFamily = FontFamily(
    Font(R.font.ibm_plex_sans_arabic, FontWeight.Normal),
    Font(R.font.ibm_plex_sans_arabic, FontWeight.Medium),
    Font(R.font.ibm_plex_sans_arabic, FontWeight.SemiBold),
    Font(R.font.ibm_plex_sans_arabic, FontWeight.Bold)
)

val AlmaraiFontFamily = FontFamily(
    Font(R.font.almarai, FontWeight.Normal),
    Font(R.font.almarai, FontWeight.Medium),
    Font(R.font.almarai, FontWeight.SemiBold),
    Font(R.font.almarai, FontWeight.Bold)
)

val AmiriFontFamily = FontFamily(
    Font(R.font.amiri, FontWeight.Normal),
    Font(R.font.amiri, FontWeight.Medium),
    Font(R.font.amiri, FontWeight.SemiBold),
    Font(R.font.amiri, FontWeight.Bold)
)

val SpaceGroteskFontFamily = FontFamily(
    Font(R.font.space_grotesk, FontWeight.Normal),
    Font(R.font.space_grotesk, FontWeight.Medium),
    Font(R.font.space_grotesk, FontWeight.Bold)
)

fun resolveArabicFontFamily(choice: ArabicFontChoice, customFontPath: String? = null): FontFamily = when (choice) {
    ArabicFontChoice.CAIRO -> CairoFontFamily
    ArabicFontChoice.TAJAWAL -> TajawalFontFamily
    ArabicFontChoice.IBM_PLEX -> IbmPlexArabicFontFamily
    ArabicFontChoice.ALMARAI -> AlmaraiFontFamily
    ArabicFontChoice.AMIRI -> AmiriFontFamily
    ArabicFontChoice.CUSTOM -> {
        val file = customFontPath?.takeIf { it.isNotBlank() }?.let { File(it) }
        if (file != null && file.exists()) {
            runCatching { FontFamily(Typeface.createFromFile(file)) }.getOrDefault(CairoFontFamily)
        } else {
            CairoFontFamily
        }
    }
}

fun resolveSubtitleFontFamily(preset: String, customFontPath: String? = null): FontFamily = when {
    preset.contains("Tajawal", true) || preset.contains("تجوال") -> TajawalFontFamily
    preset.contains("IBM", true) || preset.contains("بلكس") -> IbmPlexArabicFontFamily
    preset.contains("Almarai", true) || preset.contains("المراعي") -> AlmaraiFontFamily
    preset.contains("Amiri", true) || preset.contains("أميري") -> AmiriFontFamily
    preset.contains("Custom", true) || preset.contains("مخصص") -> resolveArabicFontFamily(ArabicFontChoice.CUSTOM, customFontPath)
    preset.contains("Space", true) -> SpaceGroteskFontFamily
    else -> CairoFontFamily
}

fun cinarTypography(
    scaleFactor: Float = 1f,
    fontChoice: ArabicFontChoice = ArabicFontChoice.CAIRO,
    customFontPath: String? = null
): Typography {
    val activeArabic = resolveArabicFontFamily(fontChoice, customFontPath)
    return Typography(
        displayLarge = TextStyle(
            fontFamily = SpaceGroteskFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = (36f * scaleFactor).sp,
            lineHeight = (42f * scaleFactor).sp,
            letterSpacing = (-0.5).sp
        ),
        headlineLarge = TextStyle(
            fontFamily = activeArabic,
            fontWeight = FontWeight.Bold,
            fontSize = (28f * scaleFactor).sp,
            lineHeight = (36f * scaleFactor).sp
        ),
        headlineMedium = TextStyle(
            fontFamily = activeArabic,
            fontWeight = FontWeight.Bold,
            fontSize = (22f * scaleFactor).sp,
            lineHeight = (30f * scaleFactor).sp
        ),
        titleLarge = TextStyle(
            fontFamily = activeArabic,
            fontWeight = FontWeight.Bold,
            fontSize = (18f * scaleFactor).sp,
            lineHeight = (26f * scaleFactor).sp
        ),
        titleMedium = TextStyle(
            fontFamily = activeArabic,
            fontWeight = FontWeight.SemiBold,
            fontSize = (16f * scaleFactor).sp,
            lineHeight = (22f * scaleFactor).sp
        ),
        bodyLarge = TextStyle(
            fontFamily = activeArabic,
            fontWeight = FontWeight.Normal,
            fontSize = (15f * scaleFactor).sp,
            lineHeight = (22f * scaleFactor).sp
        ),
        bodyMedium = TextStyle(
            fontFamily = activeArabic,
            fontWeight = FontWeight.Normal,
            fontSize = (13f * scaleFactor).sp,
            lineHeight = (20f * scaleFactor).sp
        ),
        labelLarge = TextStyle(
            fontFamily = activeArabic,
            fontWeight = FontWeight.SemiBold,
            fontSize = (13f * scaleFactor).sp,
            lineHeight = (18f * scaleFactor).sp
        ),
        labelMedium = TextStyle(
            fontFamily = SpaceGroteskFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = (11f * scaleFactor).sp,
            lineHeight = (16f * scaleFactor).sp,
            letterSpacing = 0.4.sp
        ),
        labelSmall = TextStyle(
            fontFamily = activeArabic,
            fontWeight = FontWeight.Medium,
            fontSize = (10f * scaleFactor).sp,
            lineHeight = (14f * scaleFactor).sp
        )
    )
}
