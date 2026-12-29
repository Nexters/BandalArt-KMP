/*
 * Copyright 2025 easyhooon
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

package com.nexters.bandalart.feature.home.ui.bandalart

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import bandalart.core.designsystem.generated.resources.Res
import bandalart.core.designsystem.generated.resources.action_cancel
import bandalart.core.designsystem.generated.resources.action_delete
import bandalart.core.designsystem.generated.resources.delete_description
import bandalart.core.designsystem.generated.resources.ic_delete
import com.nexters.bandalart.core.ui.component.BandalartDialogSurface
import com.nexters.bandalart.core.ui.component.BandalartGlassButton
import com.nexters.bandalart.core.ui.component.bandalartDialogContentAlignment
import com.nexters.bandalart.core.ui.component.bandalartDialogDestructiveTextColor
import com.nexters.bandalart.core.ui.component.bandalartDialogTextAlign
import com.nexters.bandalart.core.designsystem.theme.BandalartTheme
import org.jetbrains.compose.resources.stringResource
import zone.ien.hig.adaptive.AdaptiveWidget
import zone.ien.hig.adaptive.ExperimentalAdaptiveApi
import org.jetbrains.compose.resources.vectorResource
import androidx.compose.ui.tooling.preview.Preview

@OptIn(ExperimentalAdaptiveApi::class)
@Composable
fun BandalartDeleteAlertDialog(
    title: String,
    message: String?,
    onDeleteClick: () -> Unit,
    onCancelClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val contentAlignment = bandalartDialogContentAlignment()
    val textAlign = bandalartDialogTextAlign()
    // 왼쪽 정렬(iOS)일 때만 가장자리 여백을 준다. 가운데 정렬(Android)은 기존 줄바꿈 폭을 유지한다.
    val textModifier =
        if (contentAlignment == Alignment.Start) Modifier.padding(horizontal = 24.dp) else Modifier
    Dialog(onDismissRequest = { onCancelClick() }) {
        BandalartDialogSurface {
            Column(
                modifier =
                    modifier
                        .fillMaxWidth()
                        .padding(top = 24.dp),
            ) {
                Icon(
                    imageVector = vectorResource(Res.drawable.ic_delete),
                    contentDescription = stringResource(Res.string.delete_description),
                    modifier =
                        Modifier
                            .align(contentAlignment)
                            .padding(horizontal = 24.dp)
                            .height(28.dp),
                    tint = Color.Unspecified,
                )
                Spacer(modifier = Modifier.height(18.dp))
                Text(
                    text = title,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.W700,
                    modifier = Modifier.align(contentAlignment).then(textModifier),
                    textAlign = textAlign,
                    lineHeight = 30.sp,
                    letterSpacing = (-0.4).sp,
                )
                if (message != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = message,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.W500,
                        modifier = Modifier.align(contentAlignment).then(textModifier),
                        textAlign = textAlign,
                        letterSpacing = (-0.28).sp,
                    )
                }
                Spacer(modifier = Modifier.height(30.dp))
                Row(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp)
                            .align(Alignment.CenterHorizontally),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    AdaptiveWidget(
                        material = {
                            Button(
                                modifier =
                                    Modifier
                                        .weight(1f)
                                        .height(56.dp),
                                onClick = onCancelClick,
                                colors =
                                    ButtonColors(
                                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                                        disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    ),
                            ) {
                                Text(
                                    text = stringResource(Res.string.action_cancel),
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.W600,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        },
                        cupertino = {
                            BandalartGlassButton(
                                onClick = onCancelClick,
                                hazeState = null,
                                modifier =
                                    Modifier
                                        .weight(1f)
                                        .height(56.dp),
                            ) {
                                Text(
                                    text = stringResource(Res.string.action_cancel),
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.W600,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        },
                    )
                    Spacer(modifier = Modifier.width(9.dp))
                    // iOS는 네이티브 alert처럼 취소와 같은 유리 버튼에 빨간 글자로 둔다.
                    AdaptiveWidget(
                        material = {
                            Button(
                                modifier =
                                    Modifier
                                        .weight(1f)
                                        .height(56.dp),
                                onClick = onDeleteClick,
                                colors =
                                    ButtonColors(
                                        containerColor = MaterialTheme.colorScheme.primary,
                                        contentColor = MaterialTheme.colorScheme.onPrimary,
                                        disabledContainerColor = MaterialTheme.colorScheme.primary,
                                        disabledContentColor = MaterialTheme.colorScheme.onPrimary,
                                    ),
                            ) {
                                Text(
                                    text = stringResource(Res.string.action_delete),
                                    color = bandalartDialogDestructiveTextColor(MaterialTheme.colorScheme.onPrimary),
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.W600,
                                )
                            }
                        },
                        cupertino = {
                            BandalartGlassButton(
                                onClick = onDeleteClick,
                                hazeState = null,
                                modifier =
                                    Modifier
                                        .weight(1f)
                                        .height(56.dp),
                            ) {
                                Text(
                                    text = stringResource(Res.string.action_delete),
                                    color = bandalartDialogDestructiveTextColor(MaterialTheme.colorScheme.onPrimary),
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.W600,
                                )
                            }
                        },
                    )
                }
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }
}

// @ComponentPreview
@Preview
@Composable
private fun BandalartDeleteAlertDialogPreview() {
    BandalartTheme {
        BandalartDeleteAlertDialog(
            title = "반다라트를 삭제하시겠어요?",
            message = "삭제한 반다라트는 다시 복구할 수 없어요.",
            onDeleteClick = {},
            onCancelClick = {},
        )
    }
}
