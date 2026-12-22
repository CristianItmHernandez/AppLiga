package com.hograna.liga.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hograna.liga.core.settings.AppFontFamily
import com.hograna.liga.core.settings.AppSettings
import com.hograna.liga.core.settings.SettingsDataStore
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val settingsDataStore: SettingsDataStore
) : ViewModel() {

    val settings: StateFlow<AppSettings> = settingsDataStore.settingsFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = AppSettings()
        )

    fun setDarkMode(isDarkMode: Boolean) {
        viewModelScope.launch {
            settingsDataStore.setDarkMode(isDarkMode)
        }
    }

    fun setFontFamily(fontFamily: AppFontFamily) {
        viewModelScope.launch {
            settingsDataStore.setFontFamily(fontFamily)
        }
    }
}
