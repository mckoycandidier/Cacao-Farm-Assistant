package com.cacaofarm.assistant.presentation.workers

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.cacaofarm.assistant.data.local.entity.*
import com.cacaofarm.assistant.presentation.CacaoAppViewModel
import com.cacaofarm.assistant.presentation.components.*
import com.cacaofarm.assistant.presentation.theme.*
import com.cacaofarm.assistant.util.*
import kotlinx.coroutines.launch

@Composable
fun WorkersScreen(vm: CacaoAppViewModel, onBack: () -> Unit) {
    val workers by vm.workers.collectAsStateWithLifecycle()
    val attendance by vm.attendance.collectAsStateWithLifecycle()
    val payrolls by vm.payroll.collectAsStateWithLifecycle()
    val advances by vm.advances.collectAsStateWithLifecycle()
    val farms by vm.farms.collectAsStateWithLifecycle()
    val selectedFarmId by vm.selectedFarmId.collectAsStateWithLifecycle()
    val prefs by vm.prefs.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    val currency = prefs.currencyCode

    var tab by remember { mutableIntStateOf(0) }
    var showAddWorker by remember { mutableStateOf(false) }
    var showAddAtt by remember { mutableStateOf(false) }
    var payWorkerTarget by remember { mutableStateOf<WorkerEntity?>(null) }
    var advanceTarget by remember { mutableStateOf<WorkerEntity?>(null) }

    Scaffold(
        topBar = { SubScreenTopBar("Workers & Payroll", onBack) },
        floatingActionButton = {
            if (tab < 2) {
                FloatingActionButton(
                    onClick = { if (tab == 0) showAddWorker = true else showAddAtt = true },
                    containerColor = MaterialTheme.colorScheme.primary
                ) { Icon(Icons.Default.Add, contentDescription = "Add") }
            }
        }
    ) { pad ->
        Column(modifier = Modifier.fillMaxSize().padding(pad)) {
            PrimaryTabRow(selectedTabIndex = tab) {
                Tab(selected = tab == 0, onClick = { tab = 0 }, text = { Text("Team (${workers.size})") })
                Tab(selected = tab == 1, onClick = { tab = 1 }, text = { Text("Attendance") })
                Tab(selected = tab == 2, onClick = { tab = 2 }, text = { Text("Payroll") })
            }
            when (tab) {
                0 -> LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (workers.isEmpty()) {
                        item { EmptyFarmState("No Farm Workers", "Add daily, hourly, or task-based workers to track attendance, advances, and payroll.", "Add Worker") { showAddWorker = true } }
                    }
                    items(workers, key = { it.id }) { w ->
                        val pendingAdv = advances.filter { it.workerId == w.id && !it.isDeducted }.sumOf { it.amountMinor }
                        Surface(
                            shape = MaterialTheme.shapes.medium,
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Column {
                                        Text(w.fullName, style = MaterialTheme.typography.titleSmall)
                                        Text("${w.employmentType} • ${formatMoney(w.dailyWageMinor, currency)}/day", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    MonoCodeBadge(w.workerCode)
                                }
                                if (pendingAdv > 0) Text("Pending cash advance: ${formatMoney(pendingAdv, currency)}", style = MaterialTheme.typography.bodySmall, color = ErrorRed)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    FilledTonalButton(onClick = { payWorkerTarget = w }) { Text("Run Payroll") }
                                    OutlinedButton(onClick = { advanceTarget = w }) { Text("Cash Advance") }
                                }
                            }
                        }
                    }
                    item { Spacer(Modifier.height(72.dp)) }
                }
                1 -> LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(attendance, key = { it.id }) { a ->
                        Surface(shape = MaterialTheme.shapes.medium, color = MaterialTheme.colorScheme.surface, modifier = Modifier.fillMaxWidth()) {
                            Row(modifier = Modifier.padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(a.workerName, style = MaterialTheme.typography.titleSmall)
                                    Text("${formatDate(a.workDateMillis)} • ${formatDecimal(a.hoursWorked, 1)}h (+${formatDecimal(a.overtimeHours, 1)} OT) • ${a.taskNote}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                StatusPill(a.status, if (a.status == "Present") SuccessGreen else HarvestGold)
                            }
                        }
                    }
                    item { Spacer(Modifier.height(72.dp)) }
                }
                2 -> LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (payrolls.isEmpty()) {
                        item { InfoBanner("Run payroll from the Team tab. Duplicate payroll entries for the same worker & period are automatically blocked.") }
                    }
                    items(payrolls, key = { it.id }) { p ->
                        Surface(shape = MaterialTheme.shapes.medium, color = MaterialTheme.colorScheme.surface, modifier = Modifier.fillMaxWidth()) {
                            Row(modifier = Modifier.padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Column {
                                    Text(p.workerName, style = MaterialTheme.typography.titleSmall)
                                    Text("${p.periodLabel} • ${formatDecimal(p.daysWorked, 1)} days", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Text(formatMoney(p.netPayMinor, currency), style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = ForestGreen)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddWorker && farms.isNotEmpty()) {
        var name by remember { mutableStateOf("") }
        var contact by remember { mutableStateOf("") }
        var type by remember { mutableStateOf("Daily") }
        var wage by remember { mutableStateOf("500") }
        AlertDialog(
            onDismissRequest = { showAddWorker = false },
            title = { Text("Add Farm Worker") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    CacaoTextField(name, { name = it }, "Full Name *")
                    CacaoTextField(contact, { contact = it }, "Contact Number")
                    CacaoDropdownField("Employment Type", type, listOf("Daily", "Hourly", "Task-based"), { type = it })
                    CacaoTextField(wage, { wage = it }, "Daily Wage ($currency)", keyboardType = KeyboardType.Decimal)
                }
            },
            confirmButton = {
                Button(enabled = name.isNotBlank(), onClick = {
                    scope.launch {
                        vm.repository.saveWorker(
                            WorkerEntity(newUuid(), "WK-${(100..999).random()}", selectedFarmId.ifEmpty { farms.first().id }, name.trim(), contact, "", type, parseMoneyToMinor(wage) ?: 50000L)
                        )
                        vm.showMessage("Worker saved")
                    }
                    showAddWorker = false
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showAddWorker = false }) { Text("Cancel") } }
        )
    }

    if (showAddAtt && workers.isNotEmpty()) {
        var wName by remember { mutableStateOf(workers.first().fullName) }
        var hours by remember { mutableStateOf("8") }
        var ot by remember { mutableStateOf("0") }
        var task by remember { mutableStateOf("") }
        var status by remember { mutableStateOf("Present") }
        AlertDialog(
            onDismissRequest = { showAddAtt = false },
            title = { Text("Log Attendance") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    CacaoDropdownField("Worker", wName, workers.map { it.fullName }, { wName = it })
                    CacaoDropdownField("Status", status, listOf("Present", "Half-day", "Absent"), { status = it })
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CacaoTextField(hours, { hours = it }, "Hours", Modifier.weight(1f), KeyboardType.Decimal)
                        CacaoTextField(ot, { ot = it }, "OT Hrs", Modifier.weight(1f), KeyboardType.Decimal)
                    }
                    CacaoTextField(task, { task = it }, "Assigned Activity")
                }
            },
            confirmButton = {
                Button(onClick = {
                    val w = workers.firstOrNull { it.fullName == wName } ?: return@Button
                    scope.launch {
                        vm.repository.saveAttendance(AttendanceEntity(newUuid(), w.id, w.fullName, w.farmId, nowMillis(), hours.toDoubleOrNull() ?: 8.0, ot.toDoubleOrNull() ?: 0.0, task, status))
                        vm.showMessage("Attendance recorded")
                    }
                    showAddAtt = false
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showAddAtt = false }) { Text("Cancel") } }
        )
    }

    advanceTarget?.let { w ->
        var amt by remember { mutableStateOf("500") }
        var note by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { advanceTarget = null },
            title = { Text("Cash Advance • ${w.fullName}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    CacaoTextField(amt, { amt = it }, "Amount ($currency)", keyboardType = KeyboardType.Decimal)
                    CacaoTextField(note, { note = it }, "Notes")
                }
            },
            confirmButton = {
                Button(onClick = {
                    scope.launch {
                        vm.repository.saveAdvance(WorkerAdvanceEntity(newUuid(), w.id, w.fullName, parseMoneyToMinor(amt) ?: 0L, nowMillis(), false, note))
                        vm.showMessage("Advance recorded")
                    }
                    advanceTarget = null
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { advanceTarget = null }) { Text("Cancel") } }
        )
    }

    payWorkerTarget?.let { w ->
        val pendingAdv = advances.filter { it.workerId == w.id && !it.isDeducted }.sumOf { it.amountMinor }
        var days by remember { mutableStateOf("6") }
        var period by remember { mutableStateOf(formatMonthYear(nowMillis()) + " Wk") }
        AlertDialog(
            onDismissRequest = { payWorkerTarget = null },
            title = { Text("Process Payroll • ${w.fullName}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    CacaoTextField(period, { period = it }, "Period Label (unique)")
                    CacaoTextField(days, { days = it }, "Days Worked", keyboardType = KeyboardType.Decimal)
                    if (pendingAdv > 0) InfoBanner("Will deduct ${formatMoney(pendingAdv, currency)} in pending cash advances.")
                }
            },
            confirmButton = {
                Button(onClick = {
                    val d = days.toDoubleOrNull() ?: 0.0
                    val gross = (d * w.dailyWageMinor).toLong()
                    val net = (gross - pendingAdv).coerceAtLeast(0L)
                    val p = PayrollEntity(newUuid(), "${w.id}_${period.trim()}", w.id, w.fullName, w.farmId, period.trim(), d, gross, pendingAdv, net, nowMillis())
                    scope.launch {
                        val res = vm.repository.processPayroll(p, pendingAdv > 0)
                        vm.showMessage(res.fold({ "Payroll paid & logged to Expenses!" }, { it.message ?: "Duplicate payroll blocked" }))
                    }
                    payWorkerTarget = null
                }) { Text("Pay & Log") }
            },
            dismissButton = { TextButton(onClick = { payWorkerTarget = null }) { Text("Cancel") } }
        )
    }
}
