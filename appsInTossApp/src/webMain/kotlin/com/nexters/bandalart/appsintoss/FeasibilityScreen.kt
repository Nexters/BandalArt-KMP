package com.nexters.bandalart.appsintoss

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nexters.bandalart.appsintoss.resources.Res
import com.nexters.bandalart.appsintoss.resources.pretendard_regular
import org.jetbrains.compose.resources.Font

private const val GRID_SIZE = 5

// 토스 앱 WebView에서 렌더링, 로딩 시간, 한글 입력, 저장 유지를 확인하는 임시 화면이다.
@Composable
internal fun FeasibilityScreen(
    host: String,
    storageStatus: String,
    modifier: Modifier = Modifier,
) {
    val fontFamily = FontFamily(Font(Res.font.pretendard_regular))
    var goal by remember { mutableStateOf("") }

    MaterialTheme {
        Column(
            modifier =
                modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
                    .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(text = "반다라트 실행 확인 ($host)", fontFamily = fontFamily, fontSize = 20.sp)
            Text(text = storageStatus, fontFamily = fontFamily, fontSize = 14.sp)
            OutlinedTextField(
                value = goal,
                onValueChange = { goal = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text(text = "목표를 입력해 주세요", fontFamily = fontFamily) },
                textStyle = MaterialTheme.typography.bodyLarge.copy(fontFamily = fontFamily),
            )
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                repeat(GRID_SIZE) { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        repeat(GRID_SIZE) { column ->
                            val isCenter = row == GRID_SIZE / 2 && column == GRID_SIZE / 2
                            Box(
                                modifier =
                                    Modifier
                                        .weight(1f)
                                        .aspectRatio(1f)
                                        .background(
                                            color =
                                                if (isCenter) {
                                                    MaterialTheme.colorScheme.primaryContainer
                                                } else {
                                                    MaterialTheme.colorScheme.surfaceVariant
                                                },
                                            shape = RoundedCornerShape(4.dp),
                                        ),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = if (isCenter) goal.ifEmpty { "목표" } else "실천",
                                    fontFamily = fontFamily,
                                    fontSize = 10.sp,
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
