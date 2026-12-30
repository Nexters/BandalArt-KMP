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
import androidx.sqlite.driver.AndroidSQLiteDriver
import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.robolectric.annotation.Config
import tech.apter.junit.jupiter.robolectric.RobolectricExtension
import java.io.File

@ExtendWith(RobolectricExtension::class)
@Config(sdk = [35])
@DisplayName("Room 2.7.2로 만든 DB를 Room 3로 열기")
class ExistingDatabaseCompatibilityTest {
    private lateinit var context: Context

    @BeforeEach
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
    }

    @AfterEach
    fun cleanUp() {
        context.deleteDatabase(DATABASE_NAME)
    }

    @Test
    fun versionThreeFileKeepsEveryRowAndAcceptsNewOnes() =
        runTest {
            val file = databaseFile()
            checkNotNull(javaClass.getResourceAsStream("/room-2.7.2-version-3.db")).use { input ->
                file.outputStream().use(input::copyTo)
            }

            openDatabase { dao ->
                val bandalart = dao.getBandalart(1L)
                assertEquals("🎯", bandalart.profileEmoji)
                assertEquals("기존 목표", bandalart.title)
                assertTrue(bandalart.dailyResetEnabled)
                assertEquals("2026-12-01", bandalart.lastDailyResetDate)

                val tasks = dao.getChildCells(2L)
                assertEquals(listOf("걷기", "달리기"), tasks.mapNotNull { it.title })
                assertEquals("30분", tasks.first().description)
                assertTrue(tasks.first().isCompleted)
                assertFalse(tasks[1].isCompleted)
                assertEquals(listOf("2026-12-01"), dao.getCompletedDates())

                dao.updateBandalart(bandalart.copy(title = "바꾼 목표"))
            }
            // 다시 열어도 같은 파일에 저장돼 있어야 한다.
            openDatabase { dao -> assertEquals("바꾼 목표", dao.getBandalart(1L).title) }
        }

    @Test
    fun versionOneFileKeepsRows() = assertOldVersionKeepsRows(version = 1)

    @Test
    fun versionTwoFileKeepsRows() = assertOldVersionKeepsRows(version = 2)

    private fun assertOldVersionKeepsRows(version: Int) =
        runTest {
            createDatabaseFromExportedSchema(version)

            openDatabase { dao ->
                assertEquals("기존 목표", dao.getBandalart(1L).title)
                assertEquals(listOf("걷기"), dao.getChildCells(2L).map { it.title })
                assertEquals(emptyList<String>(), dao.getCompletedDates())
            }
        }

    /** 당시 스키마 JSON의 SQL로 만들어 식별 해시까지 실제 앱 파일과 같게 한다. */
    private fun createDatabaseFromExportedSchema(version: Int) {
        val schema =
            Json
                .parseToJsonElement(File("schemas/${BandalartDatabase::class.java.name}/$version.json").readText())
                .jsonObject
                .getValue("database")
                .jsonObject
        context.openOrCreateDatabase(DATABASE_NAME, Context.MODE_PRIVATE, null).use { database ->
            schema.getValue("entities").jsonArray.map { it.jsonObject }.forEach { entity ->
                val tableName = entity.getValue("tableName").jsonPrimitive.content
                val indices = entity["indices"]?.jsonArray.orEmpty().map { it.jsonObject }
                (listOf(entity) + indices).forEach {
                    database.execSQL(
                        it
                            .getValue("createSql")
                            .jsonPrimitive.content
                            .replace("\${TABLE_NAME}", tableName)
                    )
                }
            }
            schema.getValue("setupQueries").jsonArray.forEach { database.execSQL(it.jsonPrimitive.content) }
            database.execSQL(
                "INSERT INTO bandalarts (id, mainColor, subColor, title, isCompleted, completionRatio" +
                    (if (version >= 2) ", dailyResetEnabled, completionResetSyncPending" else "") +
                    ") VALUES (1, '#3FFFBA', '#111827', '기존 목표', 0, 0" + (if (version >= 2) ", 0, 0" else "") + ")",
            )
            listOf("1, 1, '기존 목표', 0, NULL", "2, 1, '운동', 0, 1", "3, 1, '걷기', 0, 2").forEach {
                database.execSQL("INSERT INTO bandalart_cells (id, bandalartId, title, isCompleted, parentId) VALUES ($it)")
            }
            database.version = version
        }
    }

    private suspend fun openDatabase(block: suspend (BandalartDao) -> Unit) {
        val database =
            Room
                .databaseBuilder(context, BandalartDatabase::class.java, databaseFile().absolutePath)
                .addBandalartMigrations()
                .setDriver(AndroidSQLiteDriver())
                .build()
        try {
            block(database.bandalartDao)
        } finally {
            database.close()
        }
    }

    private fun databaseFile(): File = context.getDatabasePath(DATABASE_NAME).also { it.parentFile?.mkdirs() }

    private companion object {
        const val DATABASE_NAME = "existing-database-test"
    }
}
