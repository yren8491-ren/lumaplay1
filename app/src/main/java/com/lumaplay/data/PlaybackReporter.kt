package com.lumaplay.data

import androidx.media3.exoplayer.ExoPlayer
import kotlinx.coroutines.*

class PlaybackReporter(
    private val player: ExoPlayer,
    private val emby: EmbyClient,
    private val itemId: String,
    private val mediaSourceId: String
) {
    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private var heartbeat: Job? = null
    private val sessionId = java.util.UUID.randomUUID().toString()

    private fun Long.msToTicks() = this * 10_000L

    fun start(initialTicks: Long = 0L) {
        if (itemId.isEmpty()) return
        val api = emby.api ?: return
        scope.launch {
            runCatching {
                api.reportPlaying(base(initialTicks, "TimeUpdate") + mapOf(
                    "PlayMethod" to "DirectPlay",
                    "CanSeek" to true
                ))
            }
        }
        heartbeat?.cancel()
        heartbeat = scope.launch {
            while (isActive) {
                delay(10_000)
                if (player.isPlaying) report("TimeUpdate")
            }
        }
    }

    fun onEvent(eventName: String) { report(eventName) }

    fun stop() {
        heartbeat?.cancel()
        if (itemId.isEmpty()) return
        val api = emby.api ?: return
        scope.launch {
            runCatching { api.reportStopped(base(player.currentPosition.msToTicks(), "TimeUpdate")) }
        }
    }

    private fun report(name: String) {
        if (itemId.isEmpty()) return
        val api = emby.api ?: return
        scope.launch {
            runCatching { api.reportProgress(base(player.currentPosition.msToTicks(), name)) }
        }
    }

    private fun base(pos: Long, name: String): Map<String, Any?> = mapOf(
        "ItemId" to itemId,
        "MediaSourceId" to mediaSourceId,
        "PlaySessionId" to sessionId,
        "PositionTicks" to pos,
        "IsPaused" to !player.isPlaying,
        "EventName" to name
    )
}