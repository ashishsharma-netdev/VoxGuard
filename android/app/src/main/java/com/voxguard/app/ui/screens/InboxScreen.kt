package com.voxguard.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.voxguard.app.data.local.DatabaseProvider
import com.voxguard.app.data.local.VoicemailEntity
import java.text.DateFormat
import java.util.Date
import kotlinx.coroutines.launch

@Composable
fun InboxScreen() {
    val context = LocalContext.current
    val dao = DatabaseProvider.get(context).voicemailDao()
    val voicemails by dao.observeAll().collectAsState(initial = emptyList())
    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier.fillMaxSize().padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Voicemail Inbox", style = MaterialTheme.typography.headlineMedium)
        Text(
            "Saved voicemail entries are stored on this device. Recording availability depends on Android, device, carrier and supported call-routing capabilities.",
            style = MaterialTheme.typography.bodyMedium
        )

        if (voicemails.isEmpty()) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text("No voicemail entries yet", style = MaterialTheme.typography.titleMedium)
                    Text("Entries will appear here when a supported, user-consented integration saves voicemail metadata.")
                }
            }
        } else {
            Text("${voicemails.size} saved entr${if (voicemails.size == 1) "y" else "ies"}")
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(voicemails, key = { it.id }) { item ->
                    VoicemailItem(
                        item = item,
                        onMarkRead = { scope.launch { dao.markRead(item.id) } },
                        onDelete = { scope.launch { dao.delete(item) } }
                    )
                }
            }
        }
    }
}

@Composable
private fun VoicemailItem(
    item: VoicemailEntity,
    onMarkRead: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (item.isRead) MaterialTheme.colorScheme.surface
            else MaterialTheme.colorScheme.secondaryContainer
        )
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(item.callerName?.takeIf { it.isNotBlank() } ?: item.callerNumber,
                    style = MaterialTheme.typography.titleMedium)
                Text(if (item.isRead) "Read" else "Unread", style = MaterialTheme.typography.labelMedium)
            }
            if (!item.callerName.isNullOrBlank()) {
                Text(item.callerNumber, style = MaterialTheme.typography.bodySmall)
            }
            Text(
                DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT)
                    .format(Date(item.createdAtEpochMs)),
                style = MaterialTheme.typography.bodySmall
            )
            Text("Duration: ${item.durationSec}s • Greeting: ${item.greetingType}")
            Text(
                if (item.filePath.isBlank()) "Audio file: not available"
                else "Audio file saved locally",
                style = MaterialTheme.typography.bodySmall
            )
            Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                if (!item.isRead) TextButton(onClick = onMarkRead) { Text("Mark read") }
                TextButton(onClick = onDelete) { Text("Delete") }
            }
        }
    }
}
