package com.voxguard.app.ui.screens
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
@Composable fun GreetingsScreen() {
    var greeting by remember { mutableStateOf("Hello. I cannot answer your call right now. Please leave a message after the tone.") }
    Column(Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text("Greeting Studio", style = MaterialTheme.typography.headlineMedium)
        OutlinedTextField(greeting, { greeting = it }, Modifier.fillMaxWidth().heightIn(min = 140.dp),
            label = { Text("Greeting text") })
        Text("TTS preview and saving will be connected to the audio manager.")
    }
}
