package com.nexters.bandalart.core.ui.component

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.luminance
import com.nexters.bandalart.core.designsystem.theme.DarkOnSurface
import com.nexters.bandalart.core.designsystem.theme.Gray900
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import kotlin.math.max
import kotlin.math.min

class GlassActionContrastTest {
    @Test
    fun enabledNeutralAndProminentLabelsKeepSemanticColors() {
        for ((dark, neutral, base) in listOf(
            Triple(false, Gray900, OpaqueControlLight),
            Triple(true, DarkOnSurface, OpaqueControlDark),
        )) {
            val prominent = if (dark) Gray900 else Color.White
            assertEquals(neutral, glassControlContentColor(true, dark, neutral))
            assertEquals(prominent, glassControlContentColor(true, dark, prominent))
            assertTrue(contrast(neutral, base) >= 4.5f)
            assertTrue(contrast(prominent, neutral) >= 4.5f)
        }
    }

    @Test
    fun disabledAndDestructiveLabelsRemainDistinctAndReadable() {
        for ((dark, neutral, base) in listOf(
            Triple(false, Gray900, OpaqueControlLight),
            Triple(true, DarkOnSurface, OpaqueControlDark),
        )) {
            val disabled = glassControlContentColor(false, dark, neutral)
            val destructive = glassDestructiveContentColor(dark)
            assertNotEquals(neutral, disabled)
            assertNotEquals(neutral, destructive)
            assertEquals(1f, disabled.alpha)
            assertTrue(contrast(disabled, base) >= 4.5f)
            assertTrue(contrast(destructive, base) >= 4.5f)
        }
    }

    @Test
    fun darkNeutralSelfContentUsesContrastBackplateOnActuallyRenderedGlass() {
        val scrim = requireNotNull(glassNeutralLabelScrim(isDark = true, hasBackdrop = false, containerColor = null))
        val enabled = DarkOnSurface
        val disabled = glassControlContentColor(false, true, enabled)
        val destructive = glassDestructiveContentColor(true)
        // 1.12.1(1) physical iPhone samples and the extreme black/white
        // backgrounds bound the possible composited SDR background.
        for (renderedGlass in listOf(Color(0xFF5B5B5D), Color(0xFF5C5C5E), Color(0xFF58585A), Color.Black, Color.White)) {
            val background = scrim.compositeOver(renderedGlass)
            assertTrue(contrast(enabled, background) >= 4.5f)
            assertTrue(contrast(destructive, background) >= 4.5f)
            assertTrue(contrast(disabled, background) >= 4.5f)
            assertNotEquals(enabled, disabled)
        }
    }

    @Test
    fun lightProminentAndBackdropSourcedControlsKeepExistingMaterial() {
        assertNull(glassNeutralLabelScrim(isDark = false, hasBackdrop = false, containerColor = null))
        assertNull(glassNeutralLabelScrim(isDark = true, hasBackdrop = true, containerColor = null))
        assertNull(glassNeutralLabelScrim(isDark = true, hasBackdrop = false, containerColor = Color.White))
    }

    private fun contrast(
        a: Color,
        b: Color
    ): Float {
        val x = a.luminance()
        val y = b.luminance()
        return (max(x, y) + 0.05f) / (min(x, y) + 0.05f)
    }
}
