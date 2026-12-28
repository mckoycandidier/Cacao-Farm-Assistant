package com.cacaofarm.assistant.presentation.sales

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.cacaofarm.assistant.data.local.entity.BuyerEntity
import com.cacaofarm.assistant.data.local.entity.SaleEntity
import com.cacaofarm.assistant.export.ReportExporter
import com.cacaofarm.assistant.presentation.CacaoAppViewModel
import com.cacaofarm.assistant.presentation.components.*
import com.cacaofarm.assistant.presentation.theme.*
import com.cacaofarm.assistant.util.*
import kotlinx.coroutines.launch

@Composable
fun SalesScreen(vm: CacaoAppViewModel, onBack: () -> Unit) {
    val sales by vm.sales.collectAsStateWithLifecycle()
    val buyers by vm.buyers.collectAsStateWithLifecycle()
    val inventory by vm.inventoryItems.collectAsStateWithLifecycle()
    val farms by vm.farms.collectAsStateWithLifecycle()
    val selectedFarmId by vm.selectedFarmId.collectAsStateWithLifecycle()
    val prefs by vm.prefs.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val currency = prefs.currencyCode

    var tab by remember { mutableIntStateOf(0) }
    var showAddSale by remember { mutableStateOf(false) }
    var showAddBuyer by remember { mutableStateOf(false) }
    var paymentTarget by remember { mutableStateOf<SaleEntity?>(null) }

    val totalReceivables = sales.sumOf { (it.totalAmountMinor - it.amountPaidMinor).coerceAtLeast(0L) }
    val totalSales = sales.sumOf { it.totalAmountMinor }

    Scaffold(
        topBar = { SubScreenTopBar("Buyers & Sales", onBack) },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { if (tab == 0) showAddSale = true else showAddBuyer = true },
                containerColor = MaterialTheme.colorScheme.primary
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add")
            }
        }
    ) { pad ->
        Column(modifier = Modifier.fillMaxSize().padding(pad)) {
            PrimaryTabRow(selectedTabIndex = tab) {
                Tab(selected = tab == 0, onClick = { tab = 0 }, text = { Text("Sales (${sales.size})") })
                Tab(selected = tab == 1, onClick = { tab = 1 }, text = { Text("Buyers (${buyers.size})") })
            }
            when (tab) {
                0 -> {
                    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        item {
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                KpiCard("Total Sales", formatMoney(totalSales, currency, false), Modifier.weight(1f), "${sales.size} invoices", accentColor = ForestGreen)
                                KpiCard("Receivables", formatMoney(totalReceivables, currency, false), Modifier.weight(1f), "Unpaid balance", accentColor = HarvestGold)
                            }
                        }
                        if (sales.isEmpty()) {
                            item { EmptyFarmState("No Sales Yet", "Record cash, credit, or partial-payment sales. Inventory deducts automatically.", "Record Sale") { showAddSale = true } }
                        }
                        items(sales, key = { it.id }) { s ->
                            val bal = (s.totalAmountMinor - s.amountPaidMinor).coerceAtLeast(0L)
                            Surface(
                                shape = MaterialTheme.shapes.large,
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                        MonoCodeBadge(s.transactionNumber)
                                        StatusPill(
                                            s.paymentStatus,
                                            when (s.paymentStatus) { "Paid" -> SuccessGreen; "Partial" -> HarvestGold; else -> ErrorRed }
                                        )
                                    }
                                    Text("${s.productName} • ${s.buyerName}", style = MaterialTheme.typography.titleSmall)
                                    Text("${formatDate(s.saleDateMillis)} • ${formatDecimal(s.quantity, 1)} ${s.unit} × ${formatMoney(s.unitPriceMinor, currency)}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("Total: ${formatMoney(s.totalAmountMinor, currency)}", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = ForestGreen)
                                        if (bal > 0) Text("Due: ${formatMoney(bal, currency)}", style = MaterialTheme.typography.bodySmall, color = ErrorRed)
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        if (bal > 0) {
                                            FilledTonalButton(onClick = { paymentTarget = s }) { Text("Record Payment") }
                                        }
                                        OutlinedButton(onClick = {
                                            val rows = listOf(
                                                "Invoice #" to s.transactionNumber,
                                                "Date" to formatDate(s.saleDateMillis),
                                                "Buyer" to s.buyerName,
                                                "Product" to s.productName,
                                                "Quantity" to "${formatDecimal(s.quantity, 2)} ${s.unit}",
                                                "Unit Price" to formatMoney(s.unitPriceMinor, currency),
                                                "Discount" to formatMoney(s.discountMinor, currency),
                                                "Total Amount" to formatMoney(s.totalAmountMinor, currency),
                                                "Amount Paid" to formatMoney(s.amountPaidMinor, currency),
                                                "Balance Due" to formatMoney(bal, currency),
                                                "Payment Method" to s.paymentMethod,
                                                "Status" to s.paymentStatus
                                            )
                                            ReportExporter.sharePdf(context, "invoice_${s.transactionNumber}.pdf", "Sales Invoice ${s.transactionNumber}", "Cacao Farm Assistant • Offline Receipt", rows)
                                        }) {
                                            Icon(Icons.Default.ReceiptLong, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(6.dp))
                                            Text("PDF Receipt")
                                        }
                                    }
                                }
                            }
                        }
                        item { Spacer(Modifier.height(72.dp)) }
                    }
                }
                1 -> {
                    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        if (buyers.isEmpty()) {
                            item { EmptyFarmState("No Buyers Saved", "Save local cacao roasters, traders, cooperatives, and regular buyers.", "Add Buyer") { showAddBuyer = true } }
                        }
                        items(buyers, key = { it.id }) { b ->
                            Surface(
                                shape = MaterialTheme.shapes.medium,
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Text(b.name, style = MaterialTheme.typography.titleSmall)
                                    if (b.companyName.isNotBlank()) Text(b.companyName, style = MaterialTheme.typography.bodySmall, color = ForestGreen)
                                    Text("${b.contactNumber} • ${b.address}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    if (b.notes.isNotBlank()) Text(b.notes, style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                        item { Spacer(Modifier.height(72.dp)) }
                    }
                }
            }
        }
    }

    if (showAddBuyer) {
        var name by remember { mutableStateOf("") }
        var company by remember { mutableStateOf("") }
        var contact by remember { mutableStateOf("") }
        var address by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAddBuyer = false },
            title = { Text("Add Buyer") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    CacaoTextField(name, { name = it }, "Buyer Name *")
                    CacaoTextField(company, { company = it }, "Company / Coop")
                    CacaoTextField(contact, { contact = it }, "Contact Number")
                    CacaoTextField(address, { address = it }, "Address")
                }
            },
            confirmButton = {
                Button(enabled = name.isNotBlank(), onClick = {
                    scope.launch {
                        vm.repository.saveBuyer(BuyerEntity(newUuid(), name.trim(), company.trim(), contact.trim(), address.trim()))
                        vm.showMessage("Buyer added")
                    }
                    showAddBuyer = false
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showAddBuyer = false }) { Text("Cancel") } }
        )
    }

    if (showAddSale && farms.isNotEmpty()) {
        val buyerNames = buyers.map { it.name }.ifEmpty { listOf("Walk-in Buyer") }
        val invOptions = listOf("Manual (no stock link)") + inventory.map { "${it.name} (${formatDecimal(it.quantity, 1)} ${it.unit})" }
        var buyerName by remember { mutableStateOf(buyerNames.first()) }
        var selectedInvIdx by remember { mutableIntStateOf(if (inventory.isNotEmpty()) 1 else 0) }
        var qty by remember { mutableStateOf("20") }
        var unitPrice by remember { mutableStateOf("290") }
        var discount by remember { mutableStateOf("0") }
        var paid by remember { mutableStateOf("") }
        var method by remember { mutableStateOf("Cash") }

        AlertDialog(
            onDismissRequest = { showAddSale = false },
            title = { Text("Record Sale") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    CacaoDropdownField("Buyer", buyerName, buyerNames, { buyerName = it })
                    CacaoDropdownField("Product", invOptions[selectedInvIdx], invOptions, { selectedInvIdx = invOptions.indexOf(it).coerceAtLeast(0) })
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CacaoTextField(qty, { qty = it }, "Quantity", Modifier.weight(1f), KeyboardType.Decimal)
                        CacaoTextField(unitPrice, { unitPrice = it }, "Price / Unit", Modifier.weight(1f), KeyboardType.Decimal)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CacaoTextField(discount, { discount = it }, "Discount", Modifier.weight(1f), KeyboardType.Decimal)
                        CacaoTextField(paid, { paid = it }, "Paid (blank=full)", Modifier.weight(1f), KeyboardType.Decimal)
                    }
                    CacaoDropdownField("Method", method, listOf("Cash", "Bank Transfer", "GCash", "Credit"), { method = it })
                }
            },
            confirmButton = {
                Button(onClick = {
                    val linked = if (selectedInvIdx > 0) inventory[selectedInvIdx - 1] else null
                    val q = qty.toDoubleOrNull() ?: 0.0
                    val up = parseMoneyToMinor(unitPrice) ?: 0L
                    val disc = parseMoneyToMinor(discount) ?: 0L
                    val total = ((q * up).toLong() - disc).coerceAtLeast(0L)
                    val amtPaid = if (paid.isBlank()) total else (parseMoneyToMinor(paid) ?: 0L).coerceIn(0L, total)
                    val status = when { amtPaid >= total -> "Paid"; amtPaid > 0 -> "Partial"; else -> "Unpaid" }
                    val b = buyers.firstOrNull { it.name == buyerName }
                    val sale = SaleEntity(
                        id = newUuid(),
                        transactionNumber = "SL-${(100..999).random()}",
                        farmId = selectedFarmId.ifEmpty { farms.first().id },
                        buyerId = b?.id ?: "",
                        buyerName = buyerName,
                        inventoryItemId = linked?.id,
                        productName = linked?.name ?: "Dried Cacao Beans",
                        batchCode = linked?.batchCode ?: "",
                        quantity = q,
                        unit = linked?.unit ?: "kg",
                        unitPriceMinor = up,
                        discountMinor = disc,
                        totalAmountMinor = total,
                        amountPaidMinor = amtPaid,
                        paymentMethod = method,
                        paymentStatus = status,
                        saleDateMillis = nowMillis()
                    )
                    scope.launch {
                        val res = vm.repository.recordSale(sale)
                        vm.showMessage(res.fold({ "Sale recorded & inventory updated!" }, { it.message ?: "Sale failed" }))
                    }
                    showAddSale = false
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showAddSale = false }) { Text("Cancel") } }
        )
    }

    paymentTarget?.let { s ->
        val bal = (s.totalAmountMinor - s.amountPaidMinor).coerceAtLeast(0L)
        var amt by remember { mutableStateOf(formatFixed(bal / 100.0, 2)) }
        var method by remember { mutableStateOf("Cash") }
        AlertDialog(
            onDismissRequest = { paymentTarget = null },
            title = { Text("Record Payment (${s.transactionNumber})") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    InfoBanner("Remaining balance: ${formatMoney(bal, currency)}")
                    CacaoTextField(amt, { amt = it }, "Payment Amount", keyboardType = KeyboardType.Decimal)
                    CacaoDropdownField("Method", method, listOf("Cash", "Bank Transfer", "GCash"), { method = it })
                }
            },
            confirmButton = {
                Button(onClick = {
                    val minor = parseMoneyToMinor(amt) ?: 0L
                    scope.launch {
                        val res = vm.repository.recordSalePayment(s.id, minor, method, "Balance payment")
                        vm.showMessage(res.fold({ "Payment recorded" }, { it.message ?: "Payment failed" }))
                    }
                    paymentTarget = null
                }) { Text("Confirm") }
            },
            dismissButton = { TextButton(onClick = { paymentTarget = null }) { Text("Cancel") } }
        )
    }
}
