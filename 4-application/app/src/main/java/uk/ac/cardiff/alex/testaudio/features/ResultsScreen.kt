package uk.ac.cardiff.alex.testaudio.features

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import uk.ac.cardiff.alex.testaudio.data.repo.Duration
import uk.ac.cardiff.alex.testaudio.data.db.ScoreEntry
import uk.ac.cardiff.alex.testaudio.ui.viewmodel.ScoreDatabaseViewModel
import uk.ac.cardiff.alex.testaudio.R
import uk.ac.cardiff.alex.testaudio.data.repo.Routine

private fun averageNoteTime(entry: ScoreEntry): Double {
    val list = entry.scoreList
    if (list.isEmpty()) {
        return Duration.entries
            .getOrNull(entry.scoreDurationOrdinal)
            ?.count?.toDouble() ?: 0.0
    }
    val withLeadingZero = listOf(0f) + list
    val gaps = withLeadingZero.zipWithNext { a, b -> (b - a).toDouble() }
    if (gaps.isEmpty()) {
        return 0.0
    }else {
        var average = gaps.average()
        val endGap = Duration.entries.get(entry.scoreDurationOrdinal).count - list.last()
        if(gaps.average() < endGap){
            average = (average * list.size + endGap)/(list.size + 1)
        }
        return average
    }
}

private data class GroupSummary(
    val scoreType: String,
    val scoreDurationOrdinal: Int,
    val avgGapTime: Double,
    val avgScoreTotal: Double,
    val entries: List<ScoreEntry>
)

@Composable
fun ResultsScreen(
    routine: Routine,
    viewModel: ScoreDatabaseViewModel
) {
    val scores by viewModel.scores.collectAsStateWithLifecycle()

    LaunchedEffect(routine.id) {
        viewModel.loadScores()
    }

    val groups: List<GroupSummary> = remember(scores, routine.id) {
        scores
            .filter { it.routineId == routine.id }
            .groupBy { it.scoreType to it.scoreDurationOrdinal }
            .map { (key, entries) ->
                val sorted = entries.sortedBy { it.scoreTimestamp }
                GroupSummary(
                    scoreType            = key.first,
                    scoreDurationOrdinal = key.second,
                    avgGapTime           = entries.map { averageNoteTime(it) }.average(),
                    avgScoreTotal        = entries.map { it.scoreTotal }.average(),
                    entries              = sorted
                )
            }
            .sortedWith(compareBy({ it.scoreType }, { it.scoreDurationOrdinal }))
    }

    var expandedKey by remember { mutableStateOf<Pair<String, Int>?>(null) }

    if (groups.isEmpty()) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text(stringResource(R.string.results_empty))
        }
        return
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            Text(
                text = "${routine.title} ${stringResource(R.string.results_title)}",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 8.dp)
            )
        }

        items(groups, key = { "${it.scoreType}/${it.scoreDurationOrdinal}" }) { group ->
            val key = group.scoreType to group.scoreDurationOrdinal
            val isExpanded = expandedKey == key

            GroupCard(
                group      = group,
                isExpanded = isExpanded,
                onClick    = { expandedKey = if (isExpanded) null else key }
            )
        }
    }
}

@Composable
private fun GroupCard(
    group: GroupSummary,
    isExpanded: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape    = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {

            Row(
                modifier            = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment   = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text       = stringResource(R.string.results_group_type, group.scoreType),
                        fontWeight = FontWeight.SemiBold,
                        fontSize   = 16.sp
                    )
                    Text(
                        text     = stringResource(R.string.results_group_duration, Duration.entries.get(group.scoreDurationOrdinal).optionsName),
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 16.sp,
                        color    = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    text     = if (isExpanded) "▲" else "▼",
                    fontSize = 14.sp,
                    color    = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(Modifier.height(10.dp))
            HorizontalDivider()
            Spacer(Modifier.height(10.dp))

            Row(
                modifier              = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                StatCell(label = stringResource(R.string.results_stat_avg_gap), value = "%.2fs".format(group.avgGapTime))
                StatCell(label = stringResource(R.string.results_stat_avg_score),    value = "%.1f".format(group.avgScoreTotal))
                StatCell(label = stringResource(R.string.results_stat_attempts),      value = group.entries.size.toString())
            }

            AnimatedVisibility(
                visible = isExpanded,
                enter   = expandVertically(animationSpec = tween(100)),
                exit    = shrinkVertically(animationSpec = tween(100))
            ) {
                Column {
                    Spacer(Modifier.height(16.dp))
                    HorizontalDivider()
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text       = stringResource(R.string.results_chart_title),
                        fontWeight = FontWeight.Medium,
                        fontSize   = 13.sp,
                        color      = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(8.dp))
                    GapTimeLineChart(
                        entries   = group.entries,
                        modifier  = Modifier
                            .fillMaxWidth()
                            .height(160.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun StatCell(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text       = value,
            fontWeight = FontWeight.Bold,
            fontSize   = 18.sp
        )
        Text(
            text     = label,
            fontSize = 11.sp,
            color    = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun GapTimeLineChart(
    entries: List<ScoreEntry>,
    modifier: Modifier = Modifier
) {
    if (entries.isEmpty()) return

    val lineColor  = MaterialTheme.colorScheme.primary
    val dotColor   = MaterialTheme.colorScheme.primary
    val gridColor  = MaterialTheme.colorScheme.outlineVariant
    val labelColor = MaterialTheme.colorScheme.onSurfaceVariant

    val yValues = entries.map { it.scoreTotal.toFloat() }
    val yMin    = 0f
    val yMax    = yValues.max()
    val yRange  = (yMax - yMin).takeIf { it > 0f } ?: 1f

    val gridLines = 4

    val textMeasurer = rememberTextMeasurer()
    val labelStyle   = TextStyle(
        fontSize = 9.sp,
        color = labelColor
    )
    val yLabelWidth = remember(yMin, yMax) {
        (0..gridLines).maxOf { i ->
            val v = yMin + yRange * i / gridLines
            textMeasurer.measure("%.1f".format(v), labelStyle).size.width
        }
    }

    Canvas(modifier = modifier) {
        val labelPx    = yLabelWidth.toFloat()
        val tickLen    = 4.dp.toPx()
        val gapPx      = 2.dp.toPx()
        val padLeft    = labelPx + tickLen + gapPx
        val padRight   = 8.dp.toPx()
        val padTop     = 8.dp.toPx()
        val padBottom  = 16.dp.toPx()

        val chartW = size.width  - padLeft - padRight
        val chartH = size.height - padTop  - padBottom

        drawLine(
            color       = gridColor,
            start       = Offset(padLeft, padTop),
            end         = Offset(padLeft, padTop + chartH),
            strokeWidth = 1.dp.toPx()
        )

        for (i in 0..gridLines) {
            val y     = padTop + chartH * i / gridLines
            val value = yMax - yRange * i / gridLines

            drawLine(
                color       = gridColor,
                start       = Offset(padLeft, y),
                end         = Offset(padLeft + chartW, y),
                strokeWidth = 1.dp.toPx()
            )

            drawLine(
                color       = gridColor,
                start       = Offset(padLeft - tickLen, y),
                end         = Offset(padLeft, y),
                strokeWidth = 1.dp.toPx()
            )

            val labelText    = "%.1f".format(value)
            val textLayout   = textMeasurer.measure(labelText, labelStyle)
            val textX        = padLeft - tickLen - gapPx - textLayout.size.width
            val textY        = y - textLayout.size.height / 2f
            drawText(textLayout, topLeft = Offset(textX, textY))
        }

        if (yValues.size == 1) {
            drawCircle(
                color  = dotColor,
                radius = 5.dp.toPx(),
                center = Offset(padLeft + chartW / 2f, padTop + chartH / 2f)
            )
            return@Canvas
        }

        val path = Path()
        yValues.forEachIndexed { index, value ->
            val x = padLeft + chartW * index / (yValues.size - 1)
            val y = padTop  + chartH * (1f - (value - yMin) / yRange)
            if (index == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        drawPath(path = path, color = lineColor, style = Stroke(width = 2.dp.toPx()))

        yValues.forEachIndexed { index, value ->
            val x = padLeft + chartW * index / (yValues.size - 1)
            val y = padTop  + chartH * (1f - (value - yMin) / yRange)
            drawCircle(color = dotColor, radius = 3.dp.toPx(), center = Offset(x, y))
        }
    }
}
