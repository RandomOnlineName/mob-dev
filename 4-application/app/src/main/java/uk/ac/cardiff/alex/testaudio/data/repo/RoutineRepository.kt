package uk.ac.cardiff.alex.testaudio.data.repo

import kotlinx.serialization.Serializable
import uk.ac.cardiff.alex.testaudio.data.datasource.RoutineAssetDataSource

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