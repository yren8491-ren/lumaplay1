package com.lumaplay.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.tv.material3.Button
import androidx.tv.material3.Text
import com.lumaplay.LumaPlayApp
import com.lumaplay.data.SourceLoader
import kotlinx.coroutines.launch

@Composable
fun SourceManageScreen(app: LumaPlayApp, onBack: () -> Unit) {
    var server by remember { mutableStateOf("") }
    var user by remember { mutableStateOf("") }
    var pwd by remember { mutableStateOf("") }
    var tvboxUrl by remember { mutableStateOf("https://tv.xn--yhqu5zs87a.top") }
    var status by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        server = app.settings.getSync("emby_server", "")
        user = app.settings.getSync("emby_user", "")
    }

    Column(
        Modifier.fillMaxSize().background(Color(0xFF08090C)).padding(48.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Button(onClick = onBack) { Text("返回") }
            Spacer(Modifier.width(24.dp))
            Text("源管理", color = Color.White)
        }
        Spacer(Modifier.height(32.dp))
        Text("Emby 登录", color = Color(0xFF7C9CFF))
        SimpleField("服务器地址 (http://192.168.1.x:8096)", server) { server = it }
        SimpleField("用户名", user) { user = it }
        SimpleField("密码", pwd, isPassword = true) { pwd = it }
        Button(onClick = {
            scope.launch {
                status = "登录中…"
                val r = app.emby.login(server, user, pwd)
                status = if (r != null) "登录成功：${r.user.name}" else "登录失败"
                if (r != null) app.settings.putSync("emby_user", user)
            }
        }) { Text("登录 Emby") }

        Spacer(Modifier.height(32.dp))
        Text("TVBox 影视源", color = Color(0xFF7C9CFF))
        SimpleField("源地址", tvboxUrl) { tvboxUrl = it }
        Button(onClick = {
            scope.launch {
                status = "加载源中…"
                val list = SourceLoader().loadSources(tvboxUrl)
                status = if (list.isEmpty()) "加载失败，检查 UA/编码" else "加载成功：${list.size} 个站点"
            }
        }) { Text("测试加载源") }

        Spacer(Modifier.height(24.dp))
        if (status.isNotEmpty()) Text(status, color = Color(0xFFB0B3BC))
    }
}

@Composable
private fun SimpleField(label: String, value: String, isPassword: Boolean = false, onChange: (String) -> Unit) {
    Column(Modifier.padding(vertical = 8.dp)) {
        Text(label, color = Color.Gray)
        androidx.compose.material3.OutlinedTextField(
            value = value,
            onValueChange = onChange,
            singleLine = true,
            visualTransformation = if (isPassword) PasswordVisualTransformation() else VisualTransformation.None,
            modifier = Modifier.fillMaxWidth()
        )
    }
}