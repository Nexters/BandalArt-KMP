/*
 * Copyright 2026 easyhooon
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.nexters.bandalart.feature.home

import android.graphics.Bitmap
import android.graphics.Canvas
import android.view.View
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runAndroidComposeUiTest
import com.nexters.bandalart.core.designsystem.theme.BandalartTheme
import com.nexters.bandalart.core.designsystem.theme.DarkBackground
import com.nexters.bandalart.core.designsystem.theme.Gray50
import com.nexters.bandalart.feature.home.model.dummy.dummyBandalartChartData
import com.nexters.bandalart.feature.home.model.dummy.dummyBandalartData
import com.nexters.bandalart.feature.home.ui.OffscreenStoryShareCapture
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "w400dp-h360dp")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Suppress("FunctionNaming")
class BandalartStoryShareCardTest {
    @Test
    fun `light theme offscreen capture renders 9 to 16 story card with background and content`() =
        assertStoryCapture(
            darkTheme = false,
            expectedBackground = Gray50,
        )

    @Test
    fun `dark theme offscreen capture renders 9 to 16 story card with background and content`() =
        assertStoryCapture(
            darkTheme = true,
            expectedBackground = DarkBackground,
        )

    private fun assertStoryCapture(
        darkTheme: Boolean,
        expectedBackground: Color,
    ) {
        runAndroidComposeUiTest<ComponentActivity> {
            lateinit var storyGraphicsLayer: GraphicsLayer

            setContent {
                BandalartTheme(darkTheme = darkTheme) {
                    storyGraphicsLayer = rememberGraphicsLayer()
                    Box(modifier = Modifier.fillMaxSize()) {
                        OffscreenStoryShareCapture(
                            bandalartData = dummyBandalartData,
                            bandalartCellData = dummyBandalartChartData,
                            completionStreak = 7,
                            graphicsLayer = storyGraphicsLayer,
                        )
                    }
                }
            }

            waitForIdle()
            runOnUiThread {
                val root = requireNotNull(activity).window.decorView
                root.measure(
                    View.MeasureSpec.makeMeasureSpec(400, View.MeasureSpec.EXACTLY),
                    View.MeasureSpec.makeMeasureSpec(360, View.MeasureSpec.EXACTLY),
                )
                root.layout(0, 0, 400, 360)
                root.draw(Canvas(Bitmap.createBitmap(400, 360, Bitmap.Config.ARGB_8888)))
            }

            val bitmap = storyGraphicsLayer.toImageBitmap()
            assertEquals("9:16 story aspect ratio must hold even in landscape viewport", bitmap.width * 16, bitmap.height * 9)

            val pixels = bitmap.toPixelMap()
            assertEquals(expectedBackground, pixels[0, 0])

            var hasNonBackgroundPixel = false
            for (y in 0 until bitmap.height step 8) {
                for (x in 0 until bitmap.width step 8) {
                    if (pixels[x, y] != expectedBackground) {
                        hasNonBackgroundPixel = true
                        break
                    }
                }
                if (hasNonBackgroundPixel) break
            }
            assertTrue("Captured story card should contain rendered board and watermark content", hasNonBackgroundPixel)
        }
    }
}
