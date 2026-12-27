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

package com.nexters.bandalart.core.database

import androidx.room3.Room
import androidx.room3.RoomDatabase
import androidx.sqlite.SQLiteDriver

/** SQLite를 돌리는 워커 파일은 앱 번들에 있어 드라이버를 앱에서 받는다. */
actual class BandalartDatabaseFactory(
    private val driver: SQLiteDriver
) {
    actual fun create(): RoomDatabase.Builder<BandalartDatabase> =
        Room
            .databaseBuilder<BandalartDatabase>(name = "/${BandalartDatabase.DB_NAME}")
            .setDriver(driver)
            // 워커의 저장 방식은 WAL과 동시 연결을 지원하지 않는다.
            .setJournalMode(RoomDatabase.JournalMode.TRUNCATE)
            .setSingleConnectionPool()
}
