package uk.ac.cardiff.alex.testaudio

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import kotlinx.coroutines.flow.MutableStateFlow
import kotlin.math.absoluteValue
import kotlin.random.Random
import kotlin.text.equals
import kotlin.time.Clock
import kotlin.time.Instant

class PracticeUIViewModel() : ViewModel() {
    public val activeRoutine: MutableStateFlow<Routine?> = MutableStateFlow(null)
    public val targetNotePromptText: MutableStateFlow<String> = MutableStateFlow<String>("")
    private val targetNoteNumber: MutableStateFlow<Int> = MutableStateFlow<Int>(-1)//both index into noteNames Array
    private val targetScaleDegree: MutableStateFlow<Int> = MutableStateFlow<Int>(-1)
    private val targetScaleRoot: MutableStateFlow<Int> = MutableStateFlow<Int>(-1)
    private val startTime: MutableStateFlow<Instant> = MutableStateFlow<Instant>(Instant.fromEpochSeconds(0L, 0))
    private val completedTimeStamps: MutableStateFlow<MutableList<Instant>> =
        MutableStateFlow<MutableList<Instant>>(MutableList<Instant>(0, { index -> Instant.DISTANT_PAST}))
    private val isRandom: MutableStateFlow<Boolean> = MutableStateFlow<Boolean>(true)
    private val durationSetting: MutableStateFlow<Duration> = MutableStateFlow<Duration>(Duration.SECONDS_15)

    public fun start(routine: Routine, isRandom: Boolean, durationSetting: Duration){
        activeRoutine.value = routine
        startTime.value = Clock.System.now()
        setSettings(isRandom, durationSetting)
        if(!isRandom){
            targetScaleDegree.value = 0
        }
        createNewTarget()
    }
    public fun setSettings(isRandom: Boolean, durationSetting: Duration){
        this.isRandom.value = isRandom
        this.durationSetting.value = durationSetting
    }

    public fun clear(){
        activeRoutine.value = null
        targetNotePromptText.value = ""
        targetNoteNumber.value = -1
        targetScaleRoot.value = -1
        targetScaleDegree.value = -1
        completedTimeStamps.value = MutableList<Instant>(0, { index -> Instant.DISTANT_PAST})
    }

    public fun getTargetNoteNumber(): Int {
        return targetNoteNumber.value
    }

    public fun getScore(): Int {
        return completedTimeStamps.value.size
    }

    public fun getCompletedTimestamps(): List<Instant>{
        return completedTimeStamps.value
    }
    public fun testNote(note: Triple<String, Double, Double>, tolerance: Float): Boolean{
        return (note.first.equals(noteNames[targetNoteNumber.value]) && note.second.absoluteValue <= tolerance)
    }

    public fun completeNote(){
        if(activeRoutine.value == null){
            return
        }
        completedTimeStamps.value.add(Clock.System.now())
        createNewTarget()
    }
    private fun createNewTarget(){
        if(isRandom.value){
            var randomQuestionOutput = getRandomisedTextAndNote(activeRoutine.value!!)
            while(randomQuestionOutput.second == targetNoteNumber.value){
                randomQuestionOutput = getRandomisedTextAndNote(activeRoutine.value!!)
            }
            targetNoteNumber.value = randomQuestionOutput.second
            targetNotePromptText.value = randomQuestionOutput.first
        }else{
            if(targetScaleDegree.value >= activeRoutine.value!!.count || targetScaleRoot.value == -1){
                var newRoot: Int = Random.nextInt(12)
                while(targetScaleRoot.value == newRoot){
                    newRoot = Random.nextInt(12)
                }
                targetScaleRoot.value = newRoot
                targetScaleDegree.value = 0
            }
            val orderQuestionOutput = getOrderedTextAndNote(activeRoutine.value!!, targetScaleDegree.value, targetScaleRoot.value)
            targetNotePromptText.value = orderQuestionOutput.first
            targetNoteNumber.value = orderQuestionOutput.second
            targetScaleDegree.value++
        }
    }
    class PracticeUIViewModelFactory() : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(PracticeUIViewModel::class.java)) {
                @Suppress("UNCHECKED_CAST")
                return PracticeUIViewModel() as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}