package uk.ac.cardiff.alex.testaudio.data.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import uk.ac.cardiff.alex.testaudio.data.repo.RecorderSettingsRepository
import uk.ac.cardiff.alex.testaudio.features.RecorderSettings

class FrequenciesViewModel(val repository: RecorderSettingsRepository) : ViewModel() {
    public val estimateFrequency: MutableStateFlow<Double> = MutableStateFlow<Double>(Double.NaN)
    public val isRecordingActive: MutableStateFlow<Boolean> = MutableStateFlow<Boolean>(false)
    public val isPreventedByPermissions = MutableStateFlow<Boolean>(false)

    val settings: StateFlow<RecorderSettings> = repository.settingsFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = RecorderSettings()
        )

    fun save(newSettings: RecorderSettings) {
        viewModelScope.launch { repository.save(newSettings) }
    }

    fun updateFrequency(frequency: Double){
        estimateFrequency.value = frequency
    }

    fun setIsRecording(isActive: Boolean){
        isRecordingActive.value = isActive
    }
}

class FrequenciesViewModelFactory(val repo: RecorderSettingsRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(FrequenciesViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return FrequenciesViewModel(repo) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}