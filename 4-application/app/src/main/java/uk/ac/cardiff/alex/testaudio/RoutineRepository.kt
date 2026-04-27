package uk.ac.cardiff.alex.testaudio

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable

@Serializable
data class Routine(
    val id: Int,
    val title: String,
    val description: String,
    val template: String,
    val count: Int,
    val offsets: List<Int>
)
class RoutineRepository(val datasource: RoutineAssetDataSource) {
    suspend fun loadRoutines(): List<Routine>{
        return datasource.loadRoutines()
    }
}

data class RoutineViewModelState(
    var isLoaded: Boolean,
    var routines: List<Routine>,
    var errorMessage: String?
)
class RoutineViewModel(private val repository: RoutineRepository): ViewModel(){
    val routineState =
        MutableStateFlow<RoutineViewModelState>(
            RoutineViewModelState(
                false, listOf(), null
            )
        )
    init {
        loadItems()
    }

    fun loadItems(){
        viewModelScope.launch {
            try{
                routineState.value.routines = repository.loadRoutines()
                routineState.value.isLoaded = true
                routineState.value.errorMessage = null
            }catch (e: Exception) {
                routineState.value.errorMessage = e.message
            }
        }
    }

    fun getRoutine(routineId: Int): Routine {
        if(routineState.value.isLoaded){
            val routine: Routine? = routineState.value.routines.find { routine -> routine.id == routineId }
            if (routine != null){
                return routine
            }else{
                throw IllegalArgumentException("routine does not exist")
            }
        }else{
            throw IllegalStateException("routine requested before routines were loaded loading")
        }
    }

    class Factory(private val repository: RoutineRepository) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            @Suppress("UNCHECKED_CAST")
            return RoutineViewModel(repository) as T
        }
    }
}