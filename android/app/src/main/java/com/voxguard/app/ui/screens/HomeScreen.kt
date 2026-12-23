package com.voxguard.app.ui.screens
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable fun HomeScreen() {
    var active by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxSize().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(18.dp)) {
        Text("VoxGuard", style = MaterialTheme.typography.headlineLarge)
        Text("Your personal voicemail assistant")
        ElevatedCard(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(24.dp).fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Text("VOICEMAIL STATUS", style = MaterialTheme.typography.labelMedium)
                Text(if (active) "ACTIVE (DEMO)" else "INACTIVE", style = MaterialTheme.typography.headlineMedium)
                Text("This toggle is a UI demo; it does not answer or record cellular calls.")
                Button(onClick = { active = !active }, modifier = Modifier.fillMaxWidth()) {
                    Text(if (active) "Deactivate demo" else "Activate demo")
                }
            }
        }
        Text("Cellular call audio access is device, OEM and carrier dependent.")
    }
}
