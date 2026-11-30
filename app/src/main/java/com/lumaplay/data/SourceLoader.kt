package com.lumaplay.data

import android.util.Base64
import com.google.gson.Gson
import com.google.gson.JsonObject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.concurrent.TimeUnit

data class TvBoxSource(
    val key: String,
    val name: String,
    val type: Int,
    val api: String,
    val searchable: Boolean = true
)

class SourceLoader {
    private val client = OkHttpClient.Builder()
        .followRedirects(true)
        .followSslRedirects(true)
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .build()

    private val gson = Gson()

    suspend fun loadRaw(url: String): JsonObject? = withContext(Dispatchers.IO) {
        val req = Request.Builder()
            .url(url)
            .header("User-Agent", "okhttp/3.12.13")
            .build()
        val bytes = client.newCall(req).execute().use { resp ->
            if (!resp.isSuccessful) return@withContext null
            resp.body?.bytes()
        } ?: return@withContext null
        val text = decode(bytes) ?: return@withContext null
        runCatching { gson.fromJson(text, JsonObject::class.java) }.getOrNull()
    }

    suspend fun loadSources(url: String): List<TvBoxSource> {
        val root = loadRaw(url) ?: return emptyList()
        val sites = root.getAsJsonArray("sites") ?: return emptyList()
        return sites.mapNotNull { el ->
            val o = el.asJsonObject
            val key = o.get("key")?.asString ?: return@mapNotNull null
            val name = o.get("name")?.asString ?: key
            val type = o.get("type")?.asInt ?: 4
            val api = o.get("api")?.asString ?: ""
            val searchable = o.get("searchable")?.asInt ?: 1
            TvBoxSource(key, name, type, api, searchable == 1)
        }
    }

    private fun decode(bytes: ByteArray): String? {
        if (bytes.isEmpty()) return null
        val head = bytes[0].toInt().toChar()
        if (head == '{' || head == '[') return stripComments(String(bytes, Charsets.UTF_8))
        val raw = String(bytes, Charsets.ISO_8859_1)
        val marker = raw.indexOf("**")
        if (marker >= 0 && marker < raw.length - 2) {
            val payload = raw.substring(marker + 2).trim()
            for (off in 0..10) {
                if (off >= payload.length) break
                decodeB64(payload.substring(off))?.let { return stripComments(it) }
            }
        }
        decodeB64(raw.trim())?.let { return stripComments(it) }
        return null
    }

    private fun decodeB64(text: String): String? = try {
        val cleaned = text.replace(Regex("[^A-Za-z0-9+/=]"), "")
        if (cleaned.length < 8) null
        else String(Base64.decode(cleaned, Base64.DEFAULT), Charsets.UTF_8).takeIf { it.contains("{") }
    } catch (_: Exception) { null }

    private fun stripComments(json: String): String {
        val noBlock = json.replace(Regex("/\\*.*?\\*/", RegexOption.DOT_MATCHES_ALL), "")
        return noBlock.lines().filterNot { it.trimStart().startsWith("//") }.joinToString("\n").trim()
    }
}