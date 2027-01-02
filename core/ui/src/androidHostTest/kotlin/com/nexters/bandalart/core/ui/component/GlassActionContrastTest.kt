package com.nexters.bandalart.core.ui.component

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import com.nexters.bandalart.core.designsystem.theme.DarkOnSurface
import com.nexters.bandalart.core.designsystem.theme.Gray900
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotEquals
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

    private fun contrast(
        a: Color,
        b: Color
    ): Float {
        val x = a.luminance()
        val y = b.luminance()
        return (max(x, y) + 0.05f) / (min(x, y) + 0.05f)
    }
}
