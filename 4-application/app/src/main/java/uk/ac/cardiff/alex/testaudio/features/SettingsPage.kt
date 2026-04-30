package uk.ac.cardiff.alex.testaudio.features

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import uk.ac.cardiff.alex.testaudio.R
import uk.ac.cardiff.alex.testaudio.ui.viewmodel.FrequenciesViewModel
import kotlin.math.roundToInt

data class RecorderSettings(
    val fourierSize: Int = 1 shl 14,
    val sampleCount: Int = (1 shl 13) * 3,
    val maxPeaks: Int = 32,
    val standardDeviationThreshold: Float = 2f
) {
    companion object {
        val FOURIER_POWERS: List<Int> = (10..15).map { 1 shl it }
        fun isValidSampleCount(sampleCountRatio: Float) =
            sampleCountRatio > 1f && sampleCountRatio < 2
        fun isValidMaxPeaks(value: Int) = value in 1..256
        fun isValidStdDev(value: Float) = value in 1.2f..5f
    }
}

@Composable
fun SettingsPage(
    viewModel: FrequenciesViewModel,
    onDismiss: () -> Unit = {}
) {
    val persisted by viewModel.settings.collectAsStateWithLifecycle()
    SettingsEditor(
        initial   = persisted,
        onSave    = { viewModel.save(it); onDismiss() },
        onDismiss = onDismiss,
        sampleRate = 44100
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SettingsEditor(
    initial: RecorderSettings,
    onSave: (RecorderSettings) -> Unit,
    onDismiss: () -> Unit,
    sampleRate: Int
) {
    var fourierSize by remember(initial.fourierSize) { mutableIntStateOf(initial.fourierSize) }
    var sampleCount by remember(initial.sampleCount) { mutableStateOf(initial.sampleCount) }
    var maxPeaksText by remember(initial.maxPeaks) { mutableStateOf(initial.maxPeaks.toString()) }
    var stdDevText by remember(initial.standardDeviationThreshold) {
        mutableStateOf(initial.standardDeviationThreshold.toString())
    }

    val sampleCountRatio: Float = sampleCount.toFloat()/fourierSize.toFloat()
    val maxPeaksInt    = maxPeaksText.toIntOrNull()
    val stdDevFloat    = stdDevText.toFloatOrNull()

    val sampleCountError =
        !RecorderSettings.isValidSampleCount(sampleCountRatio)
    val maxPeaksError = maxPeaksInt == null || !RecorderSettings.isValidMaxPeaks(maxPeaksInt)
    val stdDevError   = stdDevFloat == null || !RecorderSettings.isValidStdDev(stdDevFloat)
    val allValid      = !sampleCountError && !maxPeaksError && !stdDevError

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.settings_title)) },
                navigationIcon = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.settings_cancel)) } },
                actions = {
                    TextButton(
                        enabled = allValid,
                        onClick = {
                            onSave(RecorderSettings(fourierSize, sampleCount, maxPeaksInt!!, stdDevFloat!!))
                        }
                    ) { Text(stringResource(R.string.settings_save)) }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            SettingsSection(stringResource(R.string.settings_sample_size_group_value, "%.2f".format(fourierSize.toFloat()/sampleRate.toFloat() * sampleCountRatio))) {
                InfoText(stringResource(R.string.settings_sample_size_info))
                FourierSizePicker(selected = fourierSize, sampleRate = sampleRate, onSelected = {
                    fourierSize = it
                    sampleCount = (fourierSize * sampleCountRatio).roundToInt()
                })
                Text(
                    stringResource(R.string.settings_recommended_start, "%.2f".format((1 shl 14) / sampleRate.toFloat())),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            SettingsSection(stringResource(R.string.settings_multiplier_label, "%.2f".format(sampleCountRatio))) {
                InfoText(stringResource(R.string.settings_multiplier_info))
                FloatSettingsSlider(value = sampleCountRatio, 1.0f, 2.0f,
                    onValueChange = { sampleCount = (it * fourierSize).roundToInt() }
                )
            }

            SettingsSection(stringResource(R.string.settings_max_peaks_label)) {
                InfoText(stringResource(R.string.settings_max_peaks_info))
                ValidatedIntField(
                    label = stringResource(R.string.settings_max_peaks_label), value = maxPeaksText,
                    isError = maxPeaksError,
                    errorMessage = if (maxPeaksInt == null) stringResource(R.string.settings_error_whole_number) else stringResource(R.string.settings_error_max_peaks_range),
                    onValueChange = { maxPeaksText = it }
                )
            }

            SettingsSection(stringResource(R.string.settings_threshold_label, stdDevText)) {
                InfoText(stringResource(R.string.settings_threshold_info))
                if (!stdDevError) {
                    FloatSettingsSlider(value = stdDevFloat, 1.2f, 5.0f, onValueChange = { stdDevText = "%.2f".format(it) })
                }
            }

            Spacer(Modifier.height(16.dp))

            Button(
                modifier = Modifier.fillMaxWidth(),
                enabled  = allValid,
                onClick  = {
                    onSave(RecorderSettings(fourierSize, sampleCount, maxPeaksInt!!, stdDevFloat!!))
                }
            ) { Text(stringResource(R.string.settings_save_button)) }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FourierSizePicker(selected: Int, sampleRate: Int, onSelected: (Int) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }) {
        OutlinedTextField(
            modifier = Modifier
                .menuAnchor()
                .fillMaxWidth(),
            readOnly = true,
            value = "${"%.3f".format(selected.toFloat()/sampleRate.toFloat())}s",
            onValueChange = {},
            label = { Text(stringResource(R.string.settings_sample_size_group_label)) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) }
        )
        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            RecorderSettings.FOURIER_POWERS.forEach { power ->
                DropdownMenuItem(
                    text = { Text("${"%.3f".format(power.toFloat()/sampleRate.toFloat())}s") },
                    onClick = { onSelected(power); expanded = false },
                    contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding
                )
            }
        }
    }
}

@Composable
private fun FloatSettingsSlider(value: Float, min: Float, max: Float, onValueChange: (Float) -> Unit) {
    Column {
        Slider(
            value = value, onValueChange = onValueChange,
            valueRange = min..max,
            steps = ((max - min) / 0.05f).toInt() - 1
        )
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("%.2f".format(min), style = MaterialTheme.typography.labelSmall)
            Text("%.2f".format(max), style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
private fun SettingsSection(title: String, content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors   = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            content()
        }
    }
}

@Composable
private fun InfoText(text: String) {
    Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Icon(Icons.Default.Info, contentDescription = null,
            modifier = Modifier
                .size(16.dp)
                .padding(top = 2.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(text, style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun ValidatedIntField(
    label: String, value: String, isError: Boolean,
    errorMessage: String, onValueChange: (String) -> Unit
) {
    OutlinedTextField(
        modifier = Modifier.fillMaxWidth(),
        value = value,
        onValueChange = { onValueChange(it.filter(Char::isDigit)) },
        label = { Text(label) }, isError = isError,
        supportingText = { if (isError) Text(errorMessage) },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        singleLine = true
    )
}