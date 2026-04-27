package uk.ac.cardiff.alex.testaudio.features

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.delay
import uk.ac.cardiff.alex.testaudio.Duration
import uk.ac.cardiff.alex.testaudio.PracticeUIViewModel
import uk.ac.cardiff.alex.testaudio.R
import uk.ac.cardiff.alex.testaudio.RecorderService
import uk.ac.cardiff.alex.testaudio.Routine
import uk.ac.cardiff.alex.testaudio.getNote
import uk.ac.cardiff.alex.testaudio.noteNames


@Composable
fun PracticeScreen(routine: Routine, duration: Duration, isRandom: Boolean, recorderService: RecorderService, practiceUIViewModel: PracticeUIViewModel) {
    val frequency = recorderService.getViewModel().estimateFrequency.collectAsStateWithLifecycle()
    val note = getNote(frequency.value, true)
    val isValidNote = !note.second.isNaN()
    val noteForgiveness = 0.12f;

    val text = practiceUIViewModel.targetNotePromptText.collectAsStateWithLifecycle()
    val noteNumber = practiceUIViewModel.targetNoteNumber.collectAsStateWithLifecycle()
    val score = practiceUIViewModel.getScore()

    practiceUIViewModel.setSettings(isRandom, duration)
    if(practiceUIViewModel.testNote(note, noteForgiveness) && isValidNote){
        practiceUIViewModel.completeNote()
    }

    var timeRemaining by remember { mutableStateOf(duration.count) }
    LaunchedEffect(duration.count) {
        timeRemaining = duration.count
        while (timeRemaining > 0) {
            delay(1000L)
            timeRemaining--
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
            Button(onClick = {practiceUIViewModel.completeNote()}, modifier = Modifier.size(20.dp, 15.dp), colors = ButtonColors(Color(0xFF00FF00))) {}
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
                    .align(Alignment.Start),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Countdown — top left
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
                        text = "sec",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // Routine title + mode — top center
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
                        text = if (isRandom) "Random" else "Ordered",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // Score badge — top right (mirrors countdown width for balance)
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
                            text = "score",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                        )
                    }
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = getAnnotatedString(text.value),
                    style = MaterialTheme.typography.displayMedium,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.primary,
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
                text = "Debug hint: ${noteNames[practiceUIViewModel.getTargetNoteNumber()]}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
            )
        }
    }
}