package com.voxguard.app.ui.screens
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
@Composable fun InboxScreen() {
    Column(Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Voicemail Inbox", style = MaterialTheme.typography.headlineMedium)
        Text("No voicemail recordings yet.")
        Text("Recordings will appear when a supported routing integration stores a recording.")
    }
}
