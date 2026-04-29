package uk.ac.cardiff.alex.testaudio

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.room.ColumnInfo
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.Instant
import java.util.Date

@Entity
data class ScoreEntry(
    @PrimaryKey(autoGenerate = true) val uid: Int,
    @ColumnInfo(name = "score_timestamp") var scoreTimestamp: Date = Date.from(Instant.now()),
    @ColumnInfo(name = "routine_id") val routineId: Int,
    @ColumnInfo(name = "score_duration") val scoreDurationOrdinal: Int,
    @ColumnInfo(name = "score_type") val scoreType: String,
    @ColumnInfo(name = "score_times") val scoreList: List<Float>,
    @ColumnInfo(name = "score_total") val scoreTotal: Int
)

class ScoreConverters {
    @TypeConverter
    fun fromDate(date: Date?): Long? = date?.time

    @TypeConverter
    fun toDate(epochMilli: Long?): Date? = epochMilli?.let { Date(it) }

    @TypeConverter
    fun fromFloatList(list: List<Float>?): String? = list?.joinToString(",")

    @TypeConverter
    fun toFloatList(value: String): List<Float> =
        value.split(",").mapNotNull { it.trim().toFloatOrNull() }
}

interface BaseScoreDao {
    fun getAllScoreForRoutine(requestedRoutineId: Int): Flow<List<ScoreEntry>>
    fun getAllScores(): Flow<List<ScoreEntry>>
    suspend fun insertScore(scoreEntry: ScoreEntry)

    suspend fun insertScoreWithTimestamp(entry: ScoreEntry) {
        entry.scoreTimestamp = Date(System.currentTimeMillis())
        insertScore(entry)
    }
}

class ScoreRepository(private val dao: ScoreDao) {

    fun getScores(): Flow<List<ScoreEntry>> =
        dao.getAllScores()

    suspend fun insertScore(entry: ScoreEntry) =
        dao.insertScoreWithTimestamp(entry)
}

@Dao
abstract class ScoreDao : BaseScoreDao {

    @Query("SELECT * FROM ScoreEntry WHERE routine_id == (:requestedRoutineId)")
    abstract override fun getAllScoreForRoutine(requestedRoutineId: Int): Flow<List<ScoreEntry>>  // Flow, not List

    @Query("SELECT * FROM ScoreEntry")
    abstract override fun getAllScores(): Flow<List<ScoreEntry>>  // Flow, not List

    @Insert(onConflict = OnConflictStrategy.ABORT)
    abstract override suspend fun insertScore(scoreEntry: ScoreEntry)  // suspend for writes
}

@Database(entities = [ScoreEntry::class], version = 1)
@TypeConverters(ScoreConverters::class)
abstract class ScoreDatabase : RoomDatabase() {
    abstract fun scoreDao(): ScoreDao

    companion object {
        @Volatile private var INSTANCE: ScoreDatabase? = null

        fun getInstance(context: Context): ScoreDatabase =
            INSTANCE ?: synchronized(this) {
                Room.databaseBuilder(
                    context.applicationContext,
                    ScoreDatabase::class.java,
                    "score_database"
                ).build().also { INSTANCE = it }
            }
    }
}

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