package com.cacaofarm.assistant.presentation.reports

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.cacaofarm.assistant.export.ReportExporter
import com.cacaofarm.assistant.presentation.CacaoAppViewModel
import com.cacaofarm.assistant.presentation.components.*
import com.cacaofarm.assistant.presentation.theme.*
import com.cacaofarm.assistant.util.*

data class ReportDef(val id: String, val title: String, val category: String)

@Composable
fun ReportsScreen(vm: CacaoAppViewModel) {
    val farms by vm.farms.collectAsStateWithLifecycle()
    val zones by vm.zones.collectAsStateWithLifecycle()
    val harvests by vm.harvests.collectAsStateWithLifecycle()
    val pests by vm.pestRecords.collectAsStateWithLifecycle()
    val ferts by vm.fertilizerLogs.collectAsStateWithLifecycle()
    val ferms by vm.fermentations.collectAsStateWithLifecycle()
    val dryings by vm.dryings.collectAsStateWithLifecycle()
    val inventory by vm.inventoryItems.collectAsStateWithLifecycle()
    val sales by vm.sales.collectAsStateWithLifecycle()
    val txs by vm.transactions.collectAsStateWithLifecycle()
    val workers by vm.workers.collectAsStateWithLifecycle()
    val attendance by vm.attendance.collectAsStateWithLifecycle()
    val payroll by vm.payroll.collectAsStateWithLifecycle()
    val selectedFarmId by vm.selectedFarmId.collectAsStateWithLifecycle()
    val prefs by vm.prefs.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val currency = prefs.currencyCode

    val reportTypes = remember {
        listOf(
            ReportDef("profile", "Farm Profile Report", "Farm"),
            ReportDef("trees", "Tree Inventory Report", "Farm"),
            ReportDef("zones", "Farm Zone Productivity", "Production"),
            ReportDef("harvest", "Harvest Report", "Production"),
            ReportDef("pest", "Pest Incidence Report", "Agronomy"),
            ReportDef("fert", "Fertilizer Usage Report", "Agronomy"),
            ReportDef("ferm", "Fermentation Report", "Postharvest"),
            ReportDef("dry", "Drying Report", "Postharvest"),
            ReportDef("inv", "Inventory Report", "Stock"),
            ReportDef("sales", "Sales Report", "Business"),
            ReportDef("recv", "Receivables Report", "Business"),
            ReportDef("ie", "Income & Expense Report", "Finance"),
            ReportDef("cash", "Cash Flow Report", "Finance"),
            ReportDef("profit", "Profitability Report", "Finance"),
            ReportDef("att", "Worker Attendance Report", "Team"),
            ReportDef("pay", "Payroll Report", "Team"),
            ReportDef("annual", "Annual Farm Performance", "Summary")
        )
    }

    var selectedReport by remember { mutableStateOf(reportTypes.first()) }
    val farm = farms.firstOrNull { it.id == selectedFarmId }
    val fZones = zones.filter { selectedFarmId.isEmpty() || it.farmId == selectedFarmId }
    val fHarvests = harvests.filter { selectedFarmId.isEmpty() || it.farmId == selectedFarmId }
    val fTx = txs.filter { selectedFarmId.isEmpty() || it.farmId == selectedFarmId }

    val reportRows: List<Pair<String, String>> = remember(selectedReport, farm, fZones, fHarvests, fTx, pests, ferts, ferms, dryings, inventory, sales, workers, attendance, payroll, currency) {
        when (selectedReport.id) {
            "profile" -> listOf(
                "Farm Name" to (farm?.name ?: "—"),
                "Owner" to (farm?.ownerName ?: "—"),
                "Location" to "${farm?.municipality ?: ""}, ${farm?.province ?: ""}".trim(' ', ','),
                "Total Area" to "${formatDecimal(farm?.totalAreaHa ?: 0.0, 2)} ha",
                "Soil Type" to (farm?.soilType ?: "—"),
                "Elevation" to "${formatDecimal(farm?.elevationMeters ?: 0.0, 0)} m",
                "Irrigation" to if (farm?.irrigationAvailable == true) "Yes" else "No"
            )
            "trees" -> listOf(
                "Total Trees" to fZones.sumOf { it.totalTrees }.toString(),
                "Bearing Trees" to fZones.sumOf { it.bearingTrees }.toString(),
                "Non-Bearing Trees" to fZones.sumOf { it.nonBearingTrees }.toString(),
                "Dead Trees" to fZones.sumOf { it.deadTrees }.toString(),
                "Shade Trees" to fZones.sumOf { it.shadeTrees }.toString(),
                "Coconut Trees" to fZones.sumOf { it.coconutTrees }.toString()
            )
            "zones" -> fZones.map { z -> z.name to "${z.totalTrees} trees • ${formatDecimal(fHarvests.filter { it.zoneId == z.id }.sumOf { it.wetBeanWeightKg }, 1)} kg wet" }
            "harvest" -> fHarvests.map { h -> "${h.harvestCode} (${formatShortDate(h.harvestDateMillis)})" to "${formatDecimal(h.wetBeanWeightKg, 1)} kg • ${h.totalPods} pods" }
            "pest" -> pests.map { p -> "${p.pestName} (${formatShortDate(p.observationDateMillis)})" to "${formatDecimal(safePercent(p.damagedPods.toDouble(), p.inspectedPods.toDouble()), 1)}% (${p.severity})" }
            "fert" -> ferts.map { l -> "${l.fertilizerName} (${formatShortDate(l.applicationDateMillis)})" to "${formatDecimal(l.totalKgApplied, 1)} kg • ${l.treeCount} trees" }
            "ferm" -> ferms.map { f -> "${f.batchCode} (${f.method})" to "${formatDecimal(f.startWetWeightKg, 1)} kg • ${f.status}" }
            "dry" -> dryings.map { d -> "${d.batchCode} (${d.qualityGrade})" to "${formatDecimal(d.finalDryWeightKg, 1)} kg • ${formatDecimal(d.moisturePercent, 1)}% H2O" }
            "inv" -> inventory.map { i -> i.name to "${formatDecimal(i.quantity, 1)} ${i.unit}" }
            "sales" -> sales.map { s -> "${s.transactionNumber} • ${s.buyerName}" to formatMoney(s.totalAmountMinor, currency) }
            "recv" -> sales.filter { it.totalAmountMinor > it.amountPaidMinor }.map { s -> s.buyerName to formatMoney(s.totalAmountMinor - s.amountPaidMinor, currency) }
            "ie" -> {
                val inc = fTx.filter { it.type == "INCOME" }.sumOf { it.amountMinor }
                val opEx = fTx.filter { it.type == "EXPENSE" && !it.isCapitalExpenditure }.sumOf { it.amountMinor }
                val capEx = fTx.filter { it.type == "EXPENSE" && it.isCapitalExpenditure }.sumOf { it.amountMinor }
                listOf("Total Income" to formatMoney(inc, currency), "Operating Expenses" to formatMoney(opEx, currency), "Capital Expenditures" to formatMoney(capEx, currency), "Net Operating Profit" to formatMoney(inc - opEx, currency))
            }
            "cash" -> listOf(
                "Cash Inflows" to formatMoney(fTx.filter { it.type == "INCOME" && it.isCashFlow }.sumOf { it.amountMinor }, currency),
                "Cash Outflows" to formatMoney(fTx.filter { it.type == "EXPENSE" && it.isCashFlow }.sumOf { it.amountMinor }, currency)
            )
            "profit", "annual" -> {
                val inc = fTx.filter { it.type == "INCOME" }.sumOf { it.amountMinor }
                val opEx = fTx.filter { it.type == "EXPENSE" && !it.isCapitalExpenditure }.sumOf { it.amountMinor }
                val wet = fHarvests.sumOf { it.wetBeanWeightKg }
                val costKg = safeDiv(opEx / 100.0, wet)
                listOf(
                    "Gross Revenue" to formatMoney(inc, currency),
                    "Operating Expenses" to formatMoney(opEx, currency),
                    "Net Operating Profit" to formatMoney(inc - opEx, currency),
                    "Profit Margin" to "${formatDecimal(if (inc > 0) (inc - opEx) * 100.0 / inc else 0.0, 1)}%",
                    "Total Wet Beans" to "${formatDecimal(wet, 1)} kg",
                    "Est. OpEx / kg Wet" to "${currencySymbol(currency)}${formatDecimal(costKg, 2)}"
                )
            }
            "att" -> attendance.map { a -> "${a.workerName} (${formatShortDate(a.workDateMillis)})" to "${a.status} • ${formatDecimal(a.hoursWorked, 1)}h" }
            "pay" -> payroll.map { p -> "${p.workerName} (${p.periodLabel})" to formatMoney(p.netPayMinor, currency) }
            else -> emptyList()
        }.ifEmpty { listOf("No records available" to "—") }
    }

    val pdfLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/pdf")) { uri ->
        if (uri != null) {
            val res = ReportExporter.writePdfToUri(context, uri, selectedReport.title, "Farm: ${farm?.name ?: "All Farms"} • Generated Offline", reportRows)
            vm.showMessage(res.fold({ "PDF saved successfully!" }, { it.message ?: "PDF export failed" }))
        }
    }
    val csvLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/csv")) { uri ->
        if (uri != null) {
            val res = ReportExporter.writeCsvToUri(context, uri, listOf("Metric", "Value"), reportRows.map { listOf(it.first, it.second) })
            vm.showMessage(res.fold({ "CSV exported for Excel!" }, { it.message ?: "CSV export failed" }))
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("Reports & Analytics", style = MaterialTheme.typography.headlineLarge)
            Text("All 17 farm reports generated strictly offline as PDF or Excel CSV.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        item {
            CacaoDropdownField(
                label = "Select Report Type",
                selected = selectedReport.title,
                options = reportTypes.map { it.title },
                onSelected = { title -> selectedReport = reportTypes.first { it.title == title } }
            )
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { pdfLauncher.launch("${selectedReport.id}_report.pdf") }, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Save PDF")
                }
                FilledTonalButton(onClick = { csvLauncher.launch("${selectedReport.id}_report.csv") }, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Default.TableChart, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("CSV")
                }
                OutlinedButton(onClick = {
                    ReportExporter.sharePdf(context, "${selectedReport.id}_report.pdf", selectedReport.title, "Farm: ${farm?.name ?: "All Farms"}", reportRows)
                }) {
                    Icon(Icons.Default.Share, contentDescription = "Share PDF", modifier = Modifier.size(18.dp))
                }
            }
        }
        item {
            Surface(
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(selectedReport.title, style = MaterialTheme.typography.titleMedium, color = ForestGreen)
                    Text("Farm: ${farm?.name ?: "All Farms"} • ${formatDate(nowMillis())}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    HorizontalDivider()
                    reportRows.forEach { (k, v) ->
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(k, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                            Text(v, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = ForestGreen)
                        }
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
                    }
                }
            }
        }
        item { Spacer(Modifier.height(24.dp)) }
    }
}
