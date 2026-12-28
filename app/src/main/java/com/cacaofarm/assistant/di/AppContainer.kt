package com.cacaofarm.assistant.di

import android.content.Context
import com.cacaofarm.assistant.data.backup.BackupManager
import com.cacaofarm.assistant.data.local.database.CacaoFarmDatabase
import com.cacaofarm.assistant.data.preferences.UserPreferencesRepository
import com.cacaofarm.assistant.data.repository.CacaoFarmRepository

class AppContainer(context: Context) {
    private val appContext = context.applicationContext
    val database: CacaoFarmDatabase by lazy { CacaoFarmDatabase.create(appContext) }
    val repository: CacaoFarmRepository by lazy { CacaoFarmRepository(database) }
    val preferences: UserPreferencesRepository by lazy { UserPreferencesRepository(appContext) }
    val backupManager: BackupManager by lazy { BackupManager(appContext, database) }
}
