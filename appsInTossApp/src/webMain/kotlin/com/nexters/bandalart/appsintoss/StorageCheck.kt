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

package com.nexters.bandalart.appsintoss

import com.nexters.bandalart.core.database.BandalartDatabaseFactory
import com.nexters.bandalart.core.database.addBandalartMigrations
import com.nexters.bandalart.core.datastore.BandalartDataStore
import com.nexters.bandalart.core.datastore.BandalartDataStoreFactory
import kotlin.coroutines.cancellation.CancellationException

/** 열 때마다 반다라트를 하나 추가한다. 앱을 닫았다 열어 개수가 늘고 이전 설정 값이 보이면 저장이 유지된 것이다. */
internal suspend fun checkStorage(): String =
    runCatching {
        val database = BandalartDatabaseFactory(createSQLiteDriver()).create().addBandalartMigrations().build()
        val dataStore = BandalartDataStore(BandalartDataStoreFactory().createBandalartDataStore())
        val previousId = dataStore.getRecentBandalartId()
        val newId = database.bandalartDao.createEmptyBandalart()
        dataStore.setRecentBandalartId(newId)
        val bandalartCount = database.bandalartDao.getAllBandalarts().size
        val cellCount = database.bandalartDao.getAllCells().size
        "저장 확인: 반다라트 ${bandalartCount}개, 셀 ${cellCount}개, 이전 설정 값 $previousId"
    }.getOrElse { exception ->
        if (exception is CancellationException) throw exception
        "저장 실패: ${exception.message}"
    }
