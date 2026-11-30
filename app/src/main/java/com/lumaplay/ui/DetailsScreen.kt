package com.lumaplay.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.tv.material3.Button
import androidx.tv.material3.Text
import com.lumaplay.LumaPlayApp
import com.lumaplay.PlaybackBridge
import com.lumaplay.data.EmbyItem
import kotlinx.coroutines.launch

@Composable
fun DetailsScreen(
    app: LumaPlayApp,
    itemId: String,
    onBack: () -> Unit,
    onPlay: () -> Unit
) {
    var item by remember { mutableStateOf<EmbyItem?>(null) }
    var loading by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(itemId) {
        val list = app.emby.fetchLibrary()
        item = list.firstOrNull { it.id == itemId }
    }

    Column(Modifier.fillMaxSize().background(Color(0xFF08090C)).padding(48.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Button(onClick = onBack) { Text("返回") }
            Spacer(Modifier.width(24.dp))
            Text(item?.name ?: "加载中…", color = Color.White, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(32.dp))
        item?.overview?.let {
            Text(it, color = Color(0xFFB0B3BC))
            Spacer(Modifier.height(24.dp))
        }
        val resume = item?.userData?.playbackPositionTicks ?: 0L
        val label = if (resume > 0) "继续观看" else "播放"
        Button(onClick = {
            if (loading) return@Button
            loading = true
            scope.launch {
                val url = app.emby.fetchPlaybackUrl(itemId)
                loading = false
                if (!url.isNullOrEmpty()) {
                    PlaybackBridge.pendingUrl = url
                    PlaybackBridge.pendingTitle = item?.name ?: ""
                    PlaybackBridge.pendingItemId = itemId
                    onPlay()
                }
            }
        }) {
            Text(if (loading) "准备中…" else label)
        }
    }
}