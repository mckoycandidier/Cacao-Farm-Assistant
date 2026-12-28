package com.cacaofarm.assistant.presentation.farm

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.cacaofarm.assistant.data.local.entity.CacaoVarietyEntity
import com.cacaofarm.assistant.data.local.entity.FarmEntity
import com.cacaofarm.assistant.data.local.entity.FarmZoneEntity
import com.cacaofarm.assistant.data.local.entity.TreeRecordEntity
import com.cacaofarm.assistant.presentation.CacaoAppViewModel
import com.cacaofarm.assistant.presentation.components.*
import com.cacaofarm.assistant.presentation.theme.*
import com.cacaofarm.assistant.util.*
import kotlinx.coroutines.launch

@Composable
fun MyFarmScreen(vm: CacaoAppViewModel) {
    val farms by vm.farms.collectAsStateWithLifecycle()
    val zones by vm.zones.collectAsStateWithLifecycle()
    val varieties by vm.varieties.collectAsStateWithLifecycle()
    val treeRecords by vm.treeRecords.collectAsStateWithLifecycle()
    val selectedFarmId by vm.selectedFarmId.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()

    var tab by remember { mutableIntStateOf(0) }
    var search by remember { mutableStateOf("") }

    var showFarmDialog by remember { mutableStateOf<FarmEntity?>(null) }
    var showNewFarm by remember { mutableStateOf(false) }
    var showZoneDialog by remember { mutableStateOf<FarmZoneEntity?>(null) }
    var showNewZone by remember { mutableStateOf(false) }
    var showTreeDialog by remember { mutableStateOf(false) }
    var deleteConfirmFarm by remember { mutableStateOf<FarmEntity?>(null) }
    var deleteConfirmZone by remember { mutableStateOf<FarmZoneEntity?>(null) }
    var deleteConfirmTree by remember { mutableStateOf<TreeRecordEntity?>(null) }

    val farmZones = zones.filter { (selectedFarmId.isEmpty() || it.farmId == selectedFarmId) && it.name.contains(search, true) }
    val farmTrees = treeRecords.filter { (selectedFarmId.isEmpty() || it.farmId == selectedFarmId) && (it.tagCode.contains(search, true) || it.varietyCode.contains(search, true)) }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    when (tab) {
                        0 -> showNewFarm = true
                        1 -> if (farms.isNotEmpty()) showNewZone = true else showNewFarm = true
                        else -> if (farms.isNotEmpty()) showTreeDialog = true else showNewFarm = true
                    }
                },
                containerColor = MaterialTheme.colorScheme.primary,
                modifier = Modifier.testTag("my_farm_fab")
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add")
            }
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            PrimaryTabRow(selectedTabIndex = tab) {
                Tab(selected = tab == 0, onClick = { tab = 0 }, text = { Text("Farms (${farms.size})") })
                Tab(selected = tab == 1, onClick = { tab = 1 }, text = { Text("Zones (${farmZones.size})") })
                Tab(selected = tab == 2, onClick = { tab = 2 }, text = { Text("Trees") })
            }

            if (tab > 0) {
                OutlinedTextField(
                    value = search,
                    onValueChange = { search = it },
                    placeholder = { Text(if (tab == 1) "Search zones…" else "Search tag or variety…") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp)
                )
            }

            when (tab) {
                0 -> {
                    if (farms.isEmpty()) {
                        EmptyFarmState(
                            "No Farms Created",
                            "Create unlimited cacao farm profiles or load the sample 2-hectare farm.",
                            "Add First Farm",
                            onAction = { showNewFarm = true }
                        )
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(farms, key = { it.id }) { farm ->
                                val isSel = farm.id == selectedFarmId
                                val zCount = zones.count { it.farmId == farm.id }
                                val tCount = zones.filter { it.farmId == farm.id }.sumOf { it.totalTrees }
                                Surface(
                                    shape = MaterialTheme.shapes.large,
                                    color = MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(if (isSel) 2.dp else 1.dp, if (isSel) ForestGreen else MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(farm.name, style = MaterialTheme.typography.titleMedium)
                                                Text("${farm.municipality}, ${farm.province}".trim(' ', ',').ifBlank { farm.country }, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            }
                                            if (isSel) StatusPill("Active", ForestGreen)
                                            if (farm.isDemo) StatusPill("Demo", HarvestGold)
                                        }
                                        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                                            Text("${formatDecimal(farm.totalAreaHa, 2)} ha", style = MaterialTheme.typography.labelLarge, color = ForestGreen)
                                            Text("$zCount zones", style = MaterialTheme.typography.labelLarge, color = SecondaryGreen)
                                            Text("$tCount trees", style = MaterialTheme.typography.labelLarge, color = CacaoBrown)
                                        }
                                        Text("Soil: ${farm.soilType} • Elev: ${formatDecimal(farm.elevationMeters, 0)}m • Irrigation: ${if (farm.irrigationAvailable) "Yes" else "No"}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            if (!isSel) {
                                                FilledTonalButton(onClick = { vm.selectFarm(farm.id) }) { Text("Select") }
                                            }
                                            OutlinedButton(onClick = { showFarmDialog = farm }) { Text("Edit") }
                                            TextButton(onClick = { deleteConfirmFarm = farm }) { Text("Delete", color = ErrorRed) }
                                        }
                                    }
                                }
                            }
                            item { Spacer(Modifier.height(72.dp)) }
                        }
                    }
                }
                1 -> {
                    if (farmZones.isEmpty()) {
                        EmptyFarmState("No Production Zones", "Divide your farm into blocks or zones to monitor trees and yields per plot.", "Add Zone") { showNewZone = true }
                    } else {
                        LazyColumn(contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            items(farmZones, key = { it.id }) { z ->
                                val bearingPct = safePercent(z.bearingTrees.toDouble(), z.totalTrees.toDouble())
                                val density = safeDiv(z.totalTrees.toDouble(), z.areaHa)
                                Surface(
                                    shape = MaterialTheme.shapes.large,
                                    color = MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(z.name, style = MaterialTheme.typography.titleMedium)
                                                Text("${z.varieties} • ${formatDecimal(z.areaHa, 2)} ha • Spacing ${z.plantingDistance}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            }
                                            StatusPill("${formatDecimal(bearingPct, 0)}% bearing", ForestGreen)
                                        }
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                            Text("Total: ${z.totalTrees}", style = MaterialTheme.typography.labelMedium)
                                            Text("Bearing: ${z.bearingTrees}", style = MaterialTheme.typography.labelMedium, color = SuccessGreen)
                                            Text("Young: ${z.nonBearingTrees}", style = MaterialTheme.typography.labelMedium, color = SecondaryGreen)
                                            Text("Dead: ${z.deadTrees}", style = MaterialTheme.typography.labelMedium, color = ErrorRed)
                                        }
                                        Text("Density: ${formatDecimal(density, 0)} trees/ha • Shade: ${z.shadeTrees} • Coconut: ${z.coconutTrees}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            OutlinedButton(onClick = { showZoneDialog = z }) { Text("Edit") }
                                            TextButton(onClick = { deleteConfirmZone = z }) { Text("Delete", color = ErrorRed) }
                                        }
                                    }
                                }
                            }
                            item { Spacer(Modifier.height(72.dp)) }
                        }
                    }
                }
                2 -> {
                    val living = farmTrees.filter { it.bearingStatus != "Dead" }.sumOf { it.treeCount }
                    val bearing = farmTrees.filter { it.bearingStatus == "Bearing" }.sumOf { it.treeCount }
                    val mortality = farmTrees.sumOf { it.mortalityCount }
                    val totalTracked = (living + mortality).coerceAtLeast(1)
                    val totalArea = zones.filter { selectedFarmId.isEmpty() || it.farmId == selectedFarmId }.sumOf { it.areaHa }
                    val density = safeDiv(living.toDouble(), totalArea)
                    val byVariety = farmTrees.groupBy { it.varietyCode }.map { (v, list) ->
                        val estYield = list.filter { it.bearingStatus == "Bearing" }.sumOf { it.treeCount * it.estimatedYieldKgPerTree }
                        BarDatum(v, estYield.toFloat())
                    }

                    LazyColumn(contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        item {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                KpiCard("Living Trees", "$living", Modifier.weight(1f), "${formatDecimal(safePercent(bearing.toDouble(), living.toDouble()), 1)}% bearing", accentColor = ForestGreen)
                                KpiCard("Mortality", "${formatDecimal(safePercent(mortality.toDouble(), totalTracked.toDouble()), 1)}%", Modifier.weight(1f), "${formatDecimal(density, 0)} / ha", accentColor = CacaoBrown)
                            }
                        }
                        if (byVariety.isNotEmpty()) {
                            item {
                                ChartCard("Est. Annual Dry Yield by Variety", "Based on bearing tree inventory records") {
                                    HorizontalBreakdownBars(byVariety, listOf(ForestGreen, SecondaryGreen, HarvestGold, CacaoBrown))
                                }
                            }
                        }
                        items(farmTrees, key = { it.id }) { t ->
                            val zName = zones.firstOrNull { it.id == t.zoneId }?.name ?: "Farm-wide"
                            Surface(
                                shape = MaterialTheme.shapes.medium,
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                            MonoCodeBadge(t.tagCode)
                                            Text(t.varietyCode, style = MaterialTheme.typography.titleSmall)
                                        }
                                        Text("${t.treeCount} trees • $zName • ${t.propagationMethod}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text("Est. ${formatDecimal(t.estimatedYieldKgPerTree, 2)} kg/tree/yr • Mortality: ${t.mortalityCount}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        StatusPill(t.bearingStatus, if (t.bearingStatus == "Bearing") SuccessGreen else if (t.bearingStatus == "Dead") ErrorRed else HarvestGold)
                                        IconButton(onClick = { deleteConfirmTree = t }) {
                                            Icon(Icons.Default.DeleteOutline, contentDescription = "Delete tree record", tint = ErrorRed)
                                        }
                                    }
                                }
                            }
                        }
                        if (farmTrees.isEmpty()) {
                            item { EmptyFarmState("No Tree Inventory Records", "Track individual clones or grouped blocks with age, condition, and yield estimates.", "Add Tree Record") { showTreeDialog = true } }
                        }
                        item { Spacer(Modifier.height(72.dp)) }
                    }
                }
            }
        }
    }

    if (showNewFarm || showFarmDialog != null) {
        FarmFormDialog(
            initial = showFarmDialog,
            onDismiss = { showNewFarm = false; showFarmDialog = null },
            onSave = { entity ->
                scope.launch {
                    vm.repository.saveFarm(entity)
                    if (selectedFarmId.isEmpty()) vm.selectFarm(entity.id)
                    vm.showMessage("Farm saved locally")
                }
                showNewFarm = false; showFarmDialog = null
            }
        )
    }

    if (showNewZone || showZoneDialog != null) {
        ZoneFormDialog(
            farmId = selectedFarmId.ifEmpty { farms.first().id },
            initial = showZoneDialog,
            onDismiss = { showNewZone = false; showZoneDialog = null },
            onSave = { z ->
                scope.launch { vm.repository.saveZone(z); vm.showMessage("Zone saved") }
                showNewZone = false; showZoneDialog = null
            }
        )
    }

    if (showTreeDialog) {
        TreeFormDialog(
            farmId = selectedFarmId.ifEmpty { farms.first().id },
            zones = zones.filter { it.farmId == selectedFarmId.ifEmpty { farms.first().id } },
            varieties = varieties.map { it.code }.ifEmpty { listOf("UF18", "CCN51", "BR25", "W10") },
            onDismiss = { showTreeDialog = false },
            onSave = { tr ->
                scope.launch { vm.repository.saveTreeRecord(tr); vm.showMessage("Tree record saved") }
                showTreeDialog = false
            }
        )
    }

    deleteConfirmFarm?.let { f ->
        ConfirmDeleteDialog("Delete Farm?", "This will permanently delete '${f.name}' and linked zones/records.", onConfirm = {
            scope.launch { vm.repository.deleteFarm(f.id); vm.showMessage("Farm deleted") }
            deleteConfirmFarm = null
        }, onDismiss = { deleteConfirmFarm = null })
    }
    deleteConfirmZone?.let { z ->
        ConfirmDeleteDialog("Delete Zone?", "Remove '${z.name}' from this farm?", onConfirm = {
            scope.launch { vm.repository.deleteZone(z.id); vm.showMessage("Zone deleted") }
            deleteConfirmZone = null
        }, onDismiss = { deleteConfirmZone = null })
    }
    deleteConfirmTree?.let { t ->
        ConfirmDeleteDialog("Delete Tree Record?", "Remove '${t.tagCode}'?", onConfirm = {
            scope.launch { vm.repository.deleteTreeRecord(t.id) }
            deleteConfirmTree = null
        }, onDismiss = { deleteConfirmTree = null })
    }
}

@Composable
private fun FarmFormDialog(initial: FarmEntity?, onDismiss: () -> Unit, onSave: (FarmEntity) -> Unit) {
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var owner by remember { mutableStateOf(initial?.ownerName ?: "") }
    var muni by remember { mutableStateOf(initial?.municipality ?: "") }
    var prov by remember { mutableStateOf(initial?.province ?: "") }
    var area by remember { mutableStateOf(initial?.totalAreaHa?.toString() ?: "1.0") }
    var soil by remember { mutableStateOf(initial?.soilType ?: "Clay Loam") }
    var elev by remember { mutableStateOf(initial?.elevationMeters?.toString() ?: "150") }
    var intercrop by remember { mutableStateOf(initial?.intercroppingInfo ?: "") }
    var irrigation by remember { mutableStateOf(initial?.irrigationAvailable ?: false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Add Farm Profile" else "Edit Farm") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                CacaoTextField(name, { name = it }, "Farm Name *")
                CacaoTextField(owner, { owner = it }, "Owner Name")
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CacaoTextField(muni, { muni = it }, "Municipality", Modifier.weight(1f))
                    CacaoTextField(prov, { prov = it }, "Province", Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CacaoTextField(area, { area = it }, "Total Area (ha)", Modifier.weight(1f), KeyboardType.Decimal)
                    CacaoTextField(elev, { elev = it }, "Elev. (m)", Modifier.weight(1f), KeyboardType.Decimal)
                }
                CacaoTextField(soil, { soil = it }, "Soil Type")
                CacaoTextField(intercrop, { intercrop = it }, "Intercropping Notes")
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = irrigation, onCheckedChange = { irrigation = it })
                    Text("Irrigation Available", style = MaterialTheme.typography.bodyMedium)
                }
            }
        },
        confirmButton = {
            Button(
                enabled = name.isNotBlank(),
                onClick = {
                    onSave(
                        (initial ?: FarmEntity(newUuid(), name.trim(), owner.trim())).copy(
                            name = name.trim(), ownerName = owner.trim(), municipality = muni.trim(),
                            province = prov.trim(), totalAreaHa = area.toDoubleOrNull() ?: 0.0,
                            soilType = soil.trim(), elevationMeters = elev.toDoubleOrNull() ?: 0.0,
                            intercroppingInfo = intercrop.trim(), irrigationAvailable = irrigation
                        )
                    )
                }
            ) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun ZoneFormDialog(farmId: String, initial: FarmZoneEntity?, onDismiss: () -> Unit, onSave: (FarmZoneEntity) -> Unit) {
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var area by remember { mutableStateOf(initial?.areaHa?.toString() ?: "0.5") }
    var spacing by remember { mutableStateOf(initial?.plantingDistance ?: "3m x 3m") }
    var varieties by remember { mutableStateOf(initial?.varieties ?: "UF18") }
    var bearing by remember { mutableStateOf(initial?.bearingTrees?.toString() ?: "0") }
    var nonBearing by remember { mutableStateOf(initial?.nonBearingTrees?.toString() ?: "0") }
    var dead by remember { mutableStateOf(initial?.deadTrees?.toString() ?: "0") }
    var shade by remember { mutableStateOf(initial?.shadeTrees?.toString() ?: "0") }
    var coco by remember { mutableStateOf(initial?.coconutTrees?.toString() ?: "0") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Add Production Zone" else "Edit Zone") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                CacaoTextField(name, { name = it }, "Zone Name *")
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CacaoTextField(area, { area = it }, "Area (ha)", Modifier.weight(1f), KeyboardType.Decimal)
                    CacaoTextField(spacing, { spacing = it }, "Spacing", Modifier.weight(1f))
                }
                CacaoTextField(varieties, { varieties = it }, "Cacao Varieties")
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CacaoTextField(bearing, { bearing = it }, "Bearing", Modifier.weight(1f), KeyboardType.Number)
                    CacaoTextField(nonBearing, { nonBearing = it }, "Non-Bearing", Modifier.weight(1f), KeyboardType.Number)
                    CacaoTextField(dead, { dead = it }, "Dead", Modifier.weight(1f), KeyboardType.Number)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CacaoTextField(shade, { shade = it }, "Shade Trees", Modifier.weight(1f), KeyboardType.Number)
                    CacaoTextField(coco, { coco = it }, "Coconut Trees", Modifier.weight(1f), KeyboardType.Number)
                }
            }
        },
        confirmButton = {
            Button(
                enabled = name.isNotBlank(),
                onClick = {
                    val b = bearing.toIntOrNull() ?: 0
                    val nb = nonBearing.toIntOrNull() ?: 0
                    val d = dead.toIntOrNull() ?: 0
                    onSave(
                        (initial ?: FarmZoneEntity(newUuid(), farmId, name.trim())).copy(
                            name = name.trim(), areaHa = area.toDoubleOrNull() ?: 0.0,
                            plantingDistance = spacing.trim(), varieties = varieties.trim(),
                            totalTrees = b + nb + d, bearingTrees = b, nonBearingTrees = nb, deadTrees = d,
                            shadeTrees = shade.toIntOrNull() ?: 0, coconutTrees = coco.toIntOrNull() ?: 0
                        )
                    )
                }
            ) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun TreeFormDialog(
    farmId: String,
    zones: List<FarmZoneEntity>,
    varieties: List<String>,
    onDismiss: () -> Unit,
    onSave: (TreeRecordEntity) -> Unit
) {
    var tag by remember { mutableStateOf("TR-${(100..999).random()}") }
    var variety by remember { mutableStateOf(varieties.firstOrNull() ?: "UF18") }
    var zoneName by remember { mutableStateOf(zones.firstOrNull()?.name ?: "Farm-wide") }
    var count by remember { mutableStateOf("50") }
    var status by remember { mutableStateOf("Bearing") }
    var yieldKg by remember { mutableStateOf("1.3") }
    var prop by remember { mutableStateOf("Grafted") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Tree Inventory Record") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                CacaoTextField(tag, { tag = it }, "Tag / Group Code *")
                if (zones.isNotEmpty()) CacaoDropdownField("Zone", zoneName, zones.map { it.name }, { zoneName = it })
                CacaoDropdownField("Variety", variety, varieties, { variety = it })
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CacaoTextField(count, { count = it }, "Tree Count", Modifier.weight(1f), KeyboardType.Number)
                    CacaoTextField(yieldKg, { yieldKg = it }, "Est kg/tree/yr", Modifier.weight(1f), KeyboardType.Decimal)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CacaoDropdownField("Status", status, listOf("Bearing", "Non-bearing", "Dead"), { status = it }, Modifier.weight(1f))
                    CacaoDropdownField("Propagation", prop, listOf("Grafted", "Seedling", "Budded"), { prop = it }, Modifier.weight(1f))
                }
            }
        },
        confirmButton = {
            Button(
                enabled = tag.isNotBlank(),
                onClick = {
                    val zId = zones.firstOrNull { it.name == zoneName }?.id ?: ""
                    onSave(
                        TreeRecordEntity(
                            id = newUuid(), farmId = farmId, zoneId = zId, tagCode = tag.trim(),
                            isGroupRecord = (count.toIntOrNull() ?: 1) > 1,
                            treeCount = (count.toIntOrNull() ?: 1).coerceAtLeast(1),
                            varietyCode = variety, propagationMethod = prop,
                            bearingStatus = status, estimatedYieldKgPerTree = yieldKg.toDoubleOrNull() ?: 0.0
                        )
                    )
                }
            ) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
