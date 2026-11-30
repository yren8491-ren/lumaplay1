package com.lumaplay.player

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.Icon
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.media3.common.C
import androidx.media3.common.Player
import androidx.media3.common.TrackSelectionOverride
import androidx.media3.common.Tracks
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.compose.PlayerSurface
import androidx.tv.material3.Button
import androidx.tv.material3.Text

data class TrackOption(val label: String, val group: Tracks.Group, val index: Int, val supported: Boolean)

@UnstableApi
@Composable
fun LumaPlayer(
    player: ExoPlayer,
    title: String,
    onBack: () -> Unit,
    onEvent: (String) -> Unit = {}
) {
    var audioTracks by remember { mutableStateOf<List<TrackOption>>(emptyList()) }
    var subtitleTracks by remember { mutableStateOf<List<TrackOption>>(emptyList()) }

    DisposableEffect(player) {
        val listener = object : Player.Listener {
            override fun onTracksChanged(tracks: Tracks) {
                val a = mutableListOf<TrackOption>()
                val s = mutableListOf<TrackOption>()
                tracks.groups.forEach { g ->
                    for (i in 0 until g.length) {
                        val f = g.getTrackFormat(i)
                        val label = f.label ?: f.language ?: "轨道 ${i + 1}"
                        val opt = TrackOption(label, g, i, g.isTrackSupported(i))
                        when (g.type) {
                            C.TRACK_TYPE_AUDIO -> a += opt
                            C.TRACK_TYPE_TEXT -> s += opt
                        }
                    }
                }
                audioTracks = a
                subtitleTracks = s
            }
            override fun onIsPlayingChanged(isPlaying: Boolean) {
                onEvent(if (isPlaying) "Unpause" else "Pause")
            }
        }
        player.addListener(listener)
        onDispose { player.removeListener(listener) }
    }

    Box(Modifier.fillMaxSize().background(Color.Black)) {
        PlayerSurface(player = player, modifier = Modifier.fillMaxSize())
        Box(Modifier.fillMaxSize().background(
            Brush.verticalGradient(listOf(
                Color.Black.copy(alpha = 0.7f), Color.Transparent, Color.Black.copy(alpha = 0.85f)
            ))
        ))
        Column(Modifier.fillMaxSize()) {
            Row(
                Modifier.fillMaxWidth().padding(32.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                androidx.tv.material3.IconButton(onClick = onBack) {
                    Icon(Icons.Default.ArrowBack, "返回", tint = Color.White)
                }
                Spacer(Modifier.width(16.dp))
                Text(title, color = Color.White, fontWeight = FontWeight.SemiBold)
            }
            Spacer(Modifier.weight(1f))
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                androidx.tv.material3.IconButton(onClick = { player.seekBack() }) {
                    Icon(Icons.Default.FastRewind, "快退", tint = Color.White, modifier = Modifier.size(56.dp))
                }
                Spacer(Modifier.width(48.dp))
                androidx.tv.material3.IconButton(onClick = {
                    if (player.isPlaying) player.pause() else player.play()
                }) {
                    Icon(
                        if (player.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                        "播放", tint = Color.White, modifier = Modifier.size(80.dp)
                    )
                }
                Spacer(Modifier.width(48.dp))
                androidx.tv.material3.IconButton(onClick = { player.seekForward() }) {
                    Icon(Icons.Default.FastForward, "快进", tint = Color.White, modifier = Modifier.size(56.dp))
                }
            }
            Spacer(Modifier.weight(1f))
            if (audioTracks.isNotEmpty() || subtitleTracks.isNotEmpty()) {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 32.dp, vertical = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    audioTracks.take(3).forEach { opt ->
                        TrackChip(opt) { selectTrack(player, opt, onEvent) }
                    }
                    subtitleTracks.take(4).forEach { opt ->
                        TrackChip(opt) { selectTrack(player, opt, onEvent) }
                    }
                }
            }
        }
    }
}

private fun selectTrack(player: ExoPlayer, opt: TrackOption, onEvent: (String) -> Unit) {
    if (!opt.supported) return
    player.trackSelectionParameters = player.trackSelectionParameters.buildUpon()
        .setOverrideForType(TrackSelectionOverride(opt.group.mediaTrackGroup, opt.index))
        .build()
    onEvent(if (opt.group.type == C.TRACK_TYPE_AUDIO) "AudioTrackChange" else "SubtitleTrackChange")
}

@Composable
private fun TrackChip(opt: TrackOption, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        enabled = opt.supported,
        shape = androidx.tv.material3.ButtonDefaults.shape(RoundedCornerShape(20.dp))
    ) {
        Text(if (opt.supported) opt.label else "${opt.label} (不支持)")
    }
}