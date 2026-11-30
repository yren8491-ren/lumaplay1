package com.lumaplay

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.lumaplay.ui.BrowseScreen
import com.lumaplay.ui.DetailsScreen
import com.lumaplay.ui.PlayerScreen
import com.lumaplay.ui.SourceManageScreen
import com.lumaplay.ui.theme.LumaPlayTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            LumaPlayTheme {
                val app = application as LumaPlayApp
                val nav = rememberNavController()
                NavHost(
                    navController = nav,
                    startDestination = "browse",
                    modifier = Modifier.fillMaxSize().background(Color(0xFF08090C))
                ) {
                    composable("browse") {
                        BrowseScreen(
                            app = app,
                            onOpenSource = { nav.navigate("sources") },
                            onOpenItem = { id -> nav.navigate("details/$id") }
                        )
                    }
                    composable("sources") {
                        SourceManageScreen(app = app, onBack = { nav.popBackStack() })
                    }
                    composable("details/{id}") { entry ->
                        val id = entry.arguments?.getString("id").orEmpty()
                        DetailsScreen(
                            app = app,
                            itemId = id,
                            onBack = { nav.popBackStack() },
                            onPlay = { nav.navigate("player") }
                        )
                    }
                    composable("player") {
                        PlayerScreen(app = app, onBack = { nav.popBackStack() })
                    }
                }
            }
        }
    }
}