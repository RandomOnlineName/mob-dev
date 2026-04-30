package uk.ac.cardiff.alex.testaudio.features

import android.annotation.SuppressLint
import android.icu.text.DecimalFormat
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import uk.ac.cardiff.alex.testaudio.R
import uk.ac.cardiff.alex.testaudio.core.RecorderService
import uk.ac.cardiff.alex.testaudio.core.getNote
import kotlin.math.absoluteValue
import kotlin.ranges.contains


val pointerShape = GenericShape { size, _ ->
    val w = size.width
    val h = size.height
    moveTo(w / 2f, 0f)
    lineTo(w, h * 1.0f)
    lineTo(0f, h * 1.0f)
    close()
}
@SuppressLint("UnusedBoxWithConstraintsScope")
@Composable
fun TunerScreen(recorderService: RecorderService) {
    val frequency = recorderService.getViewModel().estimateFrequency.collectAsStateWithLifecycle()
    val note = getNote(frequency.value, false)
    val isValidNote = !note.second.isNaN()
    val noteForgiveness = 0.12f;

    Surface(modifier = Modifier.fillMaxSize()) {
        Column(
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                .fillMaxWidth(),
                contentAlignment = Alignment.TopEnd
            ) { PopupScreen() }
            Column(
            ) {
                TunerDisplay(isValidNote, note, noteForgiveness, modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 32.dp))
            }
        }
    }
}

@Composable
fun TunerDisplay(isValidNote: Boolean, note: Triple<String, Double, Double>, noteForgiveness: Float, modifier: Modifier)
{
    val onSurfaceVariant = MaterialTheme.colorScheme.onSurfaceVariant

    Column(modifier=modifier, verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally) {

        val decimalFormater = DecimalFormat("#,##0.00")
        decimalFormater.positivePrefix = "+";
        val decimalPart = decimalFormater.format(note.second.toFloat())

        Text(
            text = if (isValidNote) note.first else stringResource(R.string.tuner_play_note),
            style = MaterialTheme.typography.displayLarge,
            fontFamily = FontFamily(Font(R.font.notomusic, FontWeight.Normal)),
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurface,
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = if (!isValidNote) stringResource(R.string.tuner_no_note_symbol) else decimalPart,
            style = MaterialTheme.typography.labelLarge,
            color = if (!isValidNote) onSurfaceVariant
            else if (note.second.absoluteValue < noteForgiveness) MaterialTheme.colorScheme.primary
            else onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(40.dp))

        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(vertical = 24.dp, horizontal = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    listOf(
                        stringResource(R.string.tuner_scale_m50),
                        stringResource(R.string.tuner_scale_m25),
                        stringResource(R.string.tuner_scale_000),
                        stringResource(R.string.tuner_scale_p25),
                        stringResource(R.string.tuner_scale_p50)
                    ).forEach { label ->
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall,
                            color = onSurfaceVariant.copy(alpha = 0.5f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surface),
                    contentAlignment = Alignment.CenterStart
                ) {
                    val trackWidth = maxWidth

                    if (isValidNote) {
                        val isTuned = note.second in -noteForgiveness..noteForgiveness

                        BoxWithConstraints(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, color = Color(0xFF000000)),
                            contentAlignment = Alignment.Center,
                        ) {
                            val rowWidth = maxWidth
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        if (isTuned) Color(0xAA00FF00) else Color(
                                            0xAAFF0000
                                        )
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .offset(x = rowWidth.times(note.second.toFloat()))
                                        .background(Color(0xFFFFFFFF), pointerShape)
                                        .height(56.dp)
                                        .width(28.dp)
                                        .clip(pointerShape)
                                )
                            }
                        }
                    } else {
                        Box(
                            modifier = Modifier
                                .align(Alignment.Center)
                                .width(1.5.dp)
                                .fillMaxHeight(0.6f)
                                .background(onSurfaceVariant.copy(alpha = 0.2f))
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        stringResource(R.string.tuner_flat_symbol),
                        style = MaterialTheme.typography.labelSmall,
                        color = onSurfaceVariant.copy(alpha = 0.5f)
                    )
                    Text(
                        stringResource(R.string.tuner_sharp_symbol),
                        style = MaterialTheme.typography.labelSmall,
                        color = onSurfaceVariant.copy(alpha = 0.5f)
                    )
                }
            }
        }
    }
}
