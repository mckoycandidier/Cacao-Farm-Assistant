package com.cacaofarm.assistant.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.cacaofarm.assistant.data.backup.BackupManager
import com.cacaofarm.assistant.data.local.entity.*
import com.cacaofarm.assistant.data.preferences.ThemeMode
import com.cacaofarm.assistant.data.preferences.UserPreferencesRepository
import com.cacaofarm.assistant.data.preferences.UserPrefs
import com.cacaofarm.assistant.data.repository.CacaoFarmRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class CacaoAppViewModel(
    val repository: CacaoFarmRepository,
    val preferences: UserPreferencesRepository,
    val backupManager: BackupManager
) : ViewModel() {

    val prefs: StateFlow<UserPrefs> = preferences.prefsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserPrefs())

    val farms = repository.farms.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val zones = repository.zones.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val varieties = repository.varieties.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val treeRecords = repository.treeRecords.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val harvests = repository.harvests.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val pestReferences = repository.pestReferences.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val pestRecords = repository.pestRecords.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val fertilizerProducts = repository.fertilizerProducts.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val fertilizerLogs = repository.fertilizerLogs.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val soilAnalyses = repository.soilAnalyses.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val compostRecords = repository.compostRecords.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val fermentations = repository.fermentations.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val dryings = repository.dryings.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val inventoryItems = repository.inventoryItems.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val inventoryMovements = repository.inventoryMovements.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val buyers = repository.buyers.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val sales = repository.sales.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val transactions = repository.transactions.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val workers = repository.workers.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val attendance = repository.attendance.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val payroll = repository.payroll.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val advances = repository.advances.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val tasks = repository.tasks.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val knowledgeArticles = repository.knowledgeArticles.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val bookmarks = repository.bookmarks.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val calculatorHistory = repository.calculatorHistory.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val backupHistory = repository.backupHistory.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _selectedFarmId = MutableStateFlow("")
    val selectedFarmId: StateFlow<String> = combine(_selectedFarmId, prefs, farms) { local, p, fList ->
        val candidate = local.ifBlank { p.selectedFarmId }
        if (fList.any { it.id == candidate }) candidate else fList.firstOrNull()?.id.orEmpty()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "")

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    fun showMessage(msg: String) {
        _snackbarMessage.value = msg
    }

    fun clearMessage() {
        _snackbarMessage.value = null
    }

    fun selectFarm(farmId: String) {
        _selectedFarmId.value = farmId
        viewModelScope.launch { preferences.setSelectedFarmId(farmId) }
    }

    fun completeOnboarding(loadDemo: Boolean, newFarmName: String = "", ownerName: String = "") {
        viewModelScope.launch {
            repository.ensureStaticReferenceSeeded()
            if (loadDemo) {
                val demoId = repository.seedDemoFarm()
                preferences.setSelectedFarmId(demoId)
                showMessage("Loaded Demo Cacao Integrated Farm (removable in Settings).")
            } else if (newFarmName.isNotBlank()) {
                val farmId = com.cacaofarm.assistant.util.newUuid()
                repository.saveFarm(
                    FarmEntity(
                        id = farmId,
                        name = newFarmName.trim(),
                        ownerName = ownerName.trim().ifBlank { "Farm Owner" }
                    )
                )
                preferences.setSelectedFarmId(farmId)
            }
            preferences.setOnboardingCompleted(true)
        }
    }

    fun setThemeMode(mode: ThemeMode) = viewModelScope.launch { preferences.setThemeMode(mode) }
    fun setCurrency(code: String) = viewModelScope.launch { preferences.setCurrencyCode(code) }
    fun setLanguage(code: String) = viewModelScope.launch { preferences.setLanguageCode(code) }
    fun setNotifications(enabled: Boolean) = viewModelScope.launch { preferences.setNotificationsEnabled(enabled) }
    fun setKnowledgeFontScale(scale: Float) = viewModelScope.launch { preferences.setKnowledgeFontScale(scale) }
    fun enablePin(pin: String) = viewModelScope.launch { preferences.enablePin(pin); showMessage("Local PIN lock enabled") }
    fun disablePin() = viewModelScope.launch { preferences.disablePin(); showMessage("Local PIN lock disabled") }

    fun loadDemoData() = viewModelScope.launch {
        val id = repository.seedDemoFarm()
        selectFarm(id)
        showMessage("Demo Cacao Integrated Farm loaded")
    }

    fun removeDemoData() = viewModelScope.launch {
        repository.removeDemoData()
        showMessage("Demo data removed")
    }

    fun resetAllData() = viewModelScope.launch {
        repository.resetAllUserData()
        preferences.clearAll()
        showMessage("All local app data cleared")
    }

    fun toggleTask(id: String, completed: Boolean) = viewModelScope.launch {
        repository.toggleTask(id, completed)
    }

    class Factory(
        private val repository: CacaoFarmRepository,
        private val preferences: UserPreferencesRepository,
        private val backupManager: BackupManager
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return CacaoAppViewModel(repository, preferences, backupManager) as T
        }
    }
}
