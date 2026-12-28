package com.cacaofarm.assistant.presentation.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.cacaofarm.assistant.data.preferences.ThemeMode
import com.cacaofarm.assistant.presentation.CacaoAppViewModel
import com.cacaofarm.assistant.presentation.components.*
import com.cacaofarm.assistant.presentation.theme.*

@Composable
fun SettingsScreen(
    vm: CacaoAppViewModel,
    onBack: () -> Unit,
    onOpenBackup: () -> Unit
) {
    val prefs by vm.prefs.collectAsStateWithLifecycle()
    val farms by vm.farms.collectAsStateWithLifecycle()
    val hasDemo = farms.any { it.isDemo }

    var showPinDialog by remember { mutableStateOf(false) }
    var showResetConfirm by remember { mutableStateOf(false) }
    var showRemoveDemoConfirm by remember { mutableStateOf(false) }
    var showPrivacy by remember { mutableStateOf(false) }

    Scaffold(topBar = { SubScreenTopBar("Settings", onBack) }) { pad ->
        LazyColumn(modifier = Modifier.fillMaxSize().padding(pad), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item {
                Surface(shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.surface, border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("Display & Regional", style = MaterialTheme.typography.titleMedium)
                        Text("Theme Mode", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            ThemeMode.entries.forEach { mode ->
                                FilterChip(selected = prefs.themeMode == mode, onClick = { vm.setThemeMode(mode) }, label = { Text(mode.label) })
                            }
                        }
                        CacaoDropdownField("Default Currency", prefs.currencyCode, listOf("PHP", "USD", "EUR", "GBP", "IDR", "MYR", "SGD"), { vm.setCurrency(it) })
                        CacaoDropdownField(
                            "Language",
                            if (prefs.languageCode == "fil") "Filipino (Tagalog)" else "English",
                            listOf("English", "Filipino (Tagalog)"),
                            { vm.setLanguage(if (it.startsWith("Fil")) "fil" else "en") }
                        )
                    }
                }
            }
            item {
                Surface(shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.surface, border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Security & Privacy", style = MaterialTheme.typography.titleMedium)
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Local PIN Lock", style = MaterialTheme.typography.titleSmall)
                                Text(if (prefs.pinEnabled) "Protected with salted SHA-256 PIN" else "Disabled", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Switch(checked = prefs.pinEnabled, onCheckedChange = { if (it) showPinDialog = true else vm.disablePin() })
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Local Reminders", style = MaterialTheme.typography.titleSmall)
                                Text("Offline notifications for farm tasks", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Switch(checked = prefs.notificationsEnabled, onCheckedChange = { vm.setNotifications(it) })
                        }
                        TextButton(onClick = { showPrivacy = true }) { Text("View Offline Privacy Policy") }
                    }
                }
            }
            item {
                Surface(shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.surface, border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Data Management", style = MaterialTheme.typography.titleMedium)
                        FilledTonalButton(onClick = onOpenBackup, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                            Text("Backup & Restore ZIP")
                        }
                        if (hasDemo) {
                            OutlinedButton(onClick = { showRemoveDemoConfirm = true }, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                                Text("Remove Demo Farm Data", color = HarvestGold)
                            }
                        } else {
                            OutlinedButton(onClick = { vm.loadDemoData() }, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                                Text("Load Demo Farm (2 ha • 1,200 Trees)")
                            }
                        }
                        OutlinedButton(onClick = { showResetConfirm = true }, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                            Text("Reset All Local Data", color = ErrorRed)
                        }
                    }
                }
            }
            item {
                InfoBanner("Cacao Farm Assistant v1.0 • Built with zero internet permission. All user data stays 100% private on this device.")
            }
        }
    }

    if (showPinDialog) {
        var pin by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showPinDialog = false },
            title = { Text("Set Local PIN") },
            text = { CacaoTextField(pin, { if (it.length <= 6 && it.all(Char::isDigit)) pin = it }, "Enter 4–6 digit PIN", keyboardType = KeyboardType.NumberPassword) },
            confirmButton = {
                Button(enabled = pin.length >= 4, onClick = { vm.enablePin(pin); showPinDialog = false }) { Text("Enable PIN") }
            },
            dismissButton = { TextButton(onClick = { showPinDialog = false }) { Text("Cancel") } }
        )
    }

    if (showRemoveDemoConfirm) {
        ConfirmDeleteDialog("Remove Demo Data?", "Removes the sample Demo Cacao Integrated Farm and its sample records. Your own farms stay intact.", "Remove Demo", {
            vm.removeDemoData(); showRemoveDemoConfirm = false
        }, { showRemoveDemoConfirm = false })
    }

    if (showResetConfirm) {
        ConfirmDeleteDialog("Reset ALL Local Data?", "This permanently erases all farms, harvests, finances, inventory, and settings from this device.", "Erase Everything", {
            vm.resetAllData(); showResetConfirm = false
        }, { showResetConfirm = false })
    }

    if (showPrivacy) {
        AlertDialog(
            onDismissRequest = { showPrivacy = false },
            title = { Text("Offline Privacy Policy") },
            text = { Text("Cacao Farm Assistant does not collect analytics, tracking telemetry, or personal data. The app does not even request Android INTERNET permission. Every farm record, invoice, photo, and calculation stays exclusively on your device unless you choose to export or share it.") },
            confirmButton = { Button(onClick = { showPrivacy = false }) { Text("Got It") } }
        )
    }
}

@Composable
fun AboutScreen(onBack: () -> Unit) {
    Scaffold(topBar = { SubScreenTopBar("About", onBack) }) { pad ->
        Column(modifier = Modifier.fillMaxSize().padding(pad).padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Cacao Farm Assistant", style = MaterialTheme.typography.headlineLarge, color = ForestGreen)
            Text("Grow Smarter. Harvest Better.", style = MaterialTheme.typography.titleMedium, color = HarvestGold)
            Text("Version 1.0 • 100% Offline Edition", style = MaterialTheme.typography.labelLarge)
            HorizontalDivider()
            Text("Designed specifically for cacao farmers, agricultural entrepreneurs, farm managers, and processors working in remote areas without mobile data.", style = MaterialTheme.typography.bodyLarge)
            InfoBanner("Agricultural summaries are adapted from verified public references from Philippine DA, ATI, BPI, BSWM, and DOST-PCAARRD. Always confirm chemical labels and local agronomic advisories with qualified technicians.")
            Text("Localization Architecture: English & Filipino ready (structured for Hiligaynon & Cebuano).", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
