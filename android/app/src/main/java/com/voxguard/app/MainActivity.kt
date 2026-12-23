package com.voxguard.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.compose.*
import com.voxguard.app.data.sync.VoicemailSyncScheduler
import com.voxguard.app.ui.screens.*
import com.voxguard.app.ui.theme.VoxGuardTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        VoicemailSyncScheduler.schedule(applicationContext)
        setContent {
            VoxGuardTheme {
                val nav = rememberNavController()
                val items = listOf("home", "greetings", "inbox", "settings")
                Scaffold(bottomBar = {
                    NavigationBar {
                        val entry by nav.currentBackStackEntryAsState()
                        items.forEach { route ->
                            NavigationBarItem(
                                selected = entry?.destination?.route == route,
                                onClick = {
                                    nav.navigate(route) {
                                        popUpTo(nav.graph.startDestinationId) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                icon = {},
                                label = { Text(route.replaceFirstChar { it.uppercase() }) }
                            )
                        }
                    }
                }) { padding ->
                    NavHost(nav, startDestination = "home", modifier = Modifier.padding(padding)) {
                        composable("home") { HomeScreen() }
                        composable("greetings") { GreetingsScreen() }
                        composable("inbox") { InboxScreen() }
                        composable("settings") { SettingsScreen() }
                    }
                }
            }
        }
    }
}
