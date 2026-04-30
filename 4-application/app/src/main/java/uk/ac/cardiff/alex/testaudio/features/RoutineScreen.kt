package uk.ac.cardiff.alex.testaudio.features

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import kotlinx.coroutines.delay
import uk.ac.cardiff.alex.testaudio.data.repo.Duration
import uk.ac.cardiff.alex.testaudio.core.FormatedTemplateText
import uk.ac.cardiff.alex.testaudio.data.repo.Routine
import uk.ac.cardiff.alex.testaudio.core.getTemplatedTextAndNote
import uk.ac.cardiff.alex.testaudio.R
import kotlin.math.roundToInt
import kotlin.random.Random
import kotlin.time.Duration.Companion.seconds

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RoutinePage(routine: Routine, startPracticeRoutineCallback: (Routine, Duration, Boolean) -> Unit) {
    var loops: Int = 0

    var randomisedText by remember { mutableStateOf(FormatedTemplateText("", Pair(-1,-1),Pair(-1,-1),Pair(-1,-1))) }

    var selectedIsRandom by remember { mutableStateOf(true) }
    var selectedDuration by remember { mutableStateOf(Duration.SECONDS_15) }

    LaunchedEffect(routine) {
        while(true) {
            val randomRoot: Int = Random.nextInt(12)
            val randomScaleDegree: Int = Random.nextInt(routine.offsets.size)
            val randomGuitarString: Int = Random.nextInt(6)
            randomisedText = getTemplatedTextAndNote(routine, randomRoot, randomScaleDegree, randomGuitarString, Random.nextBoolean())
            delay(1.seconds)
            loops++
        }
    }

    Scaffold(
        topBar = {
            Row(modifier= Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                TopAppBar(
                    modifier = Modifier.fillMaxWidth(0.5f),
                    title = {
                        Text(
                            stringResource(R.string.routine_top_bar_title),
                            fontWeight = FontWeight.Bold
                        )
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                )
                Button(onClick = {startPracticeRoutineCallback(routine, selectedDuration, selectedIsRandom)}, colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xAA18CC18)
                )) {
                    Text(stringResource(R.string.routine_practice_button))
                }
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 20.dp, vertical = 10.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 20.dp),
                    horizontalAlignment = Alignment.Start
                ) {
                    Text(
                        text = routine.title,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 20.dp),
                    horizontalAlignment = Alignment.Start
                ) {
                    Text(
                        text = stringResource(R.string.routine_examples_label),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.7f)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = getAnnotatedString(randomisedText),
                        fontWeight = FontWeight.Normal,
                        textAlign = TextAlign.Start,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 20.dp),
                    horizontalAlignment = Alignment.Start
                ) {
                    Row(modifier = Modifier.fillMaxWidth(0.8f), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(stringResource(R.string.routine_mode_in_order), style = MaterialTheme.typography.labelLarge, fontWeight = if (!selectedIsRandom) FontWeight.ExtraBold else FontWeight.Normal)
                        Text(stringResource(R.string.routine_mode_random), style = MaterialTheme.typography.labelLarge, fontWeight = if (selectedIsRandom) FontWeight.ExtraBold else FontWeight.Normal)
                    }
                    Switch(selectedIsRandom, {
                        isChecked -> selectedIsRandom = isChecked
                    })

                    Text(
                        text = stringResource(R.string.routine_duration_label),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.7f)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = selectedDuration.optionsName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onTertiaryContainer
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    val enumValues = Duration.entries
                    val sliderSteps = enumValues.size - 1

                    Slider(
                        value = selectedDuration.ordinal.toFloat(),
                        onValueChange = { raw ->
                            val index = raw.roundToInt().coerceIn(0, sliderSteps)
                            selectedDuration = enumValues[index]
                        },
                        valueRange = 0f..sliderSteps.toFloat(),
                        steps = sliderSteps - 1,
                        modifier = Modifier.fillMaxWidth(),
                        colors = SliderDefaults.colors(
                            thumbColor = MaterialTheme.colorScheme.tertiary,
                            activeTrackColor = MaterialTheme.colorScheme.tertiary,
                            inactiveTrackColor = MaterialTheme.colorScheme.onTertiaryContainer.copy(
                                alpha = 0.2f
                            )
                        )
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        enumValues.forEach { optionalDuration ->
                            Text(
                                text = optionalDuration.optionsName,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (optionalDuration == selectedDuration)
                                    MaterialTheme.colorScheme.tertiary
                                else
                                    MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.5f),
                                fontWeight = if (optionalDuration == selectedDuration)
                                    FontWeight.Bold
                                else
                                    FontWeight.Normal
                            )
                        }
                    }
                }
            }
        }
    }

}
