package com.lumaplay.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import java.util.UUID

private val Context.ds by preferencesDataStore("luma_settings")

class AppSettings(private val ctx: Context) {
    val deviceId: String by lazy {
        val existing = getSync("device_id", "")
        if (existing.isNotEmpty()) existing
        else UUID.randomUUID().toString().also { putSync("device_id", it) }
    }
    fun getSync(key: String, default: String): String = runBlocking {
        ctx.ds.data.first().let { it[stringPreferencesKey(key)] ?: default }
    }
    fun putSync(key: String, value: String) = runBlocking {
        ctx.ds.edit { it[stringPreferencesKey(key)] = value }
    }
    suspend fun ensureLoaded() { ctx.ds.data.first() }
}