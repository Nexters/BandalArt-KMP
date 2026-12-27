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

package com.nexters.bandalart.core.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.core.okio.WebLocalStorage
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.PreferencesSerializer

actual class BandalartDataStoreFactory {
    actual fun createBandalartDataStore(): DataStore<Preferences> = createDataStore(BANDALART_DATA_STORE_FILE_NAME)

    actual fun createInAppUpdateDataStore(): DataStore<Preferences> = createDataStore(IN_APP_UPDATE_DATA_STORE_FILE_NAME)

    // createWithPath는 앱을 닫으면 지워지는 sessionStorage에 저장한다.
    private fun createDataStore(name: String): DataStore<Preferences> =
        PreferenceDataStoreFactory.create(storage = WebLocalStorage(serializer = PreferencesSerializer, name = name))
}
