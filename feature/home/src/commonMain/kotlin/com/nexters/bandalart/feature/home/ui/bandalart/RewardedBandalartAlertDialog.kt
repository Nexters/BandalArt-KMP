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

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import bandalart.core.designsystem.generated.resources.Res
import bandalart.core.designsystem.generated.resources.action_cancel
import bandalart.core.designsystem.generated.resources.add_description
import bandalart.core.designsystem.generated.resources.ic_add_circle_outlined
import bandalart.core.designsystem.generated.resources.rewarded_create_dialog_confirm
import bandalart.core.designsystem.generated.resources.rewarded_create_dialog_message
import bandalart.core.designsystem.generated.resources.rewarded_create_dialog_premium
import bandalart.core.designsystem.generated.resources.rewarded_create_dialog_title
import com.nexters.bandalart.core.designsystem.theme.pretendardFontFamily
import com.nexters.bandalart.core.ui.component.bandalartDialogTextAlign
import org.jetbrains.compose.resources.stringResource

@Composable
fun RewardedBandalartAlertDialog(
    onConfirmClick: () -> Unit,
    onCancelClick: () -> Unit,
    modifier: Modifier = Modifier,
    premiumPrice: String? = null,
    onPurchasePremiumClick: () -> Unit = {},
) {
    BandalartActionAlertDialog(
        icon = Res.drawable.ic_add_circle_outlined,
        iconContentDescription = stringResource(Res.string.add_description),
        title = stringResource(Res.string.rewarded_create_dialog_title),
        message = stringResource(Res.string.rewarded_create_dialog_message),
        confirmLabel = stringResource(Res.string.rewarded_create_dialog_confirm),
        cancelLabel = stringResource(Res.string.action_cancel),
        onConfirmClick = onConfirmClick,
        onCancelClick = onCancelClick,
        modifier = modifier,
        // 스토어가 가격을 알려 준 플랫폼에서만 광고 대신 평생권을 고를 수 있다.
        content =
            premiumPrice?.let { price ->
                {
                    Text(
                        text = stringResource(Res.string.rewarded_create_dialog_premium, price),
                        color = MaterialTheme.colorScheme.primary,
                        fontSize = 15.sp,
                        fontFamily = pretendardFontFamily(),
                        fontWeight = FontWeight.W600,
                        textAlign = bandalartDialogTextAlign(),
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .clickable(onClick = onPurchasePremiumClick)
                                .wrapContentHeight(Alignment.CenterVertically)
                                .padding(vertical = 8.dp),
                    )
                }
            },
    )
}
