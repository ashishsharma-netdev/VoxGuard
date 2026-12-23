package com.voxguard.app.ui.screens
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
@Composable fun SettingsScreen() {
    var delay by remember { mutableIntStateOf(15) }
    var reminder by remember { mutableIntStateOf(10) }
    Column(Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text("Settings", style = MaterialTheme.typography.headlineMedium)
        Text("Answer delay: ${delay}s")
        Slider(delay.toFloat(), { delay = it.toInt() }, valueRange = 10f..30f, steps = 3)
        Text("Reminder interval: ${reminder} minutes")
        Slider(reminder.toFloat(), { reminder = it.toInt() }, valueRange = 10f..60f, steps = 4)
        Text("Settings are currently in-memory demo values.")
    }
}
