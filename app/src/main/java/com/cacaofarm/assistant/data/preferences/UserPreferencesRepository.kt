package com.cacaofarm.assistant.data.preferences

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.cacaofarm.assistant.security.PinSecurityHelper
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "cacao_farm_prefs")

enum class ThemeMode(val label: String) {
    SYSTEM("System"),
    LIGHT("Light"),
    DARK("Dark")
}

data class UserPrefs(
    val onboardingCompleted: Boolean = false,
    val selectedFarmId: String = "",
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val currencyCode: String = "PHP",
    val languageCode: String = "en",
    val areaUnit: String = "ha",
    val weightUnit: String = "kg",
    val notificationsEnabled: Boolean = true,
    val knowledgeFontScale: Float = 1.0f,
    val pinEnabled: Boolean = false,
    val pinSalt: String = "",
    val pinHash: String = ""
)

class UserPreferencesRepository(private val context: Context) {
    private object Keys {
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val SELECTED_FARM_ID = stringPreferencesKey("selected_farm_id")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val CURRENCY_CODE = stringPreferencesKey("currency_code")
        val LANGUAGE_CODE = stringPreferencesKey("language_code")
        val AREA_UNIT = stringPreferencesKey("area_unit")
        val WEIGHT_UNIT = stringPreferencesKey("weight_unit")
        val NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
        val KNOWLEDGE_FONT_SCALE = floatPreferencesKey("knowledge_font_scale")
        val PIN_ENABLED = booleanPreferencesKey("pin_enabled")
        val PIN_SALT = stringPreferencesKey("pin_salt")
        val PIN_HASH = stringPreferencesKey("pin_hash")
    }

    val prefsFlow: Flow<UserPrefs> = context.dataStore.data.map { p ->
        UserPrefs(
            onboardingCompleted = p[Keys.ONBOARDING_COMPLETED] ?: false,
            selectedFarmId = p[Keys.SELECTED_FARM_ID] ?: "",
            themeMode = runCatching { ThemeMode.valueOf(p[Keys.THEME_MODE] ?: "SYSTEM") }.getOrDefault(ThemeMode.SYSTEM),
            currencyCode = p[Keys.CURRENCY_CODE] ?: "PHP",
            languageCode = p[Keys.LANGUAGE_CODE] ?: "en",
            areaUnit = p[Keys.AREA_UNIT] ?: "ha",
            weightUnit = p[Keys.WEIGHT_UNIT] ?: "kg",
            notificationsEnabled = p[Keys.NOTIFICATIONS_ENABLED] ?: true,
            knowledgeFontScale = p[Keys.KNOWLEDGE_FONT_SCALE] ?: 1.0f,
            pinEnabled = p[Keys.PIN_ENABLED] ?: false,
            pinSalt = p[Keys.PIN_SALT] ?: "",
            pinHash = p[Keys.PIN_HASH] ?: ""
        )
    }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        context.dataStore.edit { it[Keys.ONBOARDING_COMPLETED] = completed }
    }

    suspend fun setSelectedFarmId(farmId: String) {
        context.dataStore.edit { it[Keys.SELECTED_FARM_ID] = farmId }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.dataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setCurrencyCode(code: String) {
        context.dataStore.edit { it[Keys.CURRENCY_CODE] = code }
    }

    suspend fun setLanguageCode(code: String) {
        context.dataStore.edit { it[Keys.LANGUAGE_CODE] = code }
    }

    suspend fun setNotificationsEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.NOTIFICATIONS_ENABLED] = enabled }
    }

    suspend fun setKnowledgeFontScale(scale: Float) {
        context.dataStore.edit { it[Keys.KNOWLEDGE_FONT_SCALE] = scale.coerceIn(0.85f, 1.45f) }
    }

    suspend fun enablePin(pin: String) {
        val salt = PinSecurityHelper.generateSalt()
        val hash = PinSecurityHelper.hashPin(pin, salt)
        context.dataStore.edit {
            it[Keys.PIN_ENABLED] = true
            it[Keys.PIN_SALT] = salt
            it[Keys.PIN_HASH] = hash
        }
    }

    suspend fun disablePin() {
        context.dataStore.edit {
            it[Keys.PIN_ENABLED] = false
            it[Keys.PIN_SALT] = ""
            it[Keys.PIN_HASH] = ""
        }
    }

    suspend fun clearAll() {
        context.dataStore.edit { it.clear() }
    }
}
