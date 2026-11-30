package com.lumaplay.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.tv.material3.Card
import androidx.tv.material3.CardDefaults
import androidx.tv.material3.Text
import coil.compose.AsyncImage
import com.lumaplay.LumaPlayApp
import com.lumaplay.data.EmbyItem
import kotlinx.coroutines.launch

@Composable
fun BrowseScreen(
    app: LumaPlayApp,
    onOpenSource: () -> Unit,
    onOpenItem: (String) -> Unit
) {
    var items by remember { mutableStateOf<List<EmbyItem>>(emptyList()) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        scope.launch { items = app.emby.fetchLibrary() }
    }

    LazyColumn(
        Modifier.fillMaxSize().background(Color(0xFF08090C)),
        contentPadding = PaddingValues(vertical = 32.dp)
    ) {
        item {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 48.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("LumaPlay", color = Color(0xFF7C9CFF), fontWeight = FontWeight.Bold)
                Spacer(Modifier.width(24.dp))
                androidx.tv.material3.Button(onClick = onOpenSource) { Text("源管理") }
                Spacer(Modifier.weight(1f))
                androidx.tv.material3.Button(onClick = {
                    scope.launch { items = app.emby.fetchLibrary() }
                }) { Text("刷新") }
            }
        }
        if (items.isNotEmpty()) {
            item {
                Text("Emby 媒体库", color = Color.White, modifier = Modifier.padding(48.dp, 12.dp))
            }
            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 48.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(items) { item ->
                        PosterCard(
                            title = item.name,
                            imageUrl = app.emby.imageUrl(item.id),
                            onClick = { onOpenItem(item.id) }
                        )
                    }
                }
            }
        } else {
            item {
                Box(Modifier.fillMaxWidth().padding(48.dp), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("尚未连接 Emby，或媒体库为空。", color = Color.Gray)
                        Spacer(Modifier.height(16.dp))
                        androidx.tv.material3.Button(onClick = onOpenSource) { Text("去设置") }
                    }
                }
            }
        }
    }
}

@Composable
private fun PosterCard(title: String, imageUrl: String, onClick: () -> Unit) {
    var focused by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(if (focused) 1.08f else 1f)
    Card(
        onClick = onClick,
        modifier = Modifier
            .width(200.dp)
            .aspectRatio(2f / 3f)
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .onFocusChanged { focused = it.isFocused }
            .clip(RoundedCornerShape(12.dp)),
        shape = CardDefaults.shape(RoundedCornerShape(12.dp))
    ) {
        Box(Modifier.fillMaxSize()) {
            AsyncImage(
                model = imageUrl,
                contentDescription = title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            if (focused) {
                Box(Modifier.fillMaxSize().background(Color(0x447C9CFF)))
            }
        }
    }
}