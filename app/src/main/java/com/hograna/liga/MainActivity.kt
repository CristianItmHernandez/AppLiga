package com.hograna.liga

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hograna.liga.core.settings.AppSettings
import com.hograna.liga.core.settings.SettingsDataStore
import com.hograna.liga.ui.navigation.MainScaffoldWithFab
import com.hograna.liga.ui.theme.HogRanaTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var settingsDataStore: SettingsDataStore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val appSettings by settingsDataStore.settingsFlow
                .collectAsStateWithLifecycle(initialValue = AppSettings())
            HogRanaTheme(settings = appSettings) {
                MainScaffoldWithFab()
            }
        }
    }
}
