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

package com.nexters.bandalart.core.database.entity

import androidx.room3.ColumnInfo
import androidx.room3.Entity
import androidx.room3.PrimaryKey

// 반다라트 메인 테이블
@Entity(tableName = "bandalarts")
data class BandalartDBEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id")
    val id: Long? = null,
    @ColumnInfo(name = "mainColor")
    val mainColor: String = "#FF3FFFBA",
    @ColumnInfo(name = "subColor")
    val subColor: String = "#FF111827",
    @ColumnInfo(name = "profileEmoji")
    val profileEmoji: String? = null,
    @ColumnInfo(name = "title")
    val title: String? = null,
    @ColumnInfo(name = "description")
    val description: String? = null,
    @ColumnInfo(name = "dueDate")
    val dueDate: String? = null,
    @ColumnInfo(name = "isCompleted")
    val isCompleted: Boolean = false,
    @ColumnInfo(name = "completionRatio")
    val completionRatio: Int = 0,
    @ColumnInfo(name = "dailyResetEnabled", defaultValue = "0")
    val dailyResetEnabled: Boolean = false,
    @ColumnInfo(name = "lastDailyResetDate")
    val lastDailyResetDate: String? = null,
    @ColumnInfo(name = "completionResetSyncPending", defaultValue = "0")
    val completionResetSyncPending: Boolean = false,
)
