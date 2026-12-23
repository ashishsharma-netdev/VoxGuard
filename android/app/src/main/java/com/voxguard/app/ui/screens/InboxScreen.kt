package com.voxguard.app.ui.screens

import android.media.MediaPlayer
import android.net.Uri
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
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.voxguard.app.data.local.DatabaseProvider
import com.voxguard.app.data.local.VoicemailAudioStorage
import com.voxguard.app.data.local.VoicemailEntity
import com.voxguard.app.data.remote.VoicemailSyncRepository
import java.io.File
import java.text.DateFormat
import java.util.Date
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun InboxScreen() {
    val context = LocalContext.current
    val dao = DatabaseProvider.get(context).voicemailDao()
    val storage = remember(context) { VoicemailAudioStorage(context) }
    val syncRepository = remember { VoicemailSyncRepository() }
    val voicemails by dao.observeAll().collectAsState(initial = emptyList())
    val scope = rememberCoroutineScope()
    var isSyncing by remember { mutableStateOf(false) }
    var syncMessage by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier.fillMaxSize().padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Voicemail Inbox", style = MaterialTheme.typography.headlineMedium)
        Text(
            "Saved voicemail entries are stored on this device. Audio playback is available only for valid local files.",
            style = MaterialTheme.typography.bodyMedium
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("${voicemails.size} saved entr${if (voicemails.size == 1) "y" else "ies"}")
            TextButton(
                enabled = voicemails.isNotEmpty() && !isSyncing,
                onClick = {
                    isSyncing = true
                    syncMessage = null
                    val snapshot = voicemails.filter { it.syncStatus != "SYNCED" || it.readSyncPending }
                    scope.launch {
                        try {
                            val result = withContext(Dispatchers.IO) {
                                syncRepository.sync(snapshot, dao)
                            }
                            syncMessage = when {
                                snapshot.isEmpty() && result.downloaded == 0 && result.failed == 0 ->
                                    "All voicemail metadata is already synced."
                                result.failed == 0 ->
                                    "Sync complete: ${result.synced} uploaded, ${result.downloaded} downloaded."
                                result.synced == 0 ->
                                    "Sync failed for ${result.failed} record(s). ${result.firstError.orEmpty()}"
                                else ->
                                    "Uploaded ${result.synced}, downloaded ${result.downloaded}; failed ${result.failed}. ${result.firstError.orEmpty()}"
                            }
                        } catch (error: Exception) {
                            syncMessage = "Sync could not finish: ${error.message ?: "Unknown error"}"
                        } finally {
                            isSyncing = false
                        }
                    }
                }
            ) {
                Text(if (isSyncing) "Syncing..." else "Sync pending")
            }
        }

        syncMessage?.let {
            Text(
                it,
                color = if (it.startsWith("Sync failed") || it.startsWith("Sync could not"))
                    MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.bodySmall
            )
        }

        if (voicemails.isEmpty()) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text("No voicemail entries yet", style = MaterialTheme.typography.titleMedium)
                    Text("Entries appear here when a supported, user-consented integration saves voicemail metadata.")
                }
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(voicemails, key = { it.id }) { item ->
                    VoicemailItem(
                        item = item,
                        hasAudio = storage.isManagedAudioFile(item.filePath),
                        onMarkRead = { scope.launch { dao.markRead(item.id) } },
                        onDeleteItem = {
                            scope.launch {
                                storage.deleteAudioFile(item.filePath)
                                dao.delete(item)
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun VoicemailItem(
    item: VoicemailEntity,
    hasAudio: Boolean,
    onMarkRead: () -> Unit,
    onDeleteItem: () -> Unit
) {
    val context = LocalContext.current
    var player by remember(item.filePath) { mutableStateOf<MediaPlayer?>(null) }
    var isPlaying by remember(item.filePath) { mutableStateOf(false) }
    var isPreparing by remember(item.filePath) { mutableStateOf(false) }
    var playbackError by remember(item.filePath) { mutableStateOf(false) }

    DisposableEffect(item.filePath) {
        onDispose {
            player?.release()
            player = null
        }
    }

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
                Text(
                    item.callerName?.takeIf { it.isNotBlank() } ?: item.callerNumber,
                    style = MaterialTheme.typography.titleMedium
                )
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
                when (item.syncStatus) {
                    "SYNCED" -> "Cloud metadata: Synced"
                    "SYNCING" -> "Cloud metadata: Syncing"
                    "FAILED" -> "Cloud metadata: Failed — ${item.syncError ?: "Try again"}"
                    else -> "Cloud metadata: Pending"
                },
                color = if (item.syncStatus == "FAILED") MaterialTheme.colorScheme.error
                else MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodySmall
            )

            if (hasAudio) {
                TextButton(
                    enabled = !isPreparing,
                    onClick = {
                        try {
                            val current = player
                            if (current == null) {
                                val created = MediaPlayer()
                                player = created
                                created.setDataSource(context, Uri.fromFile(File(item.filePath)))
                                created.setOnPreparedListener {
                                    isPreparing = false
                                    it.start()
                                    isPlaying = true
                                }
                                created.setOnCompletionListener {
                                    isPlaying = false
                                    it.seekTo(0)
                                }
                                created.setOnErrorListener { _, _, _ ->
                                    playbackError = true
                                    isPlaying = false
                                    isPreparing = false
                                    true
                                }
                                isPreparing = true
                                created.prepareAsync()
                            } else if (current.isPlaying) {
                                current.pause()
                                isPlaying = false
                            } else {
                                current.start()
                                isPlaying = true
                            }
                        } catch (_: Exception) {
                            playbackError = true
                            isPlaying = false
                            isPreparing = false
                            player?.release()
                            player = null
                        }
                    }
                ) {
                    Text(when {
                        isPreparing -> "Loading audio..."
                        isPlaying -> "Pause"
                        else -> "Play voicemail"
                    })
                }
            } else {
                Text("Audio file unavailable", style = MaterialTheme.typography.bodySmall)
            }

            if (playbackError) {
                Text("Unable to play this audio file.", color = MaterialTheme.colorScheme.error)
            }

            Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                if (!item.isRead) TextButton(onClick = onMarkRead) { Text("Mark read") }
                TextButton(
                    onClick = {
                        player?.release()
                        player = null
                        isPlaying = false
                        isPreparing = false
                        onDeleteItem()
                    }
                ) { Text("Delete") }
            }
        }
    }
}
