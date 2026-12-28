package com.cacaofarm.assistant.presentation.calculators

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.cacaofarm.assistant.domain.calculator.CacaoCalculators
import com.cacaofarm.assistant.domain.calculator.CalculatorDef
import com.cacaofarm.assistant.export.ReportExporter
import com.cacaofarm.assistant.presentation.CacaoAppViewModel
import com.cacaofarm.assistant.presentation.components.*
import com.cacaofarm.assistant.presentation.theme.*
import com.cacaofarm.assistant.util.formatDateTime
import kotlinx.coroutines.launch

@Composable
fun CalculatorsScreen(vm: CacaoAppViewModel, onBack: () -> Unit) {
    val allCalcs = remember { CacaoCalculators.all() }
    val history by vm.calculatorHistory.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val scope = rememberCoroutineScope()

    var selectedCalc by remember { mutableStateOf<CalculatorDef?>(null) }
    var showHistory by remember { mutableStateOf(false) }
    var catFilter by remember { mutableStateOf("All") }

    val cats = listOf("All", "Field", "Agronomy", "Harvest", "Postharvest", "Finance", "Operations", "Processing", "Utility")
    val filtered = if (catFilter == "All") allCalcs else allCalcs.filter { it.category == catFilter }

    if (selectedCalc != null) {
        val calc = selectedCalc!!
        var inputs by remember(calc.id) { mutableStateOf(calc.fields.associate { it.key to it.defaultValue }) }
        val result = remember(inputs, calc.id) { calc.compute(inputs) }

        Scaffold(
            topBar = { SubScreenTopBar(calc.name, onBack = { selectedCalc = null }) }
        ) { pad ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(pad)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Formula", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(calc.formula, style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMono), color = ForestGreen)
                    }
                }

                calc.fields.forEach { field ->
                    if (field.isSelect) {
                        CacaoDropdownField(
                            label = field.label,
                            selected = inputs[field.key] ?: field.defaultValue,
                            options = field.options,
                            onSelected = { inputs = inputs + (field.key to it) }
                        )
                    } else {
                        CacaoTextField(
                            value = inputs[field.key] ?: "",
                            onValueChange = { inputs = inputs + (field.key to it) },
                            label = field.label,
                            keyboardType = KeyboardType.Decimal
                        )
                    }
                }

                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = if (result.error != null) ErrorContainerLight else MaterialTheme.colorScheme.primaryContainer,
                    border = BorderStroke(1.dp, if (result.error != null) ErrorRed else ForestGreen.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (result.error != null) {
                            Text(result.error, style = MaterialTheme.typography.titleSmall, color = ErrorRed)
                        } else {
                            Text(result.primaryLabel, style = MaterialTheme.typography.labelMedium, color = ForestGreenDark)
                            Text(result.primaryValue, style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold), color = ForestGreen)
                            if (result.details.isNotEmpty()) {
                                HorizontalDivider(color = ForestGreen.copy(alpha = 0.2f))
                                result.details.forEach { (k, v) ->
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text(k, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text(v, style = MaterialTheme.typography.titleSmall, color = ForestGreenDark)
                                    }
                                }
                            }
                            Text(result.assumptionNote, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }

                val shareSummary = buildString {
                    appendLine("${calc.name} (Cacao Farm Assistant)")
                    inputs.forEach { (k, v) -> appendLine("- $k: $v") }
                    appendLine("Result: ${result.primaryLabel} = ${result.primaryValue}")
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { inputs = calc.fields.associate { it.key to it.defaultValue } }, modifier = Modifier.weight(1f)) {
                        Text("Reset")
                    }
                    Button(
                        enabled = result.error == null,
                        onClick = {
                            scope.launch {
                                vm.repository.saveCalculatorHistory(
                                    calc.name,
                                    inputs.entries.joinToString(", ") { "${it.key}=${it.value}" },
                                    "${result.primaryLabel}: ${result.primaryValue}"
                                )
                                vm.showMessage("Calculation saved to history")
                            }
                        },
                        modifier = Modifier.weight(1f)
                    ) { Text("Save") }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilledTonalButton(
                        onClick = {
                            clipboard.setText(AnnotatedString(shareSummary))
                            vm.showMessage("Result copied")
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Copy")
                    }
                    FilledTonalButton(
                        onClick = { ReportExporter.shareText(context, calc.name, shareSummary) },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Share")
                    }
                }
            }
        }
        return
    }

    Scaffold(
        topBar = {
            SubScreenTopBar(
                title = "20 Farm Calculators",
                onBack = onBack,
                actions = {
                    TextButton(onClick = { showHistory = !showHistory }) {
                        Text(if (showHistory) "Tools" else "History (${history.size})")
                    }
                }
            )
        }
    ) { pad ->
        Column(modifier = Modifier.fillMaxSize().padding(pad)) {
            if (!showHistory) {
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    cats.forEach { c ->
                        FilterChip(selected = catFilter == c, onClick = { catFilter = c }, label = { Text(c) })
                    }
                }
                LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(filtered, key = { it.id }) { calc ->
                        Surface(
                            onClick = { selectedCalc = calc },
                            shape = MaterialTheme.shapes.medium,
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                MonoCodeBadge("#${calc.id.toString().padStart(2, '0')}")
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(calc.name, style = MaterialTheme.typography.titleSmall)
                                    Text(calc.shortDesc, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                StatusPill(calc.category, ForestGreen)
                            }
                        }
                    }
                }
            } else {
                LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (history.isEmpty()) {
                        item { InfoBanner("No saved calculations yet. Open any calculator and tap Save to store results offline.") }
                    }
                    items(history, key = { it.id }) { h ->
                        Surface(shape = MaterialTheme.shapes.medium, color = MaterialTheme.colorScheme.surface, modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(h.calculatorName, style = MaterialTheme.typography.titleSmall)
                                    IconButton(onClick = { scope.launch { vm.repository.deleteCalculatorHistory(h.id) } }) {
                                        Icon(Icons.Default.DeleteOutline, contentDescription = "Delete history", tint = ErrorRed)
                                    }
                                }
                                Text(h.resultSummary, style = MaterialTheme.typography.titleSmall, color = ForestGreen)
                                Text("${h.inputSummary} • ${formatDateTime(h.savedAtMillis)}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }
    }
}
