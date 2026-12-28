package com.cacaofarm.assistant.presentation.records

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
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
fun RecordsHubScreen(
    vm: CacaoAppViewModel,
    initialSubTab: Int = 0,
    openAddSignal: String? = null,
    onConsumeSignal: () -> Unit = {}
) {
    var tab by remember { mutableIntStateOf(initialSubTab) }
    LaunchedEffect(initialSubTab) { tab = initialSubTab }

    val titles = listOf("Harvests", "Post-Harvest", "Pests", "Fertilizer", "Finance")

    Column(modifier = Modifier.fillMaxSize()) {
        ScrollableTabRow(selectedTabIndex = tab, edgePadding = 12.dp) {
            titles.forEachIndexed { i, title ->
                Tab(selected = tab == i, onClick = { tab = i }, text = { Text(title) })
            }
        }
        when (tab) {
            0 -> HarvestsTab(vm, openAddSignal == "harvest", onConsumeSignal)
            1 -> PostHarvestTab(vm)
            2 -> PestsTab(vm, openAddSignal == "pest", onConsumeSignal)
            3 -> FertilizerTab(vm, openAddSignal == "fertilizer", onConsumeSignal)
            4 -> FinanceTab(vm, openAddSignal == "income" || openAddSignal == "expense", openAddSignal == "expense", onConsumeSignal)
        }
    }
}

@Composable
private fun HarvestsTab(vm: CacaoAppViewModel, openNewOnMount: Boolean, onConsume: () -> Unit) {
    val harvests by vm.harvests.collectAsStateWithLifecycle()
    val zones by vm.zones.collectAsStateWithLifecycle()
    val farms by vm.farms.collectAsStateWithLifecycle()
    val varieties by vm.varieties.collectAsStateWithLifecycle()
    val selectedFarmId by vm.selectedFarmId.collectAsStateWithLifecycle()
    val prefs by vm.prefs.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()

    var showAdd by remember { mutableStateOf(false) }
    var allocateTarget by remember { mutableStateOf<HarvestEntity?>(null) }
    var deleteTarget by remember { mutableStateOf<HarvestEntity?>(null) }

    LaunchedEffect(openNewOnMount) { if (openNewOnMount) { showAdd = true; onConsume() } }

    val list = harvests.filter { selectedFarmId.isEmpty() || it.farmId == selectedFarmId }
    val totalWet = list.sumOf { it.wetBeanWeightKg }
    val totalPods = list.sumOf { it.totalPods }
    val healthyPods = list.sumOf { it.healthyPods }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = { showAdd = true }, containerColor = MaterialTheme.colorScheme.primary) {
                Icon(Icons.Default.Add, contentDescription = "Add harvest")
            }
        }
    ) { pad ->
        LazyColumn(modifier = Modifier.fillMaxSize().padding(pad), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    KpiCard("Total Wet Beans", "${formatDecimal(totalWet, 1)} kg", Modifier.weight(1f), "${list.size} harvests", accentColor = ForestGreen)
                    KpiCard("Healthy Pods", "${formatDecimal(safePercent(healthyPods.toDouble(), totalPods.toDouble()), 1)}%", Modifier.weight(1f), "$totalPods total", accentColor = HarvestGold)
                }
            }
            if (list.isEmpty()) {
                item { EmptyFarmState("No Harvests Recorded", "Log pods harvested, healthy vs damaged counts, wet bean weights, and labor cost.", "Log First Harvest") { showAdd = true } }
            }
            items(list, key = { it.id }) { h ->
                val zName = zones.firstOrNull { it.id == h.zoneId }?.name ?: "Farm"
                val avail = (h.wetBeanWeightKg - h.allocatedWeightKg).coerceAtLeast(0.0)
                val costPerKg = safeDiv((h.laborCostMinor + h.transportCostMinor) / 100.0, h.wetBeanWeightKg)
                val healthyPct = safePercent(h.healthyPods.toDouble(), h.totalPods.toDouble())
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                MonoCodeBadge(h.harvestCode)
                                Text(h.varietyCode, style = MaterialTheme.typography.titleSmall)
                            }
                            StatusPill(if (avail > 0.1) "${formatDecimal(avail, 1)} kg free" else "Allocated", if (avail > 0.1) HarvestGold else SuccessGreen)
                        }
                        Text("${formatDate(h.harvestDateMillis)} • $zName • ${h.totalPods} pods (${formatDecimal(healthyPct, 0)}% healthy)", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Wet: ${formatDecimal(h.wetBeanWeightKg, 1)} kg", style = MaterialTheme.typography.titleSmall, color = ForestGreen)
                            Text("Yield/pod: ${formatDecimal(safeDiv(h.wetBeanWeightKg * 1000, h.totalPods.toDouble()), 0)} g", style = MaterialTheme.typography.bodySmall)
                            Text("Cost/kg: ${currencySymbol(prefs.currencyCode)}${formatDecimal(costPerKg, 2)}", style = MaterialTheme.typography.bodySmall)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (avail > 0.1) {
                                FilledTonalButton(onClick = { allocateTarget = h }) { Text("Send to Ferment") }
                            }
                            TextButton(onClick = { deleteTarget = h }) { Text("Delete", color = ErrorRed) }
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(72.dp)) }
        }
    }

    if (showAdd && farms.isNotEmpty()) {
        val fid = selectedFarmId.ifEmpty { farms.first().id }
        val fZones = zones.filter { it.farmId == fid }
        var variety by remember { mutableStateOf(varieties.firstOrNull()?.code ?: "UF18") }
        var zoneName by remember { mutableStateOf(fZones.firstOrNull()?.name ?: "") }
        var trees by remember { mutableStateOf("100") }
        var healthy by remember { mutableStateOf("500") }
        var damaged by remember { mutableStateOf("25") }
        var wetKg by remember { mutableStateOf("68") }
        var labor by remember { mutableStateOf("800") }
        var trans by remember { mutableStateOf("150") }

        AlertDialog(
            onDismissRequest = { showAdd = false },
            title = { Text("Record Harvest") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (fZones.isNotEmpty()) CacaoDropdownField("Zone", zoneName, fZones.map { it.name }, { zoneName = it })
                    CacaoDropdownField("Variety", variety, varieties.map { it.code }.ifEmpty { listOf("UF18", "CCN51", "BR25") }, { variety = it })
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CacaoTextField(trees, { trees = it }, "Trees", Modifier.weight(1f), KeyboardType.Number)
                        CacaoTextField(wetKg, { wetKg = it }, "Wet Beans kg", Modifier.weight(1f), KeyboardType.Decimal)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CacaoTextField(healthy, { healthy = it }, "Healthy Pods", Modifier.weight(1f), KeyboardType.Number)
                        CacaoTextField(damaged, { damaged = it }, "Damaged Pods", Modifier.weight(1f), KeyboardType.Number)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CacaoTextField(labor, { labor = it }, "Labor Cost", Modifier.weight(1f), KeyboardType.Decimal)
                        CacaoTextField(trans, { trans = it }, "Transport", Modifier.weight(1f), KeyboardType.Decimal)
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    val hp = healthy.toIntOrNull() ?: 0
                    val dp = damaged.toIntOrNull() ?: 0
                    val entity = HarvestEntity(
                        id = newUuid(),
                        harvestCode = "HV-${(100..999).random()}",
                        farmId = fid,
                        zoneId = fZones.firstOrNull { it.name == zoneName }?.id ?: "",
                        varietyCode = variety,
                        harvestDateMillis = nowMillis(),
                        harvestedTrees = trees.toIntOrNull() ?: 0,
                        totalPods = hp + dp,
                        healthyPods = hp,
                        damagedPods = dp,
                        wetBeanWeightKg = wetKg.toDoubleOrNull() ?: 0.0,
                        laborCostMinor = parseMoneyToMinor(labor) ?: 0L,
                        transportCostMinor = parseMoneyToMinor(trans) ?: 0L
                    )
                    scope.launch { vm.repository.saveHarvest(entity); vm.showMessage("Harvest saved") }
                    showAdd = false
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showAdd = false }) { Text("Cancel") } }
        )
    }

    allocateTarget?.let { h ->
        val avail = (h.wetBeanWeightKg - h.allocatedWeightKg).coerceAtLeast(0.0)
        var kg by remember { mutableStateOf(formatFixed(avail, 1)) }
        var container by remember { mutableStateOf("Box A") }
        AlertDialog(
            onDismissRequest = { allocateTarget = null },
            title = { Text("Allocate to Fermentation") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    InfoBanner("Available unallocated wet beans: ${formatDecimal(avail, 1)} kg from ${h.harvestCode}.")
                    CacaoTextField(kg, { kg = it }, "Weight to ferment (kg)", keyboardType = KeyboardType.Decimal)
                    CacaoTextField(container, { container = it }, "Container / Box")
                }
            },
            confirmButton = {
                Button(onClick = {
                    val w = kg.toDoubleOrNull() ?: 0.0
                    scope.launch {
                        val res = vm.repository.allocateHarvestToFermentation(h.id, w, "FERM-${(100..999).random()}", "Wooden Box", container)
                        vm.showMessage(res.fold({ "Allocated to fermentation!" }, { it.message ?: "Allocation failed" }))
                    }
                    allocateTarget = null
                }) { Text("Transfer") }
            },
            dismissButton = { TextButton(onClick = { allocateTarget = null }) { Text("Cancel") } }
        )
    }

    deleteTarget?.let { h ->
        ConfirmDeleteDialog("Delete Harvest?", "Remove ${h.harvestCode}?", onConfirm = {
            scope.launch { vm.repository.deleteHarvest(h.id) }
            deleteTarget = null
        }, onDismiss = { deleteTarget = null })
    }
}

@Composable
private fun PostHarvestTab(vm: CacaoAppViewModel) {
    val ferms by vm.fermentations.collectAsStateWithLifecycle()
    val dryings by vm.dryings.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    var transferTarget by remember { mutableStateOf<FermentationBatchEntity?>(null) }
    var completeDryTarget by remember { mutableStateOf<DryingBatchEntity?>(null) }
    var logTempTarget by remember { mutableStateOf<FermentationBatchEntity?>(null) }

    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { SectionHeader("Fermentation Batches (${ferms.size})") }
        if (ferms.isEmpty()) {
            item { InfoBanner("Allocate wet beans from the Harvests tab to start tracking fermentation batches, temperatures, and turning schedules.") }
        }
        items(ferms, key = { it.id }) { fb ->
            Surface(
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        MonoCodeBadge(fb.batchCode)
                        StatusPill(fb.status, if (fb.status == "Completed") SuccessGreen else HarvestGold)
                    }
                    Text("${fb.method} • ${fb.containerName} • ${formatDecimal(fb.startWetWeightKg, 1)} kg wet", style = MaterialTheme.typography.titleSmall)
                    Text("Started ${formatDate(fb.startDateMillis)} • Schedule: ${fb.turningSchedule}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    if (fb.qualityNotes.isNotBlank()) Text(fb.qualityNotes, style = MaterialTheme.typography.bodySmall)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (!fb.transferredToDrying) {
                            OutlinedButton(onClick = { logTempTarget = fb }) { Text("Log Temp/Turn") }
                            FilledTonalButton(onClick = { transferTarget = fb }) { Text("Move to Drying") }
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(6.dp)); SectionHeader("Drying Batches (${dryings.size})") }
        items(dryings, key = { it.id }) { db ->
            val recPct = safePercent(db.finalDryWeightKg, db.initialWeightKg)
            Surface(
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        MonoCodeBadge(db.batchCode)
                        StatusPill(if (db.transferredToInventory) "In Inventory" else db.status, if (db.transferredToInventory) ForestGreen else SecondaryGreen)
                    }
                    Text("${db.method} • Initial ${formatDecimal(db.initialWeightKg, 1)} kg → Dry ${formatDecimal(db.finalDryWeightKg, 1)} kg", style = MaterialTheme.typography.titleSmall)
                    Text("Recovery: ${formatDecimal(recPct, 1)}% • Moisture: ${formatDecimal(db.moisturePercent, 1)}% • ${db.qualityGrade}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    if (!db.transferredToInventory) {
                        FilledTonalButton(onClick = { completeDryTarget = db }) { Text("Finalize & Send to Stock") }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(32.dp)) }
    }

    logTempTarget?.let { fb ->
        var temp by remember { mutableStateOf("46.5") }
        var turned by remember { mutableStateOf(true) }
        var note by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { logTempTarget = null },
            title = { Text("Log ${fb.batchCode}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    CacaoTextField(temp, { temp = it }, "Core Temperature (°C)", keyboardType = KeyboardType.Decimal)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = turned, onCheckedChange = { turned = it })
                        Text("Bean mass turned")
                    }
                    CacaoTextField(note, { note = it }, "Aroma / Observation")
                }
            },
            confirmButton = {
                Button(onClick = {
                    scope.launch {
                        vm.repository.addFermentationLog(FermentationObservationEntity(newUuid(), fb.id, nowMillis(), temp.toDoubleOrNull() ?: 0.0, turned, note))
                        vm.repository.saveFermentation(fb.copy(qualityNotes = "Last: ${temp}°C ${if (turned) "(Turned)" else ""} $note".trim()))
                        vm.showMessage("Fermentation observation saved")
                    }
                    logTempTarget = null
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { logTempTarget = null }) { Text("Cancel") } }
        )
    }

    transferTarget?.let { fb ->
        var method by remember { mutableStateOf("Solar Dryer") }
        AlertDialog(
            onDismissRequest = { transferTarget = null },
            title = { Text("Transfer to Drying") },
            text = { CacaoDropdownField("Drying Method", method, listOf("Solar Dryer", "Sun Drying", "Raised Table", "Mechanical"), { method = it }) },
            confirmButton = {
                Button(onClick = {
                    scope.launch {
                        val res = vm.repository.transferFermentationToDrying(fb.id, "DRY-${(100..999).random()}", method)
                        vm.showMessage(res.fold({ "Moved to drying batch!" }, { it.message ?: "Transfer failed" }))
                    }
                    transferTarget = null
                }) { Text("Transfer") }
            },
            dismissButton = { TextButton(onClick = { transferTarget = null }) { Text("Cancel") } }
        )
    }

    completeDryTarget?.let { db ->
        var dryKg by remember { mutableStateOf(if (db.finalDryWeightKg > 0) db.finalDryWeightKg.toString() else formatFixed(db.initialWeightKg * 0.38, 1)) }
        var moisture by remember { mutableStateOf("7.0") }
        var grade by remember { mutableStateOf("Grade A") }
        var cost by remember { mutableStateOf("180") }
        AlertDialog(
            onDismissRequest = { completeDryTarget = null },
            title = { Text("Complete & Move to Inventory") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    CacaoTextField(dryKg, { dryKg = it }, "Final Dry Weight (kg)", keyboardType = KeyboardType.Decimal)
                    CacaoTextField(moisture, { moisture = it }, "Moisture Reading (%)", keyboardType = KeyboardType.Decimal)
                    CacaoDropdownField("Quality Grade", grade, listOf("Grade A", "Grade B", "Grade C", "Substandard"), { grade = it })
                    CacaoTextField(cost, { cost = it }, "Unit Cost / kg", keyboardType = KeyboardType.Decimal)
                }
            },
            confirmButton = {
                Button(onClick = {
                    scope.launch {
                        vm.repository.saveDrying(db.copy(finalDryWeightKg = dryKg.toDoubleOrNull() ?: 0.0, moisturePercent = moisture.toDoubleOrNull() ?: 7.0, qualityGrade = grade))
                        val res = vm.repository.transferDryingToInventory(db.id, parseMoneyToMinor(cost) ?: 0L)
                        vm.showMessage(res.fold({ "Added dried beans to inventory!" }, { it.message ?: "Transfer failed" }))
                    }
                    completeDryTarget = null
                }) { Text("Transfer") }
            },
            dismissButton = { TextButton(onClick = { completeDryTarget = null }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun PestsTab(vm: CacaoAppViewModel, openNewOnMount: Boolean, onConsume: () -> Unit) {
    val refs by vm.pestReferences.collectAsStateWithLifecycle()
    val recs by vm.pestRecords.collectAsStateWithLifecycle()
    val farms by vm.farms.collectAsStateWithLifecycle()
    val selectedFarmId by vm.selectedFarmId.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()

    var showLibrary by remember { mutableStateOf(false) }
    var showAdd by remember { mutableStateOf(false) }
    var expandedRefId by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(openNewOnMount) { if (openNewOnMount) { showAdd = true; onConsume() } }

    Scaffold(
        floatingActionButton = {
            if (!showLibrary) {
                FloatingActionButton(onClick = { showAdd = true }, containerColor = MaterialTheme.colorScheme.primary) {
                    Icon(Icons.Default.Add, contentDescription = "Report pest")
                }
            }
        }
    ) { pad ->
        Column(modifier = Modifier.fillMaxSize().padding(pad)) {
            Row(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = !showLibrary, onClick = { showLibrary = false }, label = { Text("Observations (${recs.size})") })
                FilterChip(selected = showLibrary, onClick = { showLibrary = true }, label = { Text("Reference Guide (${refs.size})") })
            }
            LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                item {
                    InfoBanner("Do not invent or apply unverified pesticide rates. Consult official DA/ATI product labels. Visual photos are not confirmed diagnoses.")
                }
                if (showLibrary) {
                    items(refs, key = { it.id }) { ref ->
                        val expanded = expandedRefId == ref.id
                        Surface(
                            onClick = { expandedRefId = if (expanded) null else ref.id },
                            shape = MaterialTheme.shapes.medium,
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(ref.commonName, style = MaterialTheme.typography.titleSmall)
                                        Text(ref.scientificName, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    StatusPill(ref.category, if (ref.category == "Disease") ErrorRed else CacaoBrown)
                                }
                                if (expanded) {
                                    HorizontalDivider()
                                    Text(ref.description, style = MaterialTheme.typography.bodySmall)
                                    Text("Symptoms: ${ref.symptoms}", style = MaterialTheme.typography.bodySmall)
                                    Text("Damage: ${ref.visibleDamage}", style = MaterialTheme.typography.bodySmall)
                                    Text("Prevention: ${ref.prevention}", style = MaterialTheme.typography.bodySmall)
                                    Text("IPM Guidance: ${ref.ipmGuidance}", style = MaterialTheme.typography.bodySmall, color = ForestGreen)
                                    Text("Source: ${ref.referenceSources} (${ref.reviewDate})", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                } else {
                    if (recs.isEmpty()) {
                        item { EmptyFarmState("No Pest Observations", "Log weekly scouting findings to track pod damage % and schedule follow-up checks.", "Report Pest") { showAdd = true } }
                    }
                    items(recs, key = { it.id }) { p ->
                        val podPct = safePercent(p.damagedPods.toDouble(), p.inspectedPods.toDouble())
                        Surface(
                            shape = MaterialTheme.shapes.medium,
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(p.pestName, style = MaterialTheme.typography.titleSmall)
                                    StatusPill(p.severity, if (p.severity in listOf("High", "Critical")) ErrorRed else HarvestGold)
                                }
                                Text("${formatDate(p.observationDateMillis)} • Infestation: ${formatDecimal(podPct, 1)}% (${p.damagedPods}/${p.inspectedPods} pods)", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                if (p.actionTaken.isNotBlank()) Text("Action: ${p.actionTaken}", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
                item { Spacer(Modifier.height(72.dp)) }
            }
        }
    }

    if (showAdd && farms.isNotEmpty()) {
        var pestName by remember { mutableStateOf(refs.firstOrNull()?.commonName ?: "Cacao Pod Borer (CPB)") }
        var inspected by remember { mutableStateOf("200") }
        var damaged by remember { mutableStateOf("18") }
        var severity by remember { mutableStateOf("Moderate") }
        var action by remember { mutableStateOf("") }
        var labelNote by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showAdd = false },
            title = { Text("Report Pest Observation") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    CacaoDropdownField("Pest / Disease", pestName, refs.map { it.commonName }.ifEmpty { listOf("Cacao Pod Borer (CPB)", "Black Pod Rot") }, { pestName = it })
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CacaoTextField(inspected, { inspected = it }, "Inspected Pods", Modifier.weight(1f), KeyboardType.Number)
                        CacaoTextField(damaged, { damaged = it }, "Damaged Pods", Modifier.weight(1f), KeyboardType.Number)
                    }
                    CacaoDropdownField("Severity", severity, listOf("Low", "Moderate", "High", "Critical"), { severity = it })
                    CacaoTextField(action, { action = it }, "Cultural Action Taken")
                    CacaoTextField(labelNote, { labelNote = it }, "Verified Label Note (Optional)")
                }
            },
            confirmButton = {
                Button(onClick = {
                    val fid = selectedFarmId.ifEmpty { farms.first().id }
                    scope.launch {
                        vm.repository.savePestRecord(
                            PestRecordEntity(newUuid(), fid, "", pestName, nowMillis(), 50, 5, inspected.toIntOrNull() ?: 0, damaged.toIntOrNull() ?: 0, severity, action, labelNote)
                        )
                        vm.showMessage("Pest observation recorded")
                    }
                    showAdd = false
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showAdd = false }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun FertilizerTab(vm: CacaoAppViewModel, openNewOnMount: Boolean, onConsume: () -> Unit) {
    val products by vm.fertilizerProducts.collectAsStateWithLifecycle()
    val logs by vm.fertilizerLogs.collectAsStateWithLifecycle()
    val soils by vm.soilAnalyses.collectAsStateWithLifecycle()
    val farms by vm.farms.collectAsStateWithLifecycle()
    val selectedFarmId by vm.selectedFarmId.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()

    var showAddProd by remember { mutableStateOf(false) }
    var showAddLog by remember { mutableStateOf(false) }
    var showAddSoil by remember { mutableStateOf(false) }

    LaunchedEffect(openNewOnMount) { if (openNewOnMount) { showAddLog = true; onConsume() } }

    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilledTonalButton(onClick = { showAddProd = true }) { Text("+ Stock") }
                Button(onClick = { showAddLog = true }, enabled = products.isNotEmpty() && farms.isNotEmpty()) { Text("+ Application") }
                OutlinedButton(onClick = { showAddSoil = true }, enabled = farms.isNotEmpty()) { Text("+ Soil Test") }
            }
        }
        item { SectionHeader("Fertilizer Inventory (${products.size})") }
        items(products, key = { it.id }) { p ->
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(modifier = Modifier.padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(p.name, style = MaterialTheme.typography.titleSmall)
                        Text("${p.classification} • NPK ${p.npkComposition.ifBlank { "N/A" }}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    StatusPill("${formatDecimal(p.remainingKg, 1)} kg left", if (p.remainingKg < 25) ErrorRed else ForestGreen)
                }
            }
        }
        item { SectionHeader("Recent Applications (${logs.size})") }
        items(logs, key = { it.id }) { l ->
            Surface(shape = MaterialTheme.shapes.medium, color = MaterialTheme.colorScheme.surface, modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(l.fertilizerName, style = MaterialTheme.typography.titleSmall)
                        Text("${formatDate(l.applicationDateMillis)} • ${l.treeCount} trees × ${formatDecimal(l.gramsPerTree, 0)} g", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Text("${formatDecimal(l.totalKgApplied, 1)} kg", style = MaterialTheme.typography.titleSmall, color = CacaoBrown)
                }
            }
        }
        item { SectionHeader("Soil Analysis (${soils.size})") }
        items(soils, key = { it.id }) { s ->
            Surface(shape = MaterialTheme.shapes.medium, color = MaterialTheme.colorScheme.surface, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("pH ${formatDecimal(s.ph, 1)} • OM ${formatDecimal(s.organicMatterPercent, 1)}%", style = MaterialTheme.typography.titleSmall)
                    Text("N:${s.nitrogen} P:${s.phosphorus} K:${s.potassium} • ${s.labName}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
        item { Spacer(Modifier.height(40.dp)) }
    }

    if (showAddProd) {
        var name by remember { mutableStateOf("") }
        var cls by remember { mutableStateOf("Organic") }
        var npk by remember { mutableStateOf("2-1-2") }
        var kg by remember { mutableStateOf("100") }
        var priceKg by remember { mutableStateOf("25") }
        AlertDialog(
            onDismissRequest = { showAddProd = false },
            title = { Text("Add Fertilizer Stock") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    CacaoTextField(name, { name = it }, "Product Name *")
                    CacaoDropdownField("Type", cls, listOf("Organic", "Inorganic"), { cls = it })
                    CacaoTextField(npk, { npk = it }, "NPK Composition")
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CacaoTextField(kg, { kg = it }, "Purchased kg", Modifier.weight(1f), KeyboardType.Decimal)
                        CacaoTextField(priceKg, { priceKg = it }, "Price / kg", Modifier.weight(1f), KeyboardType.Decimal)
                    }
                }
            },
            confirmButton = {
                Button(enabled = name.isNotBlank(), onClick = {
                    val qty = kg.toDoubleOrNull() ?: 0.0
                    val pk = parseMoneyToMinor(priceKg) ?: 0L
                    scope.launch {
                        vm.repository.saveFertilizerProduct(FertilizerProductEntity(newUuid(), name.trim(), "Granular", cls, npk, "", nowMillis(), qty, qty, pk, (pk * qty).toLong()))
                        vm.showMessage("Fertilizer added to inventory")
                    }
                    showAddProd = false
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showAddProd = false }) { Text("Cancel") } }
        )
    }

    if (showAddLog && products.isNotEmpty() && farms.isNotEmpty()) {
        var selectedName by remember { mutableStateOf(products.first().name) }
        var trees by remember { mutableStateOf("200") }
        var gPerTree by remember { mutableStateOf("250") }
        AlertDialog(
            onDismissRequest = { showAddLog = false },
            title = { Text("Log Fertilizer Application") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    CacaoDropdownField("Fertilizer", selectedName, products.map { it.name }, { selectedName = it })
                    CacaoTextField(trees, { trees = it }, "Number of Trees", keyboardType = KeyboardType.Number)
                    CacaoTextField(gPerTree, { gPerTree = it }, "Approved Grams / Tree", keyboardType = KeyboardType.Decimal)
                }
            },
            confirmButton = {
                Button(onClick = {
                    val prod = products.firstOrNull { it.name == selectedName } ?: return@Button
                    val tCount = trees.toIntOrNull() ?: 0
                    val gpt = gPerTree.toDoubleOrNull() ?: 0.0
                    val totalKg = tCount * gpt / 1000.0
                    scope.launch {
                        val res = vm.repository.saveFertilizerApplication(
                            FertilizerLogEntity(newUuid(), selectedFarmId.ifEmpty { farms.first().id }, "", prod.id, prod.name, nowMillis(), tCount, gpt, totalKg, (totalKg * prod.pricePerKgMinor).toLong())
                        )
                        vm.showMessage(res.fold({ "Application logged & stock updated" }, { it.message ?: "Failed" }))
                    }
                    showAddLog = false
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showAddLog = false }) { Text("Cancel") } }
        )
    }

    if (showAddSoil && farms.isNotEmpty()) {
        var ph by remember { mutableStateOf("6.0") }
        var om by remember { mutableStateOf("3.5") }
        var lab by remember { mutableStateOf("") }
        var rec by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAddSoil = false },
            title = { Text("Record Soil Analysis") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CacaoTextField(ph, { ph = it }, "Soil pH", Modifier.weight(1f), KeyboardType.Decimal)
                        CacaoTextField(om, { om = it }, "Organic Matter %", Modifier.weight(1f), KeyboardType.Decimal)
                    }
                    CacaoTextField(lab, { lab = it }, "Laboratory Name")
                    CacaoTextField(rec, { rec = it }, "Lab Recommendations")
                }
            },
            confirmButton = {
                Button(onClick = {
                    scope.launch {
                        vm.repository.saveSoilAnalysis(SoilAnalysisEntity(newUuid(), selectedFarmId.ifEmpty { farms.first().id }, "", nowMillis(), ph.toDoubleOrNull() ?: 6.0, "Medium", "Medium", "Medium", om.toDoubleOrNull() ?: 0.0, lab, rec))
                        vm.showMessage("Soil analysis saved")
                    }
                    showAddSoil = false
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showAddSoil = false }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun FinanceTab(vm: CacaoAppViewModel, openNewOnMount: Boolean, defaultExpense: Boolean, onConsume: () -> Unit) {
    val txs by vm.transactions.collectAsStateWithLifecycle()
    val farms by vm.farms.collectAsStateWithLifecycle()
    val selectedFarmId by vm.selectedFarmId.collectAsStateWithLifecycle()
    val prefs by vm.prefs.collectAsStateWithLifecycle()
    val sales by vm.sales.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()

    val currency = prefs.currencyCode
    var filter by remember { mutableStateOf("All") }
    var showAdd by remember { mutableStateOf(false) }
    var isExpense by remember { mutableStateOf(defaultExpense) }

    LaunchedEffect(openNewOnMount) { if (openNewOnMount) { isExpense = defaultExpense; showAdd = true; onConsume() } }

    val farmTx = txs.filter { selectedFarmId.isEmpty() || it.farmId == selectedFarmId }
    val filtered = when (filter) {
        "Income" -> farmTx.filter { it.type == "INCOME" }
        "Expenses" -> farmTx.filter { it.type == "EXPENSE" }
        "CapEx" -> farmTx.filter { it.isCapitalExpenditure }
        else -> farmTx
    }
    val totalInc = farmTx.filter { it.type == "INCOME" }.sumOf { it.amountMinor }
    val totalOpEx = farmTx.filter { it.type == "EXPENSE" && !it.isCapitalExpenditure }.sumOf { it.amountMinor }
    val totalCapEx = farmTx.filter { it.type == "EXPENSE" && it.isCapitalExpenditure }.sumOf { it.amountMinor }
    val receivables = sales.sumOf { (it.totalAmountMinor - it.amountPaidMinor).coerceAtLeast(0L) }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = { showAdd = true }, containerColor = MaterialTheme.colorScheme.primary) {
                Icon(Icons.Default.Add, contentDescription = "Add transaction")
            }
        }
    ) { pad ->
        LazyColumn(modifier = Modifier.fillMaxSize().padding(pad), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    KpiCard("Operating Profit", formatMoney(totalInc - totalOpEx, currency, false), Modifier.weight(1f), "Margin ${formatDecimal(if (totalInc > 0) (totalInc - totalOpEx) * 100.0 / totalInc else 0.0, 1)}%", accentColor = ForestGreen)
                    KpiCard("Receivables", formatMoney(receivables, currency, false), Modifier.weight(1f), "CapEx: ${formatMoney(totalCapEx, currency, false)}", accentColor = HarvestGold)
                }
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("All", "Income", "Expenses", "CapEx").forEach { f ->
                        FilterChip(selected = filter == f, onClick = { filter = f }, label = { Text(f) })
                    }
                }
            }
            items(filtered, key = { it.id }) { tx ->
                Surface(shape = MaterialTheme.shapes.medium, color = MaterialTheme.colorScheme.surface, modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text(tx.category, style = MaterialTheme.typography.titleSmall)
                                if (tx.isCapitalExpenditure) StatusPill("CapEx", CacaoBrown)
                            }
                            Text("${formatDate(tx.transactionDateMillis)} • ${tx.description.ifBlank { tx.paymentMethod }}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Text(
                            text = (if (tx.type == "INCOME") "+" else "-") + formatMoney(tx.amountMinor, currency),
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (tx.type == "INCOME") SuccessGreen else ErrorRed
                        )
                    }
                }
            }
            item { Spacer(Modifier.height(72.dp)) }
        }
    }

    if (showAdd && farms.isNotEmpty()) {
        val incCats = listOf("Dry cacao bean sales", "Wet cacao bean sales", "Cacao seedling sales", "Tablea sales", "Chocolate sales", "Coconut sales", "Intercropping income", "Other income")
        val expCats = listOf("Labor", "Fertilizers", "Farm supplies", "Pest management", "Transportation", "Electricity", "Water", "Irrigation", "Equipment", "Equipment maintenance", "Land rental", "Processing", "Packaging", "Marketing", "Other expenses")
        var cat by remember(isExpense) { mutableStateOf(if (isExpense) expCats.first() else incCats.first()) }
        var amount by remember { mutableStateOf("") }
        var desc by remember { mutableStateOf("") }
        var capEx by remember { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { showAdd = false },
            title = { Text("Record Transaction") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = !isExpense, onClick = { isExpense = false; cat = incCats.first() }, label = { Text("Income") })
                        FilterChip(selected = isExpense, onClick = { isExpense = true; cat = expCats.first() }, label = { Text("Expense") })
                    }
                    CacaoDropdownField("Category", cat, if (isExpense) expCats else incCats, { cat = it })
                    CacaoTextField(amount, { amount = it }, "Amount ($currency) *", keyboardType = KeyboardType.Decimal)
                    CacaoTextField(desc, { desc = it }, "Description")
                    if (isExpense) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = capEx, onCheckedChange = { capEx = it })
                            Text("Capital Expenditure (CapEx)")
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    val minor = parseMoneyToMinor(amount) ?: return@Button
                    scope.launch {
                        vm.repository.saveTransaction(
                            TransactionEntity(newUuid(), selectedFarmId.ifEmpty { farms.first().id }, "", if (isExpense) "EXPENSE" else "INCOME", cat, minor, desc.trim(), "Cash", capEx, true, "MANUAL", "", null, "", nowMillis())
                        )
                        vm.showMessage("Transaction recorded")
                    }
                    showAdd = false
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showAdd = false }) { Text("Cancel") } }
        )
    }
}
