package uk.ac.cardiff.alex.testaudio.features

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import uk.ac.cardiff.alex.testaudio.R
import uk.ac.cardiff.alex.testaudio.data.repo.Duration
import uk.ac.cardiff.alex.testaudio.data.repo.Routine
import uk.ac.cardiff.alex.testaudio.data.db.ScoreEntry
import uk.ac.cardiff.alex.testaudio.ui.components.RoutineEntryCard
import uk.ac.cardiff.alex.testaudio.ui.components.RoutineScreenContainer
import uk.ac.cardiff.alex.testaudio.ui.viewmodel.RoutineViewModel
import uk.ac.cardiff.alex.testaudio.ui.viewmodel.ScoreDatabaseViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
public fun ScoresScreen(routineViewModel: RoutineViewModel, scoreViewModel: ScoreDatabaseViewModel, onEntryClick: (Int) -> Unit) {
    val routinesState by routineViewModel.routineState.collectAsState()
    val scores by scoreViewModel.scores.collectAsState()

    LaunchedEffect(scoreViewModel) {
        scoreViewModel.loadScores()
    }

    val latestScoreAndCountByRoutine: Map<Int, Pair<ScoreEntry, Int>> = remember(scores) {
        scores
            .groupBy { it.routineId }
            .mapValues { (_, entries) ->
                Pair(entries.maxByOrNull { it.scoreTimestamp }!!, entries.size)
            }
    }

    RoutineScreenContainer(
        title = stringResource(R.string.scores_title),
        routineState = routinesState,
        onRetry = routineViewModel::loadItems
    ) {
        RoutineScoreList(
            routines = routinesState.routines,
            onEntryClick = onEntryClick,
            latestScoreAndCountByRoutine = latestScoreAndCountByRoutine
        )
    }
}

@Composable
private fun RoutineScoreList(
    routines: List<Routine>,
    latestScoreAndCountByRoutine: Map<Int, Pair<ScoreEntry, Int>>,
    onEntryClick: (Int) -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        itemsIndexed(routines, key = { _, routine -> routine.id }) { index, routine ->
            RoutineEntryCard(routine = routine, onClickRoutine = onEntryClick) {
                val latestScoreAndAttempts: Pair<ScoreEntry, Int>? = latestScoreAndCountByRoutine.get(routine.id)
                if (latestScoreAndAttempts != null) {
                    val latestScore = latestScoreAndAttempts.first
                    Column (
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        horizontalAlignment = Alignment.Start
                    ) {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer
                        ) {
                            Text(
                                text = stringResource(R.string.scores_attempts, latestScoreAndAttempts.second),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Column(modifier = Modifier.padding(8.dp)) {
                                Text(
                                    text = stringResource(R.string.scores_latest),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 8.dp)
                                )
                                Text(
                                    text = buildAnnotatedString {
                                        withStyle(SpanStyle(fontWeight = FontWeight.Bold)) {
                                            append(
                                                stringResource(R.string.scores_label_score)
                                            )
                                        }
                                        append(": ${latestScore.scoreTotal}")
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 20.dp)
                                )
                                Text(
                                    text = buildAnnotatedString {
                                        withStyle(SpanStyle(fontWeight = FontWeight.Bold)) {
                                            append(
                                                stringResource(R.string.scores_label_duration)
                                            )
                                        }
                                        append(": ${Duration.entries.get(latestScore.scoreDurationOrdinal).optionsName}")
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 20.dp)
                                )
                                Text(
                                    text = buildAnnotatedString {
                                        withStyle(SpanStyle(fontWeight = FontWeight.Bold)) {
                                            append(
                                                stringResource(R.string.scores_label_type)
                                            )
                                        }
                                        append(": ${latestScore.scoreType}")
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 20.dp)
                                )
                            }
                        }
                    }
                } else {
                    Text(
                        text = stringResource(R.string.scores_no_score),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                    )
                }
            }
        }
    }
}
