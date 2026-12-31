package com.example

import com.example.core.AccentSwatch
import com.example.core.ArabicFontChoice
import com.example.core.BackgroundTheme
import com.example.core.DisplaySettings
import com.example.core.PosterFrameStyle
import com.example.core.PosterStyleSettings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CinarThemeModelsUnitTest {

    @Test
    fun quietLuxuryDefaultsAreValid() {
        val display = DisplaySettings()
        assertEquals(BackgroundTheme.QUIET_OLIVE_NOIR, display.backgroundTheme)
        assertEquals(AccentSwatch.OBSIDIAN_OLIVE_STONE, display.accentSwatch)
        assertEquals(ArabicFontChoice.EDITORIAL_PLAYFAIR, display.fontChoice)
        assertEquals(1.0f, display.fontScale, 0.001f)
    }

    @Test
    fun elMessiriFontChoiceIsRegisteredWithArabicCopy() {
        val fonts = ArabicFontChoice.entries
        assertTrue(fonts.contains(ArabicFontChoice.EL_MESSIRI))
        assertTrue(ArabicFontChoice.EL_MESSIRI.labelAr.isNotBlank())
        assertTrue(ArabicFontChoice.EL_MESSIRI.sampleAr.isNotBlank())
    }

    @Test
    fun posterStyleFramePresetsAreAccessible() {
        val poster = PosterStyleSettings()
        assertTrue(PosterFrameStyle.entries.contains(PosterFrameStyle.GLASS))
        assertTrue(poster.cornerRadiusDp >= 4f)
    }
}
