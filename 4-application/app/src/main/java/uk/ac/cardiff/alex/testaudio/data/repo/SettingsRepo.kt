package uk.ac.cardiff.alex.testaudio.data.repo

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import uk.ac.cardiff.alex.testaudio.features.RecorderSettings

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(
    name = "recorder_settings"
)

class RecorderSettingsRepository(private val dataStore: DataStore<Preferences>) {

    private object Keys {
        val FOURIER_SIZE   = intPreferencesKey("fourier_size")
        val SAMPLE_COUNT   = intPreferencesKey("sample_count")
        val MAX_PEAKS      = intPreferencesKey("max_peaks")
        val STD_DEV_THRESHOLD = floatPreferencesKey("std_dev_threshold")
    }

    private val defaults = RecorderSettings()

    val settingsFlow: Flow<RecorderSettings> =
        dataStore.data.map { prefs ->
            val fourierSize = prefs[Keys.FOURIER_SIZE] ?: defaults.fourierSize
            RecorderSettings(
                fourierSize            = fourierSize,
                sampleCount            = prefs[Keys.SAMPLE_COUNT]       ?: defaults.sampleCount,
                maxPeaks               = prefs[Keys.MAX_PEAKS]          ?: defaults.maxPeaks,
                standardDeviationThreshold =
                    prefs[Keys.STD_DEV_THRESHOLD] ?: defaults.standardDeviationThreshold
            )
        }

    suspend fun save(settings: RecorderSettings) {
        dataStore.edit { prefs ->
            prefs[Keys.FOURIER_SIZE]       = settings.fourierSize
            prefs[Keys.SAMPLE_COUNT]       = settings.sampleCount
            prefs[Keys.MAX_PEAKS]          = settings.maxPeaks
            prefs[Keys.STD_DEV_THRESHOLD]  = settings.standardDeviationThreshold
        }
    }
}