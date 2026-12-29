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

package com.nexters.bandalart.feature.home.ui.bandalart

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import bandalart.core.designsystem.generated.resources.Res
import bandalart.core.designsystem.generated.resources.action_cancel
import bandalart.core.designsystem.generated.resources.routine_settings_reset_confirm
import bandalart.core.designsystem.generated.resources.routine_settings_reset_dialog_message
import com.nexters.bandalart.core.ui.component.BandalartDialogSurface
import com.nexters.bandalart.core.ui.component.BandalartGlassButton
import com.nexters.bandalart.core.ui.component.bandalartDialogContentAlignment
import com.nexters.bandalart.core.ui.component.bandalartDialogDestructiveTextColor
import com.nexters.bandalart.core.ui.component.bandalartDialogTextAlign
import com.nexters.bandalart.core.designsystem.theme.pretendardFontFamily
import org.jetbrains.compose.resources.stringResource
import zone.ien.hig.adaptive.AdaptiveWidget
import zone.ien.hig.adaptive.ExperimentalAdaptiveApi

@OptIn(ExperimentalAdaptiveApi::class)
@Composable
internal fun ResetCompletionsAlertDialog(
    title: String,
    onConfirmClick: () -> Unit,
    onCancelClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Dialog(onDismissRequest = onCancelClick) {
        BandalartDialogSurface {
            Column(
                modifier =
                    modifier
                        .fillMaxWidth()
                        .padding(top = 24.dp),
                horizontalAlignment = bandalartDialogContentAlignment(),
            ) {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = 24.dp),
                )
                Spacer(modifier = Modifier.height(18.dp))
                Text(
                    text = title,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontSize = 20.sp,
                    fontFamily = pretendardFontFamily(),
                    fontWeight = FontWeight.W700,
                    textAlign = bandalartDialogTextAlign(),
                    lineHeight = 30.sp,
                    letterSpacing = (-0.4).sp,
                    modifier = Modifier.padding(horizontal = 24.dp),
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = stringResource(Res.string.routine_settings_reset_dialog_message),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 14.sp,
                    fontFamily = pretendardFontFamily(),
                    fontWeight = FontWeight.W500,
                    textAlign = bandalartDialogTextAlign(),
                    letterSpacing = (-0.28).sp,
                    modifier = Modifier.padding(horizontal = 24.dp),
                )
                Spacer(modifier = Modifier.height(30.dp))
                Row(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    AdaptiveWidget(
                        material = {
                            Button(
                                onClick = onCancelClick,
                                colors =
                                    ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    ),
                                modifier =
                                    Modifier
                                        .weight(1f)
                                        .height(56.dp),
                            ) {
                                Text(
                                    text = stringResource(Res.string.action_cancel),
                                    fontFamily = pretendardFontFamily(),
                                    fontWeight = FontWeight.W600,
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
                                    fontFamily = pretendardFontFamily(),
                                    fontWeight = FontWeight.W600,
                                )
                            }
                        },
                    )
                    Spacer(modifier = Modifier.width(9.dp))
                    // iOS는 네이티브 alert처럼 취소와 같은 유리 버튼에 빨간 글자로 둔다.
                    AdaptiveWidget(
                        material = {
                            Button(
                                onClick = onConfirmClick,
                                modifier =
                                    Modifier
                                        .weight(1f)
                                        .height(56.dp),
                            ) {
                                Text(
                                    text = stringResource(Res.string.routine_settings_reset_confirm),
                                    color = bandalartDialogDestructiveTextColor(Color.Unspecified),
                                    fontFamily = pretendardFontFamily(),
                                    fontWeight = FontWeight.W600,
                                )
                            }
                        },
                        cupertino = {
                            BandalartGlassButton(
                                onClick = onConfirmClick,
                                hazeState = null,
                                modifier =
                                    Modifier
                                        .weight(1f)
                                        .height(56.dp),
                            ) {
                                Text(
                                    text = stringResource(Res.string.routine_settings_reset_confirm),
                                    color = bandalartDialogDestructiveTextColor(Color.Unspecified),
                                    fontFamily = pretendardFontFamily(),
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
