package com.nexters.bandalart.core.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.nexters.bandalart.core.designsystem.theme.BandalartTheme
import androidx.compose.ui.tooling.preview.Preview

@Composable
fun PagerIndicator(
    pageCount: Int,
    pagerState: PagerState,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier) {
        Row(
            modifier =
                Modifier
                    .height(32.dp)
                    .fillMaxWidth()
                    .align(Alignment.TopCenter),
            horizontalArrangement = Arrangement.Center,
        ) {
            repeat(pageCount) { iteration ->
                val indicator = Modifier.padding(horizontal = 5.dp).size(8.dp)
                Box(
                    modifier =
                        if (pagerState.currentPage == iteration) {
                            indicator.background(MaterialTheme.colorScheme.onBackground, CircleShape)
                        } else {
                            indicator.border(1.dp, MaterialTheme.colorScheme.onSurfaceVariant, CircleShape)
                        },
                )
            }
        }
    }
}

// @ComponentPreview
@Preview
@Composable
private fun PagerIndicatorPreview() {
    val pageCount = 2
    val pagerState = rememberPagerState(pageCount = { pageCount })

    BandalartTheme {
        PagerIndicator(
            pageCount = 2,
            pagerState = pagerState,
        )
    }
}
