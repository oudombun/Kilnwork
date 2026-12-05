/*
 * Copyright 2026 Bun Monyoudom
 * https://github.com/oudombun
 * SPDX-License-Identifier: Apache-2.0
 */

package com.oudombun.focusflow.core.datastore.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.core.FileStorage
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.dataStoreFile
import androidx.datastore.tink.AeadSerializer
import com.google.crypto.tink.Aead
import com.oudombun.focusflow.core.common.Dispatcher
import com.oudombun.focusflow.core.common.FocusDispatchers
import com.oudombun.focusflow.core.datastore.FocusPreferencesJsonSerializer
import com.oudombun.focusflow.core.datastore.FocusPreferencesPayload
import com.oudombun.focusflow.core.datastore.TinkAeadProvider
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.SupervisorJob
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DataStoreModule {

    private const val DATASTORE_FILE_NAME = "focusflow_secure_prefs.json.enc"
    private val ASSOCIATED_DATA = "focusflow_prefs_v1".encodeToByteArray()

    @Provides
    @Singleton
    fun providesTinkAead(
        @ApplicationContext context: Context,
    ): Aead = TinkAeadProvider.create(context)

    @Provides
    @Singleton
    fun providesEncryptedPreferencesDataStore(
        @ApplicationContext context: Context,
        aead: Aead,
        @Dispatcher(FocusDispatchers.IO) ioDispatcher: CoroutineDispatcher,
    ): DataStore<FocusPreferencesPayload> {
        return DataStore.Builder(
            storage = FileStorage(
                serializer = AeadSerializer(
                    aead = aead,
                    wrappedSerializer = FocusPreferencesJsonSerializer,
                    associatedData = ASSOCIATED_DATA,
                ),
                produceFile = { context.dataStoreFile(DATASTORE_FILE_NAME) },
            ),
            context = ioDispatcher + SupervisorJob(),
        )
            .setCorruptionHandler(
                ReplaceFileCorruptionHandler { FocusPreferencesPayload() }
            )
            .build()
    }
}
