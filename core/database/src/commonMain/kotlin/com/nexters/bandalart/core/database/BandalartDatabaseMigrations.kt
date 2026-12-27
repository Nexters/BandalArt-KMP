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

import androidx.room3.RoomDatabase
import androidx.room3.migration.Migration
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.async.executeSQL

val BANDALART_MIGRATION_1_2 =
    object : Migration(1, 2) {
        override suspend fun migrate(connection: SQLiteConnection) {
            connection.executeSQL(
                "ALTER TABLE `bandalarts` ADD COLUMN `dailyResetEnabled` INTEGER NOT NULL DEFAULT 0",
            )
            connection.executeSQL(
                "ALTER TABLE `bandalarts` ADD COLUMN `lastDailyResetDate` TEXT DEFAULT NULL",
            )
            connection.executeSQL(
                "ALTER TABLE `bandalarts` ADD COLUMN `completionResetSyncPending` INTEGER NOT NULL DEFAULT 0",
            )
        }
    }

val BANDALART_MIGRATION_2_3 =
    object : Migration(2, 3) {
        override suspend fun migrate(connection: SQLiteConnection) {
            connection.executeSQL(
                "CREATE TABLE IF NOT EXISTS `cell_completion_records` (" +
                    "`id` INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "`bandalartId` INTEGER NOT NULL, " +
                    "`cellId` INTEGER NOT NULL, " +
                    "`completedDate` TEXT NOT NULL, " +
                    "`completedAt` INTEGER NOT NULL)",
            )
            connection.executeSQL(
                "CREATE UNIQUE INDEX IF NOT EXISTS `index_cell_completion_records_cellId_completedDate` " +
                    "ON `cell_completion_records` (`cellId`, `completedDate`)",
            )
            connection.executeSQL(
                "CREATE INDEX IF NOT EXISTS `index_cell_completion_records_completedDate` " +
                    "ON `cell_completion_records` (`completedDate`)",
            )
        }
    }

fun RoomDatabase.Builder<BandalartDatabase>.addBandalartMigrations(): RoomDatabase.Builder<BandalartDatabase> =
    addMigrations(BANDALART_MIGRATION_1_2, BANDALART_MIGRATION_2_3)
