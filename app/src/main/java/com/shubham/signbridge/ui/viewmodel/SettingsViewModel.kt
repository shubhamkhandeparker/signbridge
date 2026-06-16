package com.shubham.signbridge.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

private val android.content.Context.settingsStore by preferencesDataStore(name = "signbridge_settings")
private val TEXT_SCALE_KEY = floatPreferencesKey("text_scale")

class SettingsViewModel(app: Application) : AndroidViewModel(app) {

    // 1.0 = normal, 1.5 = large, 2.0 = extra large
    var textScale by mutableStateOf(1.0f)
        private set

    init {
        viewModelScope.launch {
            val prefs = getApplication<Application>().settingsStore.data.first()
            textScale = prefs[TEXT_SCALE_KEY] ?: 1.0f
        }
    }

    fun updateTextScale(scale: Float) {
        textScale = scale
        viewModelScope.launch {
            getApplication<Application>().settingsStore.edit { it[TEXT_SCALE_KEY] = scale }
        }
    }
}