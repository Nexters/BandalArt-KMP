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

package com.nexters.bandalart.core.database

import android.content.Context
import androidx.room3.Room
import androidx.room3.RoomDatabase
import androidx.sqlite.driver.bundled.BundledSQLiteDriver

actual class BandalartDatabaseFactory(
    private val context: Context
) {
    actual fun create(): RoomDatabase.Builder<BandalartDatabase> {
        val appContext = context.applicationContext
        val dbFile = appContext.getDatabasePath(ANDROID_BANDALART_DATABASE_NAME)

        return Room
            .databaseBuilder<BandalartDatabase>(
                context = appContext,
                name = dbFile.absolutePath
            ).setDriver(BundledSQLiteDriver())
    }
}

internal const val ANDROID_BANDALART_DATABASE_NAME = "bandalart_database"
