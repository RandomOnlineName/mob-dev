package uk.ac.cardiff.alex.testaudio

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch

class FrequenciesViewModel() : ViewModel() {
    public val estimateFrequency: MutableStateFlow<Double> = MutableStateFlow<Double>(Double.NaN)
    public val isRecordingActive: MutableStateFlow<Boolean> = MutableStateFlow<Boolean>(false)

    fun updateFrequency(frequency: Double){
        estimateFrequency.value = frequency
    }

    fun setIsRecording(isActive: Boolean){
        isRecordingActive.value = isActive
    }
}

class FrequenciesViewModelFactory() : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(FrequenciesViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return FrequenciesViewModel() as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}