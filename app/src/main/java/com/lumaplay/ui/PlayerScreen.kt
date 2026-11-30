package com.lumaplay.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.media3.common.MediaItem
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DefaultDataSource
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import com.lumaplay.LumaPlayApp
import com.lumaplay.PlaybackBridge
import com.lumaplay.data.PlaybackReporter
import com.lumaplay.player.LumaPlayer

@UnstableApi
@Composable
fun PlayerScreen(
    app: LumaPlayApp,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val streamUrl = PlaybackBridge.pendingUrl
    val title = PlaybackBridge.pendingTitle
    val itemId = PlaybackBridge.pendingItemId

    val player = remember {
        val http = DefaultHttpDataSource.Factory()
            .setUserAgent("LumaPlay/1.0")
            .setAllowCrossProtocolRedirects(true)
        val ds = DefaultDataSource.Factory(context, http)
        ExoPlayer.Builder(context)
            .setMediaSourceFactory(DefaultMediaSourceFactory(ds))
            .build()
    }

    val reporter = remember { PlaybackReporter(player, app.emby, itemId, "") }

    DisposableEffect(Unit) {
        if (streamUrl.isNotEmpty()) {
            player.setMediaItem(MediaItem.fromUri(streamUrl))
            player.prepare()
            player.playWhenReady = true
            reporter.start()
        }
        onDispose {
            reporter.stop()
            player.release()
        }
    }

    androidx.compose.foundation.layout.Box(
        Modifier.fillMaxSize().background(Color.Black)
    ) {
        LumaPlayer(
            player = player,
            title = title,
            onBack = onBack,
            onEvent = { reporter.onEvent(it) }
        )
    }
}