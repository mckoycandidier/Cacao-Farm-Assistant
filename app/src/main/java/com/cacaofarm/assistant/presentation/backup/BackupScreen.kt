package com.cacaofarm.assistant.presentation.backup

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.cacaofarm.assistant.data.backup.BackupSummary
import com.cacaofarm.assistant.presentation.CacaoAppViewModel
import com.cacaofarm.assistant.presentation.components.*
import com.cacaofarm.assistant.presentation.theme.*
import com.cacaofarm.assistant.util.formatDateTime
import com.cacaofarm.assistant.util.formatDecimal
import kotlinx.coroutines.launch

@Composable
fun BackupScreen(vm: CacaoAppViewModel, onBack: () -> Unit) {
    val history by vm.backupHistory.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()

    var pendingRestoreUri by remember { mutableStateOf<Uri?>(null) }
    var pendingSummary by remember { mutableStateOf<BackupSummary?>(null) }
    var busy by remember { mutableStateOf(false) }

    val exportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/zip")) { uri ->
        if (uri != null) {
            busy = true
            scope.launch {
                val res = vm.backupManager.exportToUri(uri)
                vm.showMessage(res.fold({ "Backup exported (${it.recordCount} records, verified SHA-256)!" }, { it.message ?: "Backup failed" }))
                busy = false
            }
        }
    }

    val importLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            val check = vm.backupManager.inspectBackup(uri)
            check.onSuccess { summary ->
                pendingRestoreUri = uri
                pendingSummary = summary
            }.onFailure { err ->
                vm.showMessage(err.message ?: "Invalid or corrupted backup file")
            }
        }
    }

    Scaffold(topBar = { SubScreenTopBar("Backup & Restore", onBack) }) { pad ->
        LazyColumn(modifier = Modifier.fillMaxSize().padding(pad), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item {
                InfoBanner("Backups are saved as versioned ZIP archives with SHA-256 integrity checks and ZIP path-traversal protection. Nothing ever leaves your device unless you move the file.")
            }
            item {
                Surface(shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.surface, border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Local Storage Actions", style = MaterialTheme.typography.titleMedium)
                        Button(
                            enabled = !busy,
                            onClick = { exportLauncher.launch("cacao_farm_backup.zip") },
                            modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp)
                        ) {
                            Icon(Icons.Default.Backup, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text(if (busy) "Working…" else "Export Full ZIP Backup")
                        }
                        OutlinedButton(
                            enabled = !busy,
                            onClick = { importLauncher.launch(arrayOf("application/zip", "*/*")) },
                            modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp)
                        ) {
                            Icon(Icons.Default.Restore, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Validate & Restore Backup")
                        }
                    }
                }
            }
            item { SectionHeader("Backup History (${history.size})") }
            if (history.isEmpty()) {
                item { Text("No backups recorded yet on this device.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
            }
            items(history, key = { it.id }) { h ->
                Surface(shape = MaterialTheme.shapes.medium, color = MaterialTheme.colorScheme.surface, modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(h.fileName, style = MaterialTheme.typography.titleSmall)
                            Text("${formatDateTime(h.createdAtMillis)} • ${h.recordCount} records • ${formatDecimal(h.sizeBytes / 1024.0, 1)} KB", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            MonoCodeBadge("SHA256: ${h.checksumSha256}")
                        }
                        StatusPill(h.actionType, if (h.actionType == "EXPORT") ForestGreen else HarvestGold)
                    }
                }
            }
        }
    }

    if (pendingRestoreUri != null && pendingSummary != null) {
        val s = pendingSummary!!
        AlertDialog(
            onDismissRequest = { pendingRestoreUri = null; pendingSummary = null },
            title = { Text("Confirm Backup Restore") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Backup validated successfully!")
                    Text("• Format version: v${s.formatVersion}")
                    Text("• Created: ${formatDateTime(s.createdAtMillis)}")
                    Text("• Farms: ${s.farmCount}")
                    Text("• Total records: ${s.recordCount}")
                    Text("• Integrity: SHA-256 verified")
                    Spacer(Modifier.height(6.dp))
                    Text("Restore and merge these records into your local database?", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            },
            confirmButton = {
                Button(onClick = {
                    val u = pendingRestoreUri!!
                    pendingRestoreUri = null; pendingSummary = null
                    busy = true
                    scope.launch {
                        val res = vm.backupManager.restoreFromUri(u)
                        vm.showMessage(res.fold({ "Restored ${it.recordCount} records safely!" }, { it.message ?: "Restore failed" }))
                        busy = false
                    }
                }) { Text("Restore Now") }
            },
            dismissButton = {
                TextButton(onClick = { pendingRestoreUri = null; pendingSummary = null }) { Text("Cancel") }
            }
        )
    }
}
