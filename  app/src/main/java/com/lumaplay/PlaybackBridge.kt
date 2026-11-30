package com.lumaplay

object PlaybackBridge {
    @Volatile var pendingUrl: String = ""
    @Volatile var pendingTitle: String = ""
    @Volatile var pendingItemId: String = ""
}