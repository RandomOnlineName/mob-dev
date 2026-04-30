package uk.ac.cardiff.alex.testaudio.features

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import uk.ac.cardiff.alex.testaudio.data.repo.Duration
import uk.ac.cardiff.alex.testaudio.core.FormatedTemplateText
import uk.ac.cardiff.alex.testaudio.core.RecorderService
import uk.ac.cardiff.alex.testaudio.data.repo.Routine
import uk.ac.cardiff.alex.testaudio.core.getNote
import uk.ac.cardiff.alex.testaudio.core.getTemplatedTextAndNote
import uk.ac.cardiff.alex.testaudio.core.noteNames
import uk.ac.cardiff.alex.testaudio.R
import java.time.Instant
import kotlin.math.absoluteValue
import kotlin.math.max
import kotlin.math.roundToInt
import kotlin.random.Random


data class PracticeScreenState(
    val activeRoutine: Routine,
    var targetNotePromptText: FormatedTemplateText,
    var targetNoteNumber: Int,
    var targetScaleDegree: Int,
    var targetScaleRoot: Int,
    var startTime: Instant,
    var completedTimeStamps: MutableList<Instant>,
    var isRandom: Boolean,
    var durationSetting: Duration,
){
    public fun testNote(note: Triple<String, Double, Double>, tolerance: Float): Boolean{
        return (note.first.equals(noteNames[targetNoteNumber]) && note.second.absoluteValue <= tolerance)
    }

    public fun completeNote(){
        completedTimeStamps.add(Instant.now())
        createNewTarget()
    }

    public fun createNewTarget(){
        if(isRandom){
            var randomRoot: Int = Random.nextInt(12)
            val randomScaleDegree: Int = Random.nextInt(activeRoutine.offsets.size)
            val randomGuitarString: Int = Random.nextInt(6)
            while((randomRoot + activeRoutine.offsets[randomScaleDegree]) % 12 == targetNoteNumber){
                randomRoot = Random.nextInt(12)
            }
            var randomQuestionOutput = getTemplatedTextAndNote(activeRoutine, randomScaleDegree, randomRoot, randomGuitarString, isRandom)
            targetNoteNumber = (randomRoot + activeRoutine.offsets[randomScaleDegree]) % 12
            targetNotePromptText = randomQuestionOutput
        }else{
            targetScaleDegree++
            if(targetScaleDegree >= activeRoutine.count || targetScaleRoot == -1){
                var newRoot: Int = Random.nextInt(12)
                while(targetScaleRoot == newRoot){
                    newRoot = Random.nextInt(12)
                }
                targetScaleRoot = newRoot
                targetScaleDegree = 0
            }
            val orderQuestionOutput = getTemplatedTextAndNote(activeRoutine, targetScaleDegree, targetScaleRoot, -1, isRandom)
            targetNoteNumber = (targetScaleRoot + activeRoutine.offsets[targetScaleDegree]) % 12
            targetNotePromptText = orderQuestionOutput
        }
    }
}
@Composable
fun PracticeScreen(routine: Routine, duration: Duration, isRandom: Boolean, recorderService: RecorderService, finishedPracticeCallback: (PracticeScreenState) -> Unit) {
    val practiceScreenStateFlow: MutableStateFlow<PracticeScreenState> = remember {
        val mutableState = MutableStateFlow(PracticeScreenState(
            activeRoutine = routine,
            targetNotePromptText = FormatedTemplateText("", Pair(-1,-1), Pair(-1,-1), Pair(-1,-1)),
            targetNoteNumber = -1,
            targetScaleDegree = -1,
            targetScaleRoot = -1,
            startTime = Instant.now(),
            completedTimeStamps = mutableListOf(),
            isRandom = isRandom,
            durationSetting = duration,
        ))
        mutableState.value.createNewTarget()
        return@remember mutableState
    }

    val practiceScreenState by practiceScreenStateFlow.collectAsState()

    val frequency = recorderService.getViewModel().estimateFrequency.collectAsStateWithLifecycle()
    val note = getNote(frequency.value, true)
    val isValidNote = !note.second.isNaN()
    val noteForgiveness = 0.12f;

    val text = practiceScreenState.targetNotePromptText
    val noteNumber = practiceScreenState.targetNoteNumber
    val score = practiceScreenState.completedTimeStamps.size

    if(practiceScreenState.testNote(note, noteForgiveness) && isValidNote){
        practiceScreenStateFlow.update { state ->
            val newState = state.copy()
            newState.completeNote()
            return@update newState
        }
    }

    var timeRemaining by remember { mutableStateOf(duration.count) }
    var timeRemainingCount by remember { mutableStateOf(0) }
    LaunchedEffect(routine) {
        timeRemaining = duration.count
        timeRemainingCount = 0
        while (timeRemaining > 0) {
            timeRemainingCount++
            val currentTime = Instant.now()
            val timeSinceStart = currentTime.toEpochMilli() - practiceScreenState.startTime.toEpochMilli()
            delay(max((timeRemainingCount * 1000) - timeSinceStart, 0))

            timeRemaining = duration.count - (timeSinceStart/1000.0f).roundToInt()
            if(timeRemaining <= 0){
                finishedPracticeCallback(practiceScreenState)
            }
        }
    }

    Column (modifier = Modifier.fillMaxSize()) {
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.primaryContainer,
            modifier = Modifier
                .align(Alignment.End)
                .padding(16.dp)
        ) {
            Button(onClick = {
                practiceScreenStateFlow.update { state ->
                    val newState = state.copy()
                    newState.completeNote()
                    return@update newState
                }
            }, modifier = Modifier.size(20.dp, 15.dp), colors = ButtonColors(Color(0xFF00FF00), Color(0xFF00AA00), Color(0xFF00FF00), Color(0xFF00FF00))) {
                Text(stringResource(R.string.practice_debug_score))
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
                    .align(Alignment.Start),
                verticalAlignment = Alignment.CenterVertically
            ) {

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.width(64.dp)
                ) {
                    Text(
                        text = timeRemaining.toString(),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = if (timeRemaining <= 10)
                            MaterialTheme.colorScheme.error
                        else
                            MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = stringResource(R.string.practice_seconds_label),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }


                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = routine.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (isRandom) stringResource(R.string.practice_mode_random) else stringResource(R.string.practice_mode_ordered),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }


                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.width(64.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = score.toString(),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = stringResource(R.string.practice_score_label),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                        )
                    }
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = getAnnotatedString(text),
                    style = MaterialTheme.typography.displaySmall,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.primary,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.fillMaxWidth()
                )

            }

            TunerDisplay(
                isValidNote = isValidNote,
                note = note,
                noteForgiveness = noteForgiveness,
                modifier = Modifier.fillMaxWidth()
            )

            Text(
                text = stringResource(R.string.practice_debug_hint, noteNames[practiceScreenState.targetNoteNumber]),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
            )
        }
    }
}
