package uk.ac.cardiff.alex.testaudio.data.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import uk.ac.cardiff.alex.testaudio.data.db.ScoreEntry
import uk.ac.cardiff.alex.testaudio.data.db.ScoreRepository

class ScoreDatabaseViewModel(
    private val repository: ScoreRepository
) : ViewModel() {

    private val _scores = MutableStateFlow<List<ScoreEntry>>(emptyList())
    val scores: StateFlow<List<ScoreEntry>> = _scores.asStateFlow()

    fun loadScores() {
        viewModelScope.launch {
            repository.getScores()
                .collect { _scores.value = it }
        }
    }

    fun addScore(entry: ScoreEntry) {
        viewModelScope.launch {
            repository.insertScore(entry)
        }
    }

    class Factory(private val repository: ScoreRepository) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(ScoreDatabaseViewModel::class.java)) {
                @Suppress("UNCHECKED_CAST")
                return ScoreDatabaseViewModel(repository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}