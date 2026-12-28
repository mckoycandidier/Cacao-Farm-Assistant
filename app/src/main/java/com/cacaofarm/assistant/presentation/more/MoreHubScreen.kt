package com.cacaofarm.assistant.presentation.more

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.cacaofarm.assistant.presentation.components.HubTileCard
import com.cacaofarm.assistant.presentation.theme.*

@Composable
fun MoreHubScreen(onNavigate: (String) -> Unit) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Text("More Tools", style = MaterialTheme.typography.headlineLarge)
            Text("Offline calculators, field library, team, sales, stock & backups.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(6.dp))
        }
        item {
            HubTileCard("20 Farm Calculators", "Density, recovery, ROI, tablea, chocolate & unit converter", Icons.Default.Calculate, ForestGreen, { onNavigate("calculators") }, testTag = "more_calculators")
        }
        item {
            HubTileCard("Knowledge Library", "22 searchable offline cacao guides & bookmarks", Icons.Default.MenuBook, SecondaryGreen, { onNavigate("knowledge") }, testTag = "more_knowledge")
        }
        item {
            HubTileCard("Buyers & Sales", "Invoices, partial payments, receivables & PDF receipts", Icons.Default.Storefront, HarvestGold, { onNavigate("sales") }, testTag = "more_sales")
        }
        item {
            HubTileCard("Inventory Management", "10 stock categories, alerts & auditable movements", Icons.Default.Warehouse, CacaoBrown, { onNavigate("inventory") }, testTag = "more_inventory")
        }
        item {
            HubTileCard("Workers & Payroll", "Attendance, overtime, advances & duplicate-proof pay", Icons.Default.Groups, ForestGreen, { onNavigate("workers") }, testTag = "more_workers")
        }
        item {
            HubTileCard("Farm Calendar & Tasks", "Schedules, priorities & recurring field activities", Icons.Default.CalendarMonth, SecondaryGreen, { onNavigate("calendar") }, testTag = "more_calendar")
        }
        item {
            HubTileCard("Backup & Restore", "Verified local ZIP export & safe restoration", Icons.Default.Backup, CacaoBrown, { onNavigate("backup") }, testTag = "more_backup")
        }
        item {
            HubTileCard("Settings", "Theme, currency, language, local PIN & demo data", Icons.Default.Settings, ForestGreen, { onNavigate("settings") }, testTag = "more_settings")
        }
        item {
            HubTileCard("About", "Version, offline guarantee & reference credits", Icons.Default.Info, HarvestGold, { onNavigate("about") }, testTag = "more_about")
        }
        item { Spacer(Modifier.height(24.dp)) }
    }
}
