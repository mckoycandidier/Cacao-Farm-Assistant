package com.cacaofarm.assistant.presentation.dashboard

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.cacaofarm.assistant.presentation.CacaoAppViewModel
import com.cacaofarm.assistant.presentation.components.*
import com.cacaofarm.assistant.presentation.theme.*
import com.cacaofarm.assistant.util.*
import com.example.R
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun DashboardScreen(
    vm: CacaoAppViewModel,
    onQuickAction: (String) -> Unit,
    onOpenTab: (String) -> Unit
) {
    val farms by vm.farms.collectAsStateWithLifecycle()
    val selectedFarmId by vm.selectedFarmId.collectAsStateWithLifecycle()
    val zones by vm.zones.collectAsStateWithLifecycle()
    val harvests by vm.harvests.collectAsStateWithLifecycle()
    val transactions by vm.transactions.collectAsStateWithLifecycle()
    val pests by vm.pestRecords.collectAsStateWithLifecycle()
    val tasks by vm.tasks.collectAsStateWithLifecycle()
    val inventory by vm.inventoryItems.collectAsStateWithLifecycle()
    val dryings by vm.dryings.collectAsStateWithLifecycle()
    val prefs by vm.prefs.collectAsStateWithLifecycle()

    val currency = prefs.currencyCode
    val selectedFarm = farms.firstOrNull { it.id == selectedFarmId }
    val farmZones = zones.filter { selectedFarmId.isEmpty() || it.farmId == selectedFarmId }
    val farmHarvests = harvests.filter { selectedFarmId.isEmpty() || it.farmId == selectedFarmId }
    val farmTx = transactions.filter { selectedFarmId.isEmpty() || it.farmId == selectedFarmId }
    val farmPests = pests.filter { selectedFarmId.isEmpty() || it.farmId == selectedFarmId }
    val farmTasks = tasks.filter { (selectedFarmId.isEmpty() || it.farmId == selectedFarmId) && !it.isCompleted }
    val farmInv = inventory.filter { selectedFarmId.isEmpty() || it.farmId == selectedFarmId }
    val farmDryings = dryings.filter { selectedFarmId.isEmpty() || it.farmId == selectedFarmId }

    var selectedZoneFilter by remember { mutableStateOf("All Zones") }
    val filteredHarvests = if (selectedZoneFilter == "All Zones") farmHarvests else farmHarvests.filter { h ->
        farmZones.firstOrNull { it.id == h.zoneId }?.name == selectedZoneFilter
    }

    val totalTrees = farmZones.sumOf { it.totalTrees }
    val bearingTrees = farmZones.sumOf { it.bearingTrees }
    val nonBearingTrees = farmZones.sumOf { it.nonBearingTrees }
    val deadTrees = farmZones.sumOf { it.deadTrees }

    val (curYear, curMonth) = currentYearAndMonth()
    val mStart = startOfMonthMillis(curYear, curMonth)
    val mEnd = endOfMonthMillis(curYear, curMonth)

    val monthlyHarvests = filteredHarvests.filter { it.harvestDateMillis in mStart..mEnd }
    val monthlyPods = monthlyHarvests.sumOf { it.totalPods }
    val monthlyWetKg = monthlyHarvests.sumOf { it.wetBeanWeightKg }
    val monthlyDryKg = farmDryings.filter { (it.completionDateMillis ?: it.startDateMillis) in mStart..mEnd }.sumOf { it.finalDryWeightKg }

    val monthlyIncome = farmTx.filter { it.type == "INCOME" && it.transactionDateMillis in mStart..mEnd }.sumOf { it.amountMinor }
    val monthlyExpense = farmTx.filter { it.type == "EXPENSE" && !it.isCapitalExpenditure && it.transactionDateMillis in mStart..mEnd }.sumOf { it.amountMinor }
    val totalIncome = farmTx.filter { it.type == "INCOME" }.sumOf { it.amountMinor }
    val totalExpense = farmTx.filter { it.type == "EXPENSE" && !it.isCapitalExpenditure }.sumOf { it.amountMinor }

    val displayIncome = if (monthlyIncome > 0L || monthlyExpense > 0L) monthlyIncome else totalIncome
    val displayExpense = if (monthlyIncome > 0L || monthlyExpense > 0L) monthlyExpense else totalExpense
    val netProfit = displayIncome - displayExpense
    val marginPct = if (displayIncome > 0L) netProfit.toDouble() / displayIncome.toDouble() * 100.0 else 0.0

    val beanInventoryKg = farmInv.filter { it.category.contains("bean", true) }.sumOf { it.quantity }

    // Chart aggregations (last 6 months)
    val monthFmt = remember { SimpleDateFormat("MMM", Locale.getDefault()) }
    val last6 = remember {
        (5 downTo 0).map { offset ->
            Calendar.getInstance().apply { add(Calendar.MONTH, -offset) }.let {
                Triple(it.get(Calendar.YEAR), it.get(Calendar.MONTH), monthFmt.format(it.time))
            }
        }
    }

    val harvestTrend = last6.map { (y, m, lbl) ->
        val s = startOfMonthMillis(y, m); val e = endOfMonthMillis(y, m)
        BarDatum(lbl, filteredHarvests.filter { it.harvestDateMillis in s..e }.sumOf { it.wetBeanWeightKg }.toFloat())
    }
    val incomeExpenseTrend = last6.map { (y, m, lbl) ->
        val s = startOfMonthMillis(y, m); val e = endOfMonthMillis(y, m)
        val inc = farmTx.filter { it.type == "INCOME" && it.transactionDateMillis in s..e }.sumOf { it.amountMinor } / 100f
        val exp = farmTx.filter { it.type == "EXPENSE" && !it.isCapitalExpenditure && it.transactionDateMillis in s..e }.sumOf { it.amountMinor } / 100f
        BarDatum(lbl, inc, exp)
    }
    val profitTrend = incomeExpenseTrend.map { BarDatum(it.label, it.value - it.secondaryValue) }
    val pestTrend = last6.map { (y, m, lbl) ->
        val s = startOfMonthMillis(y, m); val e = endOfMonthMillis(y, m)
        val recs = farmPests.filter { it.observationDateMillis in s..e }
        val avgInf = if (recs.isEmpty()) 0f else recs.map {
            safePercent(it.damagedPods.toDouble(), it.inspectedPods.toDouble())
        }.average().toFloat()
        BarDatum(lbl, avgInf)
    }
    val zoneBreakdown = farmZones.map { z ->
        val kg = farmHarvests.filter { it.zoneId == z.id }.sumOf { it.wetBeanWeightKg }.toFloat()
        BarDatum(z.name.substringBefore("–").trim(), kg)
    }.filter { it.value > 0f }

    val varietyBreakdown = farmHarvests.groupBy { it.varietyCode }.map { (v, list) ->
        BarDatum(v, list.sumOf { it.wetBeanWeightKg }.toFloat())
    }.sortedByDescending { it.value }

    var farmMenuExpanded by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Hero Header Card
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(MaterialTheme.shapes.extraLarge)
            ) {
                AsyncImage(
                    model = R.drawable.img_cacao_plantation_hero,
                    contentDescription = "Cacao plantation banner",
                    placeholder = if (LocalInspectionMode.current) painterResource(R.drawable.img_cacao_plantation_hero) else null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.matchParentSize()
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Color(0xB8173825),
                                    Color(0xDE173825)
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box {
                            Surface(
                                onClick = { if (farms.isNotEmpty()) farmMenuExpanded = true },
                                shape = RoundedCornerShape(50),
                                color = Color.White.copy(alpha = 0.18f),
                                modifier = Modifier.testTag("farm_selector_pill")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(Icons.Default.Eco, contentDescription = null, tint = HarvestGold, modifier = Modifier.size(16.dp))
                                    Text(
                                        text = selectedFarm?.name ?: "No Farm Yet",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = Color.White,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Icon(Icons.Default.ArrowDropDown, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                                }
                            }
                            DropdownMenu(expanded = farmMenuExpanded, onDismissRequest = { farmMenuExpanded = false }) {
                                farms.forEach { f ->
                                    DropdownMenuItem(
                                        text = { Text(f.name) },
                                        onClick = { vm.selectFarm(f.id); farmMenuExpanded = false }
                                    )
                                }
                            }
                        }
                        if (selectedFarm?.isDemo == true) {
                            StatusPill("DEMO DATA", HarvestGold)
                        }
                    }

                    Column {
                        Text(
                            text = if (monthlyIncome > 0L || monthlyExpense > 0L) "Net Operating Profit (This Month)" else "Net Operating Profit (All Time)",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                        Text(
                            text = formatMoney(netProfit, currency),
                            style = MaterialTheme.typography.displayLarge,
                            color = Color.White
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Margin", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.78f))
                            Text("${formatDecimal(marginPct, 1)}%", style = MaterialTheme.typography.titleMedium, color = HarvestGold)
                        }
                        Column {
                            Text("Area", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.78f))
                            Text("${formatDecimal(selectedFarm?.totalAreaHa ?: 0.0, 2)} ha", style = MaterialTheme.typography.titleMedium, color = Color.White)
                        }
                        Column {
                            Text("Bean Stock", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.78f))
                            Text("${formatDecimal(beanInventoryKg, 1)} kg", style = MaterialTheme.typography.titleMedium, color = Color.White)
                        }
                    }
                }
            }
        }

        if (farms.isEmpty()) {
            item {
                EmptyFarmState(
                    title = "Welcome to Cacao Farm Assistant",
                    message = "Add your first cacao farm profile or load the 2-hectare sample farm to explore charts, harvest logs, and reports.",
                    actionLabel = "Load Demo Farm",
                    onAction = { vm.loadDemoData() }
                )
            }
        } else {
            // Zone Filter Chips
            item {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    (listOf("All Zones") + farmZones.map { it.name }).forEach { zName ->
                        FilterChip(
                            selected = selectedZoneFilter == zName,
                            onClick = { selectedZoneFilter = zName },
                            label = { Text(zName.substringBefore("–").trim()) }
                        )
                    }
                }
            }

            // Quick Actions Grid
            item {
                SectionHeader("Quick Actions")
                Spacer(Modifier.height(8.dp))
                val actions = listOf(
                    Triple("Add Harvest", Icons.Default.Agriculture, "harvest"),
                    Triple("Add Expense", Icons.Default.RemoveCircleOutline, "expense"),
                    Triple("Add Income", Icons.Default.AddCircleOutline, "income"),
                    Triple("Report Pest", Icons.Default.BugReport, "pest"),
                    Triple("Add Task", Icons.Default.EventNote, "task"),
                    Triple("Fertilizer", Icons.Default.Science, "fertilizer")
                )
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    actions.chunked(3).forEach { rowItems ->
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            rowItems.forEach { (label, icon, key) ->
                                QuickActionButton(
                                    label = label,
                                    icon = icon,
                                    onClick = { onQuickAction(key) },
                                    modifier = Modifier.weight(1f).testTag("quick_$key")
                                )
                            }
                        }
                    }
                }
            }

            // Plantation Tree Snapshot
            item {
                SectionHeader("Plantation Snapshot", actionLabel = "My Farm", onAction = { onOpenTab("my_farm") })
                Spacer(Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    KpiCard("Total Trees", "$totalTrees", Modifier.weight(1f), "${bearingTrees} bearing", Icons.Default.Park, ForestGreen)
                    KpiCard("Non-Bearing", "$nonBearingTrees", Modifier.weight(1f), "$deadTrees dead", Icons.Default.Spa, SecondaryGreen)
                }
                Spacer(Modifier.height(10.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    KpiCard("Monthly Pods", "$monthlyPods", Modifier.weight(1f), "${formatDecimal(monthlyWetKg, 1)} kg wet", Icons.Default.Inventory2, CacaoBrown)
                    KpiCard("Dry Output", "${formatDecimal(monthlyDryKg, 1)} kg", Modifier.weight(1f), "This month", Icons.Default.WbSunny, HarvestGold)
                }
                Spacer(Modifier.height(10.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    KpiCard("Income", formatMoney(displayIncome, currency, false), Modifier.weight(1f), null, Icons.Default.TrendingUp, SuccessGreen)
                    KpiCard("Expenses", formatMoney(displayExpense, currency, false), Modifier.weight(1f), "Operating", Icons.Default.TrendingDown, ErrorRed)
                }
            }

            // Interactive Charts
            item {
                ChartCard(
                    title = "Monthly Harvest Trend",
                    subtitle = "Wet bean weight (kg) over the last 6 months"
                ) {
                    SimpleBarChart(harvestTrend, ForestGreen, unitSuffix = "")
                }
            }

            item {
                ChartCard(
                    title = "Income vs Expenses",
                    subtitle = "Operating revenue compared to operating costs ($currency)",
                    legend = listOf("Income" to ForestGreen, "Expenses" to CacaoBrown)
                ) {
                    SimpleBarChart(incomeExpenseTrend, ForestGreen, secondaryColor = CacaoBrown)
                }
            }

            item {
                ChartCard(
                    title = "Monthly Profitability",
                    subtitle = "Net operating profit trajectory ($currency)"
                ) {
                    SimpleLineChart(profitTrend, HarvestGold)
                }
            }

            item {
                ChartCard(
                    title = "Production by Farm Zone",
                    subtitle = "Cumulative wet bean yield per zone"
                ) {
                    HorizontalBreakdownBars(zoneBreakdown, listOf(ForestGreen, SecondaryGreen, HarvestGold, CacaoBrown))
                }
            }

            item {
                ChartCard(
                    title = "Production by Cacao Variety",
                    subtitle = "Cumulative wet bean yield by clone"
                ) {
                    HorizontalBreakdownBars(varietyBreakdown, listOf(CacaoBrown, HarvestGold, ForestGreen, SecondaryGreen))
                }
            }

            item {
                ChartCard(
                    title = "Pest Incidence Trend",
                    subtitle = "Average damaged pod % over recent 6 months"
                ) {
                    SimpleLineChart(pestTrend, ErrorRed)
                }
            }

            // Upcoming Tasks
            item {
                SectionHeader("Upcoming Activities (${farmTasks.size})", actionLabel = "Calendar", onAction = { onOpenTab("calendar") })
            }
            if (farmTasks.isEmpty()) {
                item { Text("No pending tasks. Enjoy the field!", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
            } else {
                items(farmTasks.take(3), key = { it.id }) { task ->
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Checkbox(
                                checked = task.isCompleted,
                                onCheckedChange = { vm.toggleTask(task.id, it) }
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(task.title, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text("Due ${formatDate(task.dueDateMillis)} • ${task.assignedWorker.ifBlank { task.category }}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            StatusPill(
                                task.priority,
                                when (task.priority) { "High" -> ErrorRed; "Medium" -> HarvestGold; else -> SecondaryGreen }
                            )
                        }
                    }
                }
            }

            // Recent Transactions
            item {
                SectionHeader("Recent Transactions", actionLabel = "Finance", onAction = { onOpenTab("records") })
            }
            items(farmTx.take(4), key = { it.id }) { tx ->
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(tx.category, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text("${formatShortDate(tx.transactionDateMillis)} • ${tx.description.ifBlank { tx.paymentMethod }}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        Text(
                            text = (if (tx.type == "INCOME") "+" else "-") + formatMoney(tx.amountMinor, currency),
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (tx.type == "INCOME") SuccessGreen else ErrorRed
                        )
                    }
                }
            }

            // Recent Pest Observations
            if (farmPests.isNotEmpty()) {
                item {
                    SectionHeader("Recent Pest Observations", actionLabel = "View", onAction = { onOpenTab("records") })
                }
                items(farmPests.take(2), key = { it.id }) { p ->
                    val rate = safePercent(p.damagedPods.toDouble(), p.inspectedPods.toDouble())
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(p.pestName, style = MaterialTheme.typography.titleSmall)
                                Text("${formatShortDate(p.observationDateMillis)} • ${formatDecimal(rate, 1)}% pod damage", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            StatusPill(p.severity, if (p.severity in listOf("High", "Critical")) ErrorRed else HarvestGold)
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun QuickActionButton(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .heightIn(min = 74.dp)
            .clip(MaterialTheme.shapes.medium)
            .clickable(onClick = onClick),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
        tonalElevation = 1.dp
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = label, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
            }
            Text(label, style = MaterialTheme.typography.labelSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}
