/*
 * Copyright 2026 Bun Monyoudom
 * https://github.com/oudombun
 * SPDX-License-Identifier: Apache-2.0
 */

package com.oudombun.focusflow.core.datastore

import androidx.datastore.core.CorruptionException
import androidx.datastore.core.Serializer
import com.oudombun.focusflow.core.model.ActiveTimerSnapshot
import com.oudombun.focusflow.core.model.UserSettings
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import java.io.InputStream
import java.io.OutputStream

@Serializable
data class FocusPreferencesPayload(
    val settings: UserSettings = UserSettings(),
    val activeTimer: ActiveTimerSnapshot = ActiveTimerSnapshot(),
)

object FocusPreferencesJsonSerializer : Serializer<FocusPreferencesPayload> {

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    override val defaultValue: FocusPreferencesPayload = FocusPreferencesPayload()

    override suspend fun readFrom(input: InputStream): FocusPreferencesPayload {
        return try {
            val raw = input.readBytes().decodeToString()
            if (raw.isBlank()) defaultValue else json.decodeFromString(serializer(), raw)
        } catch (e: SerializationException) {
            throw CorruptionException("Unable to deserialize FocusPreferencesPayload", e)
        }
    }

    override suspend fun writeTo(t: FocusPreferencesPayload, output: OutputStream) {
        val encoded = json.encodeToString(serializer(), t).encodeToByteArray()
        output.write(encoded)
    }

    private fun serializer() = FocusPreferencesPayload.serializer()
}
