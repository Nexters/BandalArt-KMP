package com.nexters.bandalart.core.ui.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import dev.chrisbanes.haze.glass.ContinuousRoundedCornerShape
import zone.ien.hig.adaptive.ExperimentalAdaptiveApi
import zone.ien.hig.adaptive.Theme
import zone.ien.hig.adaptive.currentTheme
import zone.ien.hig.theme.CupertinoTheme

private val DialogShape = RoundedCornerShape(16.dp)

/** iOS 유리 다이얼로그 모양. 네이티브 alert와 hig alert·드롭다운처럼 연속 곡률 34dp. */
private val GlassDialogShape = ContinuousRoundedCornerShape(34.dp)

/** 다이얼로그 아이콘·제목·본문의 가로 정렬. iOS는 네이티브 alert처럼 왼쪽, 그 외는 가운데. */
@OptIn(ExperimentalAdaptiveApi::class)
@Composable
fun bandalartDialogContentAlignment(): Alignment.Horizontal = if (currentTheme == Theme.Cupertino) Alignment.Start else Alignment.CenterHorizontally

/** 다이얼로그 제목·본문의 글자 정렬. iOS는 네이티브 alert처럼 왼쪽, 그 외는 가운데. */
@OptIn(ExperimentalAdaptiveApi::class)
@Composable
fun bandalartDialogTextAlign(): TextAlign = if (currentTheme == Theme.Cupertino) TextAlign.Start else TextAlign.Center

/**
 * 삭제·초기화처럼 되돌릴 수 없는 확인 버튼의 글자색.
 * iOS는 destructive 빨강을 유리 바탕에 충분히 대비되게 유지하고, 그 외는 [default]를 그대로 쓴다.
 */
@OptIn(ExperimentalAdaptiveApi::class)
@Composable
fun bandalartDialogDestructiveTextColor(default: Color): Color =
    if (currentTheme ==
        Theme.Cupertino)
        glassDestructiveContentColor(CupertinoTheme.colorScheme.isDark)
    else
        default

internal fun glassDestructiveContentColor(isDark: Boolean): Color = if (isDark) Color(0xFFFF6961) else Color(0xFFB42318)

/**
 * 알림 다이얼로그의 바탕 면.
 * iOS(Cupertino)에서 [LocalHomeHazeState]가 있으면 뒤 화면이 비치는 Liquid Glass 면으로,
 * 그 외는 기존 Material [Surface]로 그린다.
 */
@Composable
fun BandalartDialogSurface(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val hazeState = LocalHomeHazeState.current.takeIf { isBandalartGlassEnabled() }
    if (hazeState != null) {
        Box(modifier = modifier.bandalartHazeGlassSurface(hazeState = hazeState, shape = GlassDialogShape)) {
            content()
        }
    } else {
        Surface(
            modifier = modifier,
            shape = DialogShape,
            color = MaterialTheme.colorScheme.surface,
            content = content,
        )
    }
}
