package uk.ac.cardiff.alex.testaudio.data.datasource

import android.content.Context
import kotlinx.serialization.json.Json
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import uk.ac.cardiff.alex.testaudio.data.repo.Routine

class RoutineAssetDataSource(private val context: Context) {

    private val json = Json { ignoreUnknownKeys = true }

    suspend fun loadRoutines(): List<Routine> = withContext(Dispatchers.IO) {
        val jsonString = context.assets
            .open("routines.json")       // opens the file from assets/
            .bufferedReader()
            .use { it.readText() }    // reads and closes the stream

        json.decodeFromString<List<Routine>>(jsonString)
    }
}