package com.cacaofarm.assistant

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.cacaofarm.assistant.presentation.CacaoAppViewModel
import com.cacaofarm.assistant.presentation.backup.BackupScreen
import com.cacaofarm.assistant.presentation.calculators.CalculatorsScreen
import com.cacaofarm.assistant.presentation.calendar.CalendarScreen
import com.cacaofarm.assistant.presentation.dashboard.DashboardScreen
import com.cacaofarm.assistant.presentation.farm.MyFarmScreen
import com.cacaofarm.assistant.presentation.inventory.InventoryScreen
import com.cacaofarm.assistant.presentation.knowledge.KnowledgeLibraryScreen
import com.cacaofarm.assistant.presentation.more.MoreHubScreen
import com.cacaofarm.assistant.presentation.onboarding.OnboardingScreen
import com.cacaofarm.assistant.presentation.onboarding.PinLockScreen
import com.cacaofarm.assistant.presentation.onboarding.SplashScreen
import com.cacaofarm.assistant.presentation.reports.ReportsScreen
import com.cacaofarm.assistant.presentation.records.RecordsHubScreen
import com.cacaofarm.assistant.presentation.sales.SalesScreen
import com.cacaofarm.assistant.presentation.settings.AboutScreen
import com.cacaofarm.assistant.presentation.settings.SettingsScreen
import com.cacaofarm.assistant.presentation.theme.CacaoFarmTheme
import com.cacaofarm.assistant.presentation.workers.WorkersScreen

private data class BottomNavTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val icon: ImageVector
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val app = application as CacaoFarmApplication
        val factory = CacaoAppViewModel.Factory(app.container.repository, app.container.preferences, app.container.backupManager)

        setContent {
            val vm: CacaoAppViewModel = viewModel(factory = factory)
            val prefs by vm.prefs.collectAsStateWithLifecycle()
            val snackMsg by vm.snackbarMessage.collectAsStateWithLifecycle()
            val snackbarHostState = remember { SnackbarHostState() }

            var splashDone by remember { mutableStateOf(false) }
            var pinUnlocked by remember { mutableStateOf(false) }

            LaunchedEffect(snackMsg) {
                snackMsg?.let {
                    snackbarHostState.showSnackbar(it)
                    vm.clearMessage()
                }
            }

            CacaoFarmTheme(themeMode = prefs.themeMode) {
                when {
                    !splashDone -> SplashScreen { splashDone = true }
                    !prefs.onboardingCompleted -> OnboardingScreen { loadDemo, name, owner ->
                        vm.completeOnboarding(loadDemo, name, owner)
                    }
                    prefs.pinEnabled && !pinUnlocked -> PinLockScreen(prefs.pinSalt, prefs.pinHash) {
                        pinUnlocked = true
                    }
                    else -> MainAppScaffold(vm, snackbarHostState)
                }
            }
        }
    }
}

@Composable
private fun MainAppScaffold(vm: CacaoAppViewModel, snackbarHostState: SnackbarHostState) {
    val navController = rememberNavController()
    val backStack by navController.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route ?: "home"

    var recordsSubTab by remember { mutableIntStateOf(0) }
    var recordsAddSignal by remember { mutableStateOf<String?>(null) }

    val tabs = remember {
        listOf(
            BottomNavTab("home", "Home", Icons.Filled.Home, Icons.Outlined.Home),
            BottomNavTab("my_farm", "My Farm", Icons.Filled.Park, Icons.Outlined.Park),
            BottomNavTab("records", "Records", Icons.Filled.Agriculture, Icons.Outlined.Agriculture),
            BottomNavTab("reports", "Reports", Icons.Filled.Assessment, Icons.Outlined.Assessment),
            BottomNavTab("more", "More", Icons.Filled.Apps, Icons.Outlined.Apps)
        )
    }
    val showBottomBar = tabs.any { it.route == currentRoute }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface
                ) {
                    tabs.forEach { tab ->
                        val selected = currentRoute == tab.route
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                if (currentRoute != tab.route) {
                                    navController.navigate(tab.route) {
                                        popUpTo("home") { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            },
                            icon = { Icon(if (selected) tab.selectedIcon else tab.icon, contentDescription = tab.label) },
                            label = { Text(tab.label, maxLines = 1) }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            NavHost(navController = navController, startDestination = "home") {
                composable("home") {
                    DashboardScreen(
                        vm = vm,
                        onQuickAction = { action ->
                            when (action) {
                                "harvest" -> { recordsSubTab = 0; recordsAddSignal = "harvest"; navController.navigate("records") }
                                "pest" -> { recordsSubTab = 2; recordsAddSignal = "pest"; navController.navigate("records") }
                                "fertilizer" -> { recordsSubTab = 3; recordsAddSignal = "fertilizer"; navController.navigate("records") }
                                "income" -> { recordsSubTab = 4; recordsAddSignal = "income"; navController.navigate("records") }
                                "expense" -> { recordsSubTab = 4; recordsAddSignal = "expense"; navController.navigate("records") }
                                "task" -> navController.navigate("calendar_add")
                            }
                        },
                        onOpenTab = { target ->
                            navController.navigate(target) { launchSingleTop = true }
                        }
                    )
                }
                composable("my_farm") { MyFarmScreen(vm) }
                composable("records") {
                    RecordsHubScreen(
                        vm = vm,
                        initialSubTab = recordsSubTab,
                        openAddSignal = recordsAddSignal,
                        onConsumeSignal = { recordsAddSignal = null }
                    )
                }
                composable("reports") { ReportsScreen(vm) }
                composable("more") { MoreHubScreen { route -> navController.navigate(route) } }
                composable("calculators") { CalculatorsScreen(vm) { navController.popBackStack() } }
                composable("knowledge") { KnowledgeLibraryScreen(vm) { navController.popBackStack() } }
                composable("sales") { SalesScreen(vm) { navController.popBackStack() } }
                composable("inventory") { InventoryScreen(vm) { navController.popBackStack() } }
                composable("workers") { WorkersScreen(vm) { navController.popBackStack() } }
                composable("calendar") { CalendarScreen(vm, { navController.popBackStack() }, openAddOnMount = false) }
                composable("calendar_add") { CalendarScreen(vm, { navController.popBackStack() }, openAddOnMount = true) }
                composable("backup") { BackupScreen(vm) { navController.popBackStack() } }
                composable("settings") { SettingsScreen(vm, { navController.popBackStack() }, { navController.navigate("backup") }) }
                composable("about") { AboutScreen { navController.popBackStack() } }
            }
        }
    }
}
