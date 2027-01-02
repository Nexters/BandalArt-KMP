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
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.nexters.bandalart.core.ui.component.BandalartDialogSurface
import com.nexters.bandalart.core.ui.component.BandalartGlassButton
import com.nexters.bandalart.core.ui.component.bandalartDialogContentAlignment
import com.nexters.bandalart.core.ui.component.bandalartDialogTextAlign
import com.nexters.bandalart.core.designsystem.theme.pretendardFontFamily
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.vectorResource
import zone.ien.hig.adaptive.AdaptiveWidget
import zone.ien.hig.adaptive.ExperimentalAdaptiveApi

@OptIn(ExperimentalAdaptiveApi::class)
@Composable
fun BandalartActionAlertDialog(
    icon: DrawableResource?,
    iconContentDescription: String?,
    title: String,
    message: String?,
    confirmLabel: String,
    cancelLabel: String,
    onConfirmClick: () -> Unit,
    onCancelClick: () -> Unit,
    modifier: Modifier = Modifier,
    confirmEnabled: Boolean = true,
    content: (@Composable () -> Unit)? = null,
) {
    val scrollState = rememberScrollState()
    val contentAlignment = bandalartDialogContentAlignment()
    val textAlign = bandalartDialogTextAlign()

    Dialog(onDismissRequest = onCancelClick) {
        BandalartDialogSurface {
            Column(
                modifier =
                    modifier
                        .fillMaxWidth()
                        .then(
                            if (content == null) {
                                Modifier
                            } else {
                                Modifier.verticalScroll(scrollState)
                            },
                        ).padding(top = 24.dp),
            ) {
                if (icon != null) {
                    Icon(
                        imageVector = vectorResource(icon),
                        contentDescription = iconContentDescription,
                        modifier =
                            Modifier
                                .align(contentAlignment)
                                .padding(horizontal = 24.dp)
                                .size(28.dp),
                        tint = MaterialTheme.colorScheme.primary,
                    )
                    Spacer(modifier = Modifier.height(18.dp))
                }
                Text(
                    text = title,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontSize = 20.sp,
                    fontFamily = pretendardFontFamily(),
                    fontWeight = FontWeight.W700,
                    modifier =
                        Modifier
                            .align(contentAlignment)
                            .padding(horizontal = 24.dp),
                    textAlign = textAlign,
                    lineHeight = 30.sp,
                    letterSpacing = (-0.4).sp,
                )
                if (!message.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = message,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 14.sp,
                        fontFamily = pretendardFontFamily(),
                        fontWeight = FontWeight.W500,
                        modifier =
                            Modifier
                                .align(contentAlignment)
                                .padding(horizontal = 24.dp),
                        textAlign = textAlign,
                        lineHeight = 21.sp,
                        letterSpacing = (-0.28).sp,
                    )
                }
                if (content != null) {
                    Spacer(modifier = Modifier.height(24.dp))
                    Box(modifier = Modifier.padding(horizontal = 24.dp)) {
                        content()
                    }
                }
                Spacer(modifier = Modifier.height(30.dp))
                Row(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp),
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
                                    text = cancelLabel,
                                    fontSize = 16.sp,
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
                                    text = cancelLabel,
                                    fontSize = 16.sp,
                                    fontFamily = pretendardFontFamily(),
                                    fontWeight = FontWeight.W600,
                                )
                            }
                        },
                    )
                    Spacer(modifier = Modifier.width(9.dp))
                    // iOS는 네이티브 alert처럼 취소와 같은 유리 버튼으로 둔다.
                    AdaptiveWidget(
                        material = {
                            Button(
                                modifier =
                                    Modifier
                                        .weight(1f)
                                        .height(56.dp),
                                onClick = onConfirmClick,
                                enabled = confirmEnabled,
                                colors =
                                    ButtonColors(
                                        containerColor = MaterialTheme.colorScheme.primary,
                                        contentColor = MaterialTheme.colorScheme.onPrimary,
                                        disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                                        disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    ),
                            ) {
                                Text(
                                    text = confirmLabel,
                                    fontSize = 16.sp,
                                    fontFamily = pretendardFontFamily(),
                                    fontWeight = FontWeight.W600,
                                    textAlign = TextAlign.Center,
                                )
                            }
                        },
                        cupertino = {
                            BandalartGlassButton(
                                onClick = onConfirmClick,
                                enabled = confirmEnabled,
                                hazeState = null,
                                modifier =
                                    Modifier
                                        .weight(1f)
                                        .height(56.dp),
                            ) {
                                Text(
                                    text = confirmLabel,
                                    fontSize = 16.sp,
                                    fontFamily = pretendardFontFamily(),
                                    fontWeight = FontWeight.W600,
                                    textAlign = TextAlign.Center,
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
