/*
 * Copyright 2026 Bun Monyoudom
 * https://github.com/oudombun
 * SPDX-License-Identifier: Apache-2.0
 */

package com.oudombun.focusflow.core.datastore

import android.content.Context
import com.google.crypto.tink.Aead
import com.google.crypto.tink.KeyTemplates
import com.google.crypto.tink.RegistryConfiguration
import com.google.crypto.tink.aead.AeadConfig
import com.google.crypto.tink.integration.android.AndroidKeysetManager
import java.security.GeneralSecurityException

object TinkAeadProvider {

    private const val KEYSET_NAME = "focusflow_datastore_keyset"
    private const val PREF_FILE_NAME = "focusflow_tink_keyset_prefs"
    private const val MASTER_KEY_URI = "android-keystore://focusflow_datastore_master_key"

    fun create(context: Context): Aead {
        AeadConfig.register()
        return try {
            buildAead(context)
        } catch (_: GeneralSecurityException) {
            context.deleteSharedPreferences(PREF_FILE_NAME)
            buildAead(context)
        }
    }

    private fun buildAead(context: Context): Aead {
        val keysetHandle = AndroidKeysetManager.Builder()
            .withSharedPref(context, KEYSET_NAME, PREF_FILE_NAME)
            .withKeyTemplate(KeyTemplates.get("AES256_GCM"))
            .withMasterKeyUri(MASTER_KEY_URI)
            .build()
            .keysetHandle
        return keysetHandle.getPrimitive(RegistryConfiguration.get(), Aead::class.java)
    }
}
