package com.lumaplay.data

data class MediaCard(
    val id: String,
    val title: String,
    val imageUrl: String,
    val isEmby: Boolean = false
)