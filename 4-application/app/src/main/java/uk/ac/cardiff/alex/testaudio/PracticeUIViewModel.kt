package uk.ac.cardiff.alex.testaudio

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import kotlinx.coroutines.flow.MutableStateFlow
import java.time.Instant
import kotlin.math.absoluteValue
import kotlin.random.Random

class PracticeUIViewModel() : ViewModel() {
    public val activeRoutine: MutableStateFlow<Routine?> = MutableStateFlow(null)
    public val targetNotePromptText: MutableStateFlow<FormatedTemplateText> = MutableStateFlow<FormatedTemplateText>(FormatedTemplateText("", Pair(-1,-1), Pair(-1,-1), Pair(-1,-1)))
    public val targetNoteNumber: MutableStateFlow<Int> = MutableStateFlow<Int>(-1)//both index into noteNames Array
    private val targetScaleDegree: MutableStateFlow<Int> = MutableStateFlow<Int>(-1)
    private val targetScaleRoot: MutableStateFlow<Int> = MutableStateFlow<Int>(-1)
    private val startTime: MutableStateFlow<Instant> = MutableStateFlow<Instant>(Instant.EPOCH)
    private val completedTimeStamps: MutableStateFlow<MutableList<Instant>> =
        MutableStateFlow<MutableList<Instant>>(MutableList<Instant>(0, { index -> Instant.EPOCH}))
    private val isRandom: MutableStateFlow<Boolean> = MutableStateFlow<Boolean>(true)
    private val durationSetting: MutableStateFlow<Duration> = MutableStateFlow<Duration>(Duration.SECONDS_15)

    public fun start(routine: Routine, isRandom: Boolean, durationSetting: Duration){
        activeRoutine.value = routine
        Instant.now()
        startTime.value = Instant.now()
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
        targetNotePromptText.value = FormatedTemplateText("", Pair(-1,-1), Pair(-1,-1), Pair(-1,-1))
        targetNoteNumber.value = -1
        targetScaleRoot.value = -1
        targetScaleDegree.value = -1
        completedTimeStamps.value = MutableList<Instant>(0, { index -> Instant.EPOCH})
    }

    public fun getTargetNoteNumber(): Int {
        return targetNoteNumber.value
    }

    public fun getScore(): Int {
        return completedTimeStamps.value.size
    }
    public fun getRoot(): Int {
        return targetScaleRoot.value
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
        completedTimeStamps.value.add(Instant.now())
        createNewTarget()
    }
    private fun createNewTarget(){
        if(activeRoutine.value == null){
            throw IllegalStateException("Active routine is null")
        }
        if(isRandom.value){
            var randomRoot: Int = Random.nextInt(12)
            val randomScaleDegree: Int = Random.nextInt(activeRoutine.value!!.offsets.size)
            val randomGuitarString: Int = Random.nextInt(6)
            while((randomRoot + activeRoutine.value!!.offsets[randomScaleDegree]) % 12 == targetNoteNumber.value){
                randomRoot = Random.nextInt(12)
            }
            var randomQuestionOutput = getTemplatedTextAndNote(activeRoutine.value!!, randomScaleDegree, randomRoot, randomGuitarString, isRandom.value)
            targetNoteNumber.value = (randomRoot + activeRoutine.value!!.offsets[randomScaleDegree]) % 12
            targetNotePromptText.value = randomQuestionOutput
        }else{
            targetScaleDegree.value++
            if(targetScaleDegree.value >= activeRoutine.value!!.count || targetScaleRoot.value == -1){
                var newRoot: Int = Random.nextInt(12)
                while(targetScaleRoot.value == newRoot){
                    newRoot = Random.nextInt(12)
                }
                targetScaleRoot.value = newRoot
                targetScaleDegree.value = 0
            }
            val orderQuestionOutput = getTemplatedTextAndNote(activeRoutine.value!!, targetScaleDegree.value, targetScaleRoot.value, -1, isRandom.value)
            targetNoteNumber.value = (targetScaleRoot.value + activeRoutine.value!!.offsets[targetScaleDegree.value]) % 12
            targetNotePromptText.value = orderQuestionOutput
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