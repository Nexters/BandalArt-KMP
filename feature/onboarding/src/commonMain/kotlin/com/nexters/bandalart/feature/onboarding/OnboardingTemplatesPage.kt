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

package com.nexters.bandalart.feature.onboarding

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.tooling.preview.Preview
import bandalart.core.designsystem.generated.resources.Res
import bandalart.core.designsystem.generated.resources.bandalart_create_title
import bandalart.core.designsystem.generated.resources.onboarding_template_eating
import bandalart.core.designsystem.generated.resources.onboarding_template_home
import bandalart.core.designsystem.generated.resources.onboarding_template_job
import bandalart.core.designsystem.generated.resources.onboarding_template_money
import bandalart.core.designsystem.generated.resources.onboarding_template_new_year
import bandalart.core.designsystem.generated.resources.onboarding_template_reading
import bandalart.core.designsystem.generated.resources.onboarding_template_routine
import bandalart.core.designsystem.generated.resources.onboarding_template_study
import bandalart.core.designsystem.generated.resources.onboarding_template_travel
import bandalart.core.designsystem.generated.resources.onboarding_template_workout
import bandalart.core.designsystem.generated.resources.onboarding_templates_message
import bandalart.core.designsystem.generated.resources.onboarding_templates_title
import com.nexters.bandalart.core.designsystem.theme.BandalartTheme
import com.nexters.bandalart.core.domain.template.BandalartTemplateCatalog
import com.nexters.bandalart.core.domain.template.BandalartTemplateId
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun OnboardingTemplatesPage(modifier: Modifier = Modifier) {
    Column(
        modifier =
            modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(start = 24.dp, end = 24.dp, top = 50.dp, bottom = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        OnboardingHeading(text = stringResource(Res.string.onboarding_templates_title))
        OnboardingDescription(
            text =
                stringResource(
                    Res.string.onboarding_templates_message,
                    stringResource(Res.string.bandalart_create_title),
                ),
        )

        Surface(
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surfaceVariant,
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                BandalartTemplateCatalog.templates.forEach { template ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = template.profileEmoji,
                            modifier = Modifier.clearAndSetSemantics {},
                            style = MaterialTheme.typography.bodyLarge,
                        )
                        Text(
                            text = stringResource(template.id.onboardingTitle()),
                            color = MaterialTheme.colorScheme.onSurface,
                            style = MaterialTheme.typography.titleSmall,
                        )
                    }
                }
            }
        }
    }
}

private fun BandalartTemplateId.onboardingTitle() =
    when (this) {
        BandalartTemplateId.JOB_PREPARATION_V1 -> Res.string.onboarding_template_job
        BandalartTemplateId.WORKOUT_HABIT_V1 -> Res.string.onboarding_template_workout
        BandalartTemplateId.STUDY_PLAN_V1 -> Res.string.onboarding_template_study
        BandalartTemplateId.MONEY_HABIT_V1 -> Res.string.onboarding_template_money
        BandalartTemplateId.TRAVEL_PLAN_V1 -> Res.string.onboarding_template_travel
        BandalartTemplateId.NEW_YEAR_GOALS_V1 -> Res.string.onboarding_template_new_year
        BandalartTemplateId.HEALTHY_EATING_V1 -> Res.string.onboarding_template_eating
        BandalartTemplateId.READING_HABIT_V1 -> Res.string.onboarding_template_reading
        BandalartTemplateId.HOME_ORGANIZING_V1 -> Res.string.onboarding_template_home
        BandalartTemplateId.DAILY_ROUTINE_V1 -> Res.string.onboarding_template_routine
    }

@Preview
@Composable
private fun OnboardingTemplatesPagePreview() {
    BandalartTheme {
        OnboardingTemplatesPage()
    }
}
