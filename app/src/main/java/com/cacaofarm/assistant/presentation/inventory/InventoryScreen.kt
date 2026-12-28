package com.cacaofarm.assistant.presentation.inventory

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.cacaofarm.assistant.data.local.entity.InventoryItemEntity
import com.cacaofarm.assistant.presentation.CacaoAppViewModel
import com.cacaofarm.assistant.presentation.components.*
import com.cacaofarm.assistant.presentation.theme.*
import com.cacaofarm.assistant.util.*
import kotlinx.coroutines.launch

@Composable
fun InventoryScreen(vm: CacaoAppViewModel, onBack: () -> Unit) {
    val itemsList by vm.inventoryItems.collectAsStateWithLifecycle()
    val movements by vm.inventoryMovements.collectAsStateWithLifecycle()
    val farms by vm.farms.collectAsStateWithLifecycle()
    val selectedFarmId by vm.selectedFarmId.collectAsStateWithLifecycle()
    val prefs by vm.prefs.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()

    var showHistory by remember { mutableStateOf(false) }
    var showAdd by remember { mutableStateOf(false) }
    var adjustTarget by remember { mutableStateOf<InventoryItemEntity?>(null) }

    val categories = listOf(
        "Dried cacao beans", "Wet cacao beans", "Fermented cacao beans",
        "Cacao seedlings", "Fertilizers", "Farm supplies",
        "Agricultural equipment", "Tablea", "Chocolate", "Other farm products"
    )
    var catFilter by remember { mutableStateOf("All") }
    val filtered = if (catFilter == "All") itemsList else itemsList.filter { it.category == catFilter }
    val totalValMinor = itemsList.sumOf { (it.quantity * it.costPerUnitMinor).toLong() }

    Scaffold(
        topBar = { SubScreenTopBar("Inventory Management", onBack) },
        floatingActionButton = {
            if (!showHistory) {
                FloatingActionButton(onClick = { showAdd = true }, containerColor = MaterialTheme.colorScheme.primary) {
                    Icon(Icons.Default.Add, contentDescription = "Add inventory item")
                }
            }
        }
    ) { pad ->
        Column(modifier = Modifier.fillMaxSize().padding(pad)) {
            Row(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = !showHistory, onClick = { showHistory = false }, label = { Text("Stock (${itemsList.size})") })
                FilterChip(selected = showHistory, onClick = { showHistory = true }, label = { Text("Movements (${movements.size})") })
            }
            if (!showHistory) {
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    (listOf("All") + categories).forEach { c ->
                        FilterChip(selected = catFilter == c, onClick = { catFilter = c }, label = { Text(c) })
                    }
                }
                LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    item {
                        KpiCard("Estimated Inventory Valuation", formatMoney(totalValMinor, prefs.currencyCode), Modifier.fillMaxWidth(), "${itemsList.count { it.quantity <= it.lowStockThreshold }} low-stock alerts", accentColor = ForestGreen)
                    }
                    items(filtered, key = { it.id }) { it ->
                        val low = it.quantity <= it.lowStockThreshold
                        Surface(
                            shape = MaterialTheme.shapes.medium,
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, if (low) ErrorRed.copy(alpha = 0.5f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(it.name, style = MaterialTheme.typography.titleSmall)
                                        Text("${it.category} • ${it.storageLocation} • ${it.qualityGrade}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    StatusPill("${formatDecimal(it.quantity, 1)} ${it.unit}", if (low) ErrorRed else ForestGreen)
                                }
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Text("Unit cost: ${formatMoney(it.costPerUnitMinor, prefs.currencyCode)}", style = MaterialTheme.typography.bodySmall)
                                    FilledTonalButton(onClick = { adjustTarget = it }) { Text("Adjust Stock") }
                                }
                            }
                        }
                    }
                    item { Spacer(Modifier.height(72.dp)) }
                }
            } else {
                LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(movements, key = { it.id }) { m ->
                        Surface(shape = MaterialTheme.shapes.medium, color = MaterialTheme.colorScheme.surface, modifier = Modifier.fillMaxWidth()) {
                            Row(modifier = Modifier.padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(m.itemName, style = MaterialTheme.typography.titleSmall)
                                    Text("${m.movementType} • ${formatShortDate(m.movementDateMillis)} • ${m.referenceNote}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Text(
                                    (if (m.quantityDelta >= 0) "+" else "") + formatDecimal(m.quantityDelta, 1),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = if (m.quantityDelta >= 0) SuccessGreen else ErrorRed
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAdd && farms.isNotEmpty()) {
        var name by remember { mutableStateOf("") }
        var cat by remember { mutableStateOf(categories.first()) }
        var qty by remember { mutableStateOf("0") }
        var unit by remember { mutableStateOf("kg") }
        var cost by remember { mutableStateOf("180") }
        var loc by remember { mutableStateOf("Main Bodega") }
        AlertDialog(
            onDismissRequest = { showAdd = false },
            title = { Text("Add Inventory Item") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    CacaoTextField(name, { name = it }, "Product Name *")
                    CacaoDropdownField("Category", cat, categories, { cat = it })
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CacaoTextField(qty, { qty = it }, "Opening Qty", Modifier.weight(1f), KeyboardType.Decimal)
                        CacaoTextField(unit, { unit = it }, "Unit", Modifier.weight(1f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CacaoTextField(cost, { cost = it }, "Cost / Unit", Modifier.weight(1f), KeyboardType.Decimal)
                        CacaoTextField(loc, { loc = it }, "Storage", Modifier.weight(1f))
                    }
                }
            },
            confirmButton = {
                Button(enabled = name.isNotBlank(), onClick = {
                    scope.launch {
                        vm.repository.saveInventoryItem(
                            InventoryItemEntity(newUuid(), selectedFarmId.ifEmpty { farms.first().id }, name.trim(), cat, "", qty.toDoubleOrNull() ?: 0.0, unit.ifBlank { "kg" }, parseMoneyToMinor(cost) ?: 0L, loc)
                        )
                        vm.showMessage("Inventory item added")
                    }
                    showAdd = false
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showAdd = false }) { Text("Cancel") } }
        )
    }

    adjustTarget?.let { item ->
        var type by remember { mutableStateOf("STOCK_IN") }
        var qty by remember { mutableStateOf("10") }
        var note by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { adjustTarget = null },
            title = { Text("Adjust ${item.name}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    InfoBanner("Current balance: ${formatDecimal(item.quantity, 1)} ${item.unit}")
                    CacaoDropdownField("Movement Type", type, listOf("STOCK_IN", "STOCK_OUT", "DAMAGED", "ADJUSTMENT"), { type = it })
                    CacaoTextField(qty, { qty = it }, "Quantity (${item.unit})", keyboardType = KeyboardType.Decimal)
                    CacaoTextField(note, { note = it }, "Reference Note")
                }
            },
            confirmButton = {
                Button(onClick = {
                    val v = qty.toDoubleOrNull() ?: 0.0
                    val delta = if (type == "STOCK_IN" || type == "ADJUSTMENT") v else -kotlin.math.abs(v)
                    scope.launch {
                        val res = vm.repository.adjustInventory(item.id, type, delta, note.ifBlank { type })
                        vm.showMessage(res.fold({ "Stock updated" }, { it.message ?: "Blocked negative balance" }))
                    }
                    adjustTarget = null
                }) { Text("Apply") }
            },
            dismissButton = { TextButton(onClick = { adjustTarget = null }) { Text("Cancel") } }
        )
    }
}
