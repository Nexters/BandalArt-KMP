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

import androidx.room3.ConstructedBy
import androidx.room3.Database
import androidx.room3.RoomDatabase
import com.nexters.bandalart.core.database.entity.BandalartCellDBEntity
import com.nexters.bandalart.core.database.entity.BandalartDBEntity
import com.nexters.bandalart.core.database.entity.CellCompletionRecordDBEntity

@Database(
    entities = [
        BandalartDBEntity::class,
        BandalartCellDBEntity::class,
        CellCompletionRecordDBEntity::class,
    ],
    version = 3,
)
@ConstructedBy(BandalartDatabaseConstructor::class)
abstract class BandalartDatabase : RoomDatabase() {
    abstract val bandalartDao: BandalartDao

    companion object {
        const val DB_NAME = "bandalart.db"
    }
}
