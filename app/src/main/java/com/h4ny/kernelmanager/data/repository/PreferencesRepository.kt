package com.h4ny.kernelmanager.data.repository

import com.h4ny.kernelmanager.data.model.LanguageMode

import android.content.Context
import com.h4ny.kernelmanager.data.monitoring.MonitoringConfiguration
import com.h4ny.kernelmanager.data.monitoring.MonitoringMode
import com.h4ny.kernelmanager.data.monitoring.MonitoringPrecision
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.h4ny.kernelmanager.data.model.ThemeMode
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

private val Context.settingsDataStore by preferencesDataStore(
    name = "h4ny_kernel_manager_settings"
)

class PreferencesRepository(context: Context) {

    private val dataStore =
        context.applicationContext.settingsDataStore

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val LANGUAGE_MODE = stringPreferencesKey("language_mode")
        val MONITORING_START_ON_BOOT =
            booleanPreferencesKey("monitoring_start_on_boot")

        val MONITORING_MODE = stringPreferencesKey("monitoring_mode")
        val MONITORING_PRECISION = stringPreferencesKey("monitoring_precision")
    }

    val themeMode: Flow<ThemeMode> = dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { preferences ->
            ThemeMode.fromStorageKey(
                preferences[Keys.THEME_MODE]
            )
        }
        .distinctUntilChanged()

    val languageMode: Flow<LanguageMode> = dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { preferences ->
            LanguageMode.fromStorageKey(
                preferences[Keys.LANGUAGE_MODE]
            )
        }
        .distinctUntilChanged()

    val monitoringConfiguration: Flow<MonitoringConfiguration> =
        dataStore.data
            .catch { exception ->
                if (exception is IOException) {
                    emit(emptyPreferences())
                } else {
                    throw exception
                }
            }
            .map { preferences ->
                MonitoringConfiguration(
                    mode = MonitoringMode.fromStorageKey(
                        preferences[Keys.MONITORING_MODE]
                    ),
                    precision = MonitoringPrecision.fromStorageKey(
                        preferences[Keys.MONITORING_PRECISION]
                    ),
                    startOnBoot =
                        preferences[Keys.MONITORING_START_ON_BOOT]
                            ?: false
                )
            }
            .distinctUntilChanged()

    suspend fun setMonitoringConfiguration(
        configuration: MonitoringConfiguration
    ) {
        dataStore.edit { preferences ->
            preferences[Keys.MONITORING_MODE] =
                configuration.mode.storageKey
            preferences[Keys.MONITORING_PRECISION] =
                configuration.precision.storageKey
            preferences[Keys.MONITORING_START_ON_BOOT] =
                configuration.startOnBoot
        }
    }

    suspend fun setLanguageMode(mode: LanguageMode) {
        dataStore.edit { preferences ->
            preferences[Keys.LANGUAGE_MODE] = mode.storageKey
        }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        dataStore.edit { preferences ->
            preferences[Keys.THEME_MODE] = mode.storageKey
        }
    }
}
