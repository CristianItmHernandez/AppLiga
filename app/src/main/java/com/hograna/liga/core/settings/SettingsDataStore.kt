package com.hograna.liga.core.settings

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStoreFile
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SettingsDataStore(
    private val dataStore: DataStore<Preferences>
) {
    @Inject
    constructor(@ApplicationContext context: Context) : this(
        PreferenceDataStoreFactory.create(
            produceFile = { context.preferencesDataStoreFile("liga_alfa_bravo_settings") }
        )
    )

    val settingsFlow: Flow<AppSettings> = dataStore.data
        .catch { exception ->
            if (exception is IOException) emit(emptyPreferences()) else throw exception
        }
        .map { prefs ->
            val fontName = prefs[KEY_FONT_FAMILY]
            val font = AppFontFamily.entries.firstOrNull { it.name == fontName }
                ?: AppFontFamily.SANS_SERIF
            AppSettings(
                isDarkMode = prefs[KEY_DARK_MODE] ?: true,
                fontFamily = font,
                matchPosterBackgroundUri = prefs[KEY_POSTER_BG_URI]?.ifBlank { null },
                matchPosterPreset = prefs[KEY_POSTER_PRESET] ?: "STADIUM"
            )
        }

    suspend fun setDarkMode(isDarkMode: Boolean) {
        dataStore.edit { prefs ->
            prefs[KEY_DARK_MODE] = isDarkMode
        }
    }

    suspend fun setFontFamily(fontFamily: AppFontFamily) {
        dataStore.edit { prefs ->
            prefs[KEY_FONT_FAMILY] = fontFamily.name
        }
    }

    suspend fun setMatchPosterBackground(uri: String?, preset: String) {
        dataStore.edit { prefs ->
            if (uri.isNullOrBlank()) {
                prefs.remove(KEY_POSTER_BG_URI)
            } else {
                prefs[KEY_POSTER_BG_URI] = uri
            }
            prefs[KEY_POSTER_PRESET] = preset
        }
    }

    private companion object {
        val KEY_DARK_MODE = booleanPreferencesKey("is_dark_mode")
        val KEY_FONT_FAMILY = stringPreferencesKey("font_family")
        val KEY_POSTER_BG_URI = stringPreferencesKey("match_poster_bg_uri")
        val KEY_POSTER_PRESET = stringPreferencesKey("match_poster_preset")
    }
}
